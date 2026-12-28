//! Requires an isolated PostgreSQL test cluster and create-database privileges.
use actix_web::{App, http::Method, test, web};
use serde_json::{Value, json};
use sqlx::PgPool;
use uuid::Uuid;

async fn request(
    pool: &PgPool,
    token: &str,
    method: Method,
    path: &str,
    body: Value,
) -> (u16, Value) {
    let app = test::init_service(
        App::new()
            .app_data(web::Data::new(pool.clone()))
            .configure(axiom_server::api),
    )
    .await;
    let req = test::TestRequest::default()
        .method(method)
        .uri(path)
        .insert_header(("Authorization", format!("Bearer {token}")))
        .set_json(body)
        .to_request();
    let reply = test::call_service(&app, req).await;
    (reply.status().as_u16(), test::read_body_json(reply).await)
}
async fn guest(pool: &PgPool) -> String {
    let (status, body) = request(pool, "", Method::POST, "/v1/guests", Value::Null).await;
    assert_eq!(status, 200);
    body["token"].as_str().unwrap().to_string()
}
async fn start(pool: &PgPool, token: &str, level: u8) -> String {
    let id = Uuid::new_v4();
    let data = json!({"request_id":id,"level":level});
    let (status, body) = request(pool, token, Method::POST, "/v1/attempts", data.clone()).await;
    assert_eq!(status, 200);
    assert_eq!(
        request(pool, token, Method::POST, "/v1/attempts", data)
            .await
            .1,
        body
    );
    assert_eq!(
        request(
            pool,
            token,
            Method::POST,
            "/v1/attempts",
            json!({"request_id":id,"level":2})
        )
        .await
        .0,
        409
    );
    assert_eq!(body["revision"], 0);
    assert!(!body.to_string().contains("seed"));
    format!("/v1/attempts/{}", body["attempt_id"].as_str().unwrap())
}
fn order(revision: u8, direction: &str) -> Value {
    json!({"action_id":Uuid::new_v4(),"revision":revision,"direction":direction})
}

#[sqlx::test]
async fn retries_before_and_after_terminal_only_settle_once(pool: PgPool) {
    let token = guest(&pool).await;
    for _ in 0..2 {
        let url = start(&pool, &token, 1).await;
        let moves = format!("{url}/moves");
        let mut history = vec![];
        for (index, d) in ["north", "east", "east", "north"].iter().enumerate() {
            let action = order(index as u8, d);
            let (code, response) =
                request(&pool, &token, Method::POST, &moves, action.clone()).await;
            assert_eq!(code, 200);
            assert_eq!(response["revision"], index + 1);
            assert_eq!(
                request(&pool, &token, Method::GET, &url, Value::Null)
                    .await
                    .1,
                response
            );
            assert_eq!(
                request(&pool, &token, Method::POST, &moves, action.clone())
                    .await
                    .1,
                response
            );
            history.push((action, response));
        }
        for (mut action, response) in history {
            assert_eq!(
                request(&pool, &token, Method::POST, &moves, action.clone())
                    .await
                    .1,
                response
            );
            action["direction"] = json!("west");
            assert_eq!(
                request(&pool, &token, Method::POST, &moves, action).await.0,
                409
            );
        }
        assert_eq!(
            request(&pool, &token, Method::POST, &moves, order(4, "north"))
                .await
                .0,
            409
        );
    }
    let (_, progress) = request(&pool, &token, Method::GET, "/v1/progress", Value::Null).await;
    assert_eq!(progress, json!({"completed":[1]}));
}

#[sqlx::test]
async fn rejects_invalid_or_foreign_mutations_and_revokes_access(pool: PgPool) {
    let token = guest(&pool).await;
    let second = guest(&pool).await;
    let url = start(&pool, &token, 5).await;
    let moves = format!("{url}/moves");
    let mut fake = order(0, "north");
    fake["win"] = json!(true);
    for (who, action, code) in [
        ("", order(0, "north"), 401),
        (&second, order(0, "north"), 404),
        (&token, order(0, "south"), 422),
        (&token, order(1, "east"), 409),
        (&token, order(0, "jump"), 400),
        (&token, fake, 400),
    ] {
        assert_eq!(
            request(&pool, who, Method::POST, &moves, action).await.0,
            code
        );
    }
    assert_eq!(
        request(&pool, &second, Method::GET, &url, Value::Null)
            .await
            .0,
        404
    );
    assert_eq!(
        request(&pool, &token, Method::GET, &url, Value::Null)
            .await
            .1["revision"],
        0
    );
    assert_eq!(
        request(&pool, &token, Method::DELETE, "/v1/guest", Value::Null)
            .await
            .0,
        200
    );
    assert_eq!(
        request(&pool, &token, Method::GET, &url, Value::Null)
            .await
            .0,
        401
    );
}

