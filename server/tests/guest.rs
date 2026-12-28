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
