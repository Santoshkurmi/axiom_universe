mod common;
use actix_web::http::Method;
use common::{guest, request};
use serde_json::{Value, json};
use sqlx::PgPool;
use uuid::Uuid;

fn move_body(i: usize, d: &str) -> Value {
    json!({"action_id":Uuid::new_v4(),"revision":i,"direction":d})
}

async fn source(pool: &PgPool, host: &str, finish: bool) -> Value {
    let started = request(
        pool,
        host,
        Method::POST,
        "/v1/attempts",
        json!({"level":1,"request_id":Uuid::new_v4()}),
    )
    .await
    .1;
    let id = started["attempt_id"].as_str().unwrap();
    if finish {
        for (i, d) in ["north", "east", "east", "north"].into_iter().enumerate() {
            assert_eq!(
                request(
                    pool,
                    host,
                    Method::POST,
                    &format!("/v1/attempts/{id}/moves"),
                    move_body(i, d)
                )
                .await
                .0,
                200
            );
        }
    }
    json!({"request_id":Uuid::new_v4(),"source_attempt":id})
}

#[sqlx::test]
async fn incomplete_foreign_weekly_or_uploaded_routes_are_not_offers(pool: PgPool) {
    let owner = guest(&pool).await;
    let stranger = guest(&pool).await;
    let unfinished = source(&pool, &owner, false).await;
    assert_eq!(
        request(&pool, &owner, Method::POST, "/v1/rooms", unfinished)
            .await
            .0,
        422
    );
    let mut data = source(&pool, &owner, true).await;
    assert_eq!(
        request(&pool, &stranger, Method::POST, "/v1/rooms", data.clone())
            .await
            .0,
        404
    );
    data["recording"] = json!(["north", "east"]);
    assert_eq!(
        request(&pool, &owner, Method::POST, "/v1/rooms", data.clone())
            .await
            .0,
        400
    );
    data.as_object_mut().unwrap().remove("recording");
    sqlx::query("UPDATE attempts SET week_of=current_date")
        .execute(&pool)
        .await
        .unwrap();
    assert_eq!(
        request(&pool, &owner, Method::POST, "/v1/rooms", data)
            .await
            .0,
        404
    );
    let count: i64 = sqlx::query_scalar("SELECT count(*) FROM friendly_rooms")
        .fetch_one(&pool)
        .await
        .unwrap();
    assert_eq!(count, 0);
}

#[sqlx::test]
async fn cooperative_replay_requires_explicit_placement_and_both_parties(pool: PgPool) {
    let host = guest(&pool).await;
    let player = guest(&pool).await;
    let mut data = source(&pool, &host, true).await;
    let (code, offer) = request(&pool, &host, Method::POST, "/v1/rooms", data.clone()).await;
    assert_eq!(code, 200);
    assert_eq!(offer["tug"], true);
    let invite = offer["invite"].as_str().unwrap();
    assert!(invite.starts_with('T'));
    assert_eq!(invite.len(), 13);
    assert!(offer.get("board").is_none());
    assert_eq!(
        request(&pool, &host, Method::POST, "/v1/rooms", data.clone())
            .await
            .1,
        offer
    );
    data["source_attempt"] = Value::Null;
    assert_eq!(
        request(&pool, &host, Method::POST, "/v1/rooms", data)
            .await
            .0,
        409
    );
    let path = format!("/v1/rooms/{}", offer["id"].as_str().unwrap());
    let moves = format!("{path}/moves");
    let (code, initial) = request(
        &pool,
        &player,
        Method::POST,
        "/v1/rooms/join",
        json!({"invite":invite}),
    )
    .await;
    assert_eq!(code, 200);
    assert_eq!(
        initial["board"]["recording"],
        json!(["north", "east", "east", "north"])
    );
    assert!(initial["board"]["wall"].is_null());
    assert!(initial.get("source_attempt").is_none());
    assert!(initial.get("sheet").is_none());
    assert_eq!(
        request(&pool, &host, Method::POST, &moves, move_body(0, "north"))
            .await
            .0,
        404
    );
    assert_eq!(
        request(&pool, &player, Method::POST, &moves, move_body(0, "north"))
            .await
            .0,
        422
    );
    let mut bad = move_body(0, "north");
    bad["pontoon"] = initial["board"]["pad"].clone();
    assert_eq!(
        request(&pool, &player, Method::POST, &moves, bad).await.0,
        422
    );
    for (i, d) in ["north", "north", "west", "west"].into_iter().enumerate() {
        let author = request(&pool, &host, Method::GET, &path, Value::Null)
            .await
            .1;
        assert_eq!(author["status"], "submitted");
        assert!(author.get("board").is_none());
        assert_eq!(author["revision"], 0);
        let mut order = move_body(i, d);
        if i == 0 {
            order["pontoon"] = json!(2);
        }
        let (code, accepted) = request(&pool, &player, Method::POST, &moves, order.clone()).await;
        assert_eq!(code, 200);
        assert_eq!(accepted["revision"], i + 1);
        assert_eq!(
            request(&pool, &player, Method::POST, &moves, order.clone())
                .await
                .1,
            accepted
        );
        if i == 0 {
            order["pontoon"] = json!(3);
            assert_eq!(
                request(&pool, &player, Method::POST, &moves, order).await.0,
                409
            );
            let mut reposition = move_body(1, "north");
            reposition["pontoon"] = json!(3);
            assert_eq!(
                request(&pool, &player, Method::POST, &moves, reposition)
                    .await
                    .0,
                422
            );
        }
    }
    let replay = request(&pool, &host, Method::GET, &path, Value::Null)
        .await
        .1;
    assert_eq!(replay["status"], "complete");
    assert_eq!(replay["board"]["frames"][4]["outcome"], "rescued");
    assert_eq!(
        replay["board"],
        request(&pool, &player, Method::GET, &path, Value::Null)
            .await
            .1["board"]
    );
    assert_eq!(
        request(&pool, &player, Method::GET, "/v1/progress", Value::Null)
            .await
            .1["completed"],
        json!([])
    );
    assert_eq!(
        request(&pool, &host, Method::GET, "/v1/progress", Value::Null)
            .await
            .1["completed"],
        json!([1])
    );
    request(&pool, &host, Method::DELETE, &path, Value::Null).await;
    assert_eq!(
        request(&pool, &player, Method::GET, &path, Value::Null)
            .await
            .0,
        404
    );
}