#[sqlx::test]
async fn concurrent_writers_cannot_fork_a_turn(pool: PgPool) {
    let token = guest(&pool).await;
    let url = start(&pool, &token, 1).await;
    let moves = format!("{url}/moves");
    let (a, b) = tokio::join!(
        request(&pool, &token, Method::POST, &moves, order(0, "east")),
        request(&pool, &token, Method::POST, &moves, order(0, "north"))
    );
    assert!(matches!((a.0, b.0), (200, 409) | (409, 200)));
    let saved = request(&pool, &token, Method::GET, &url, Value::Null)
        .await
        .1;
    assert_eq!(saved, if a.0 == 200 { a.1 } else { b.1 });
}

#[sqlx::test]
async fn private_practice_is_not_a_guest_edition(pool: PgPool) {
    let token = guest(&pool).await;
    for level in [0, 7, 8, 255] {
        let data = json!({"request_id":Uuid::new_v4(),"level":level});
        assert_eq!(
            request(&pool, &token, Method::POST, "/v1/attempts", data)
                .await
                .0,
            400
        );
    }
    assert_eq!(
        request(&pool, &token, Method::GET, "/v1/progress", Value::Null)
            .await
            .1,
        json!({"completed":[]})
    );
}

#[sqlx::test]
async fn failed_unlock_rolls_back_turn_and_can_be_retried(pool: PgPool) {
    let token = guest(&pool).await;
    let url = start(&pool, &token, 1).await;
    let moves = format!("{url}/moves");
    for (i, dir) in ["north", "east", "east"].into_iter().enumerate() {
        assert_eq!(
            request(&pool, &token, Method::POST, &moves, order(i as u8, dir))
                .await
                .0,
            200
        );
    }
    // Fail the last statement, after both the history and action insert.
    sqlx::query("ALTER TABLE completions ADD CONSTRAINT simulate_failure CHECK (false)")
        .execute(&pool)
        .await
        .unwrap();
    let last = order(3, "north");
    let (code, failure) = request(&pool, &token, Method::POST, &moves, last.clone()).await;
    assert_eq!(code, 503);
    assert_eq!(failure, json!({"error":"storage_unavailable"}));
    let (_, before) = request(&pool, &token, Method::GET, &url, Value::Null).await;
    assert_eq!(before["revision"], 3);
    sqlx::query("ALTER TABLE completions DROP CONSTRAINT simulate_failure")
        .execute(&pool)
        .await
        .unwrap();
    let (code, won) = request(&pool, &token, Method::POST, &moves, last.clone()).await;
    assert_eq!(code, 200);
    assert_eq!(won["view"]["frames"][4]["outcome"], "rescued");
    assert_eq!(
        request(&pool, &token, Method::POST, &moves, last).await.1,
        won
    );
    let (_, after) = request(&pool, &token, Method::GET, "/v1/progress", Value::Null).await;
    assert_eq!(after, json!({"completed":[1]}));
}

#[sqlx::test]
async fn unsupported_edition_pauses_and_expiry_removes_access(pool: PgPool) {
    let token = guest(&pool).await;
    let url = start(&pool, &token, 1).await;
    sqlx::query("UPDATE attempts SET history = jsonb_set(history, '{edition}', '999')")
        .execute(&pool)
        .await
        .unwrap();
    assert_eq!(
        request(&pool, &token, Method::GET, &url, Value::Null)
            .await
            .0,
        503
    );
    assert_eq!(
        request(
            &pool,
            &token,
            Method::POST,
            &format!("{url}/moves"),
            order(0, "north")
        )
        .await
        .0,
        503
    );
    let revision: i16 = sqlx::query_scalar("SELECT revision FROM attempts")
        .fetch_one(&pool)
        .await
        .unwrap();
    assert_eq!(revision, 0);
    sqlx::query("UPDATE guests SET expires_at = now() - interval '1 minute'")
        .execute(&pool)
        .await
        .unwrap();
    assert_eq!(
        request(&pool, &token, Method::GET, &url, Value::Null)
            .await
            .0,
        401
    );
    let next = guest(&pool).await;
    assert_ne!(token, next);
    let remaining: i64 = sqlx::query_scalar("SELECT count(*) FROM attempts")
        .fetch_one(&pool)
        .await
        .unwrap();
    assert_eq!(remaining, 0);
}

#[sqlx::test]
async fn new_guest_limit_preserves_existing_attempts(pool: PgPool) {
    let token = guest(&pool).await;
    let url = start(&pool, &token, 1).await;
    for i in 0..99 {
        sqlx::query("INSERT INTO guests (id,token_hash) VALUES ($1,$2)")
            .bind(Uuid::new_v4())
            .bind(vec![i as u8; 32])
            .execute(&pool)
            .await
            .unwrap();
    }
    assert_eq!(
        request(&pool, "", Method::POST, "/v1/guests", Value::Null)
            .await
            .0,
        429
    );
    assert_eq!(
        request(&pool, &token, Method::GET, &url, Value::Null)
            .await
            .0,
        200
    );
}

#[sqlx::test]
async fn delayed_rescue_resumes_at_queued_move_and_settles(pool: PgPool) {
    let token = guest(&pool).await;
    let url = start(&pool, &token, 12).await;
    for (i, d) in ["north", "east", "east", "north"].into_iter().enumerate() {
        let (code, receipt) = request(
            &pool,
            &token,
            Method::POST,
            &format!("{url}/moves"),
            order(i as u8, d),
        )
        .await;
        assert_eq!(code, 200);
        let frame = &receipt["view"]["frames"][i + 1];
        assert_eq!(frame["queued"], d);
        if i == 0 {
            assert!(frame["response"].is_null());
        }
        assert_eq!(
            request(&pool, &token, Method::GET, &url, Value::Null)
                .await
                .1,
            receipt
        );
    }
    assert_eq!(
        request(&pool, &token, Method::GET, "/v1/progress", Value::Null)
            .await
            .1,
        json!({"completed":[12]})
    );
}

#[sqlx::test]
async fn harbor_separates_latest_routes_and_guests(pool: PgPool) {
    let token = guest(&pool).await;
    let other = guest(&pool).await;
    let first = start(&pool, &token, 1).await;
    start(&pool, &token, 3).await;
    let url = start(&pool, &token, 1).await;
    request(
        &pool,
        &token,
        Method::POST,
        &format!("{url}/moves"),
        order(0, "north"),
    )
    .await;
    let (code, index) = request(&pool, &token, Method::GET, "/v1/harbor", Value::Null).await;
    assert_eq!(code, 200);
    assert_eq!(index["routes"].as_array().unwrap().len(), 2);
    let route = &index["routes"][0];
    assert_eq!(route["level"], 1);
    assert_eq!(route["revision"], 1);
    assert_eq!(route["attempt_id"], url.rsplit('/').next().unwrap());
    assert_eq!(
        request(&pool, &token, Method::GET, &first, Value::Null)
            .await
            .1["revision"],
        0
    );
    let (_, second) = request(&pool, &other, Method::GET, "/v1/harbor", Value::Null).await;
    assert_eq!(second["routes"], json!([]));
    assert_eq!(second["featured"], index["featured"]);
    assert!(!index.to_string().contains("seed"));
}

#[sqlx::test]
async fn weekly_assignment_is_pinned_and_never_overwrites_regular_routes(pool: PgPool) {
    let token = guest(&pool).await;
    let (_, index) = request(&pool, &token, Method::GET, "/v1/harbor", Value::Null).await;
    let level = index["featured"]["level"].as_u64().unwrap() as u8;
    let week = &index["featured"]["week_of"];
    let mut data = json!({"request_id":Uuid::new_v4(),"level":level,"week_of":"1970-01-05"});
    assert_eq!(
        request(&pool, &token, Method::POST, "/v1/attempts", data.clone())
            .await
            .0,
        409
    );
    data["week_of"] = week.clone();
    let (code, initial) = request(&pool, &token, Method::POST, "/v1/attempts", data.clone()).await;
    assert_eq!(code, 200);
    assert_eq!(&initial["week_of"], week);
    assert_eq!(
        request(&pool, &token, Method::POST, "/v1/attempts", data.clone())
            .await
            .1,
        initial
    );
    data["week_of"] = Value::Null;
    assert_eq!(
        request(&pool, &token, Method::POST, "/v1/attempts", data)
            .await
            .0,
        409
    );
    let (_, after) = request(&pool, &token, Method::GET, "/v1/harbor", Value::Null).await;
    assert_eq!(after["routes"], json!([]));
    assert_eq!(after["weeks"][0]["attempt_id"], initial["attempt_id"]);
    assert_eq!(after["weeks"][0]["cleared"], false);
    let url = format!("/v1/attempts/{}", initial["attempt_id"].as_str().unwrap());
    assert_eq!(
        request(&pool, &token, Method::GET, &url, Value::Null)
            .await
            .1,
        initial
    );
}
