//! Requires a dedicated SQLx test cluster. No external services or real guests.
mod common;
use actix_web::http::Method;
use axiom_core::mirror::Series;
use common::{guest, request};
use serde_json::{Value, json};
use sqlx::PgPool;
use uuid::Uuid;

const ROOMS: &str = "/v1/rooms";
fn creation() -> Value {
    json!({"request_id":Uuid::new_v4()})
}
fn action(revision: usize, direction: &str) -> Value {
    json!({"action_id":Uuid::new_v4(),"direction":direction,"revision":revision})
}

async fn create(pool: &PgPool, host: &str) -> (String, Value) {
    let body = creation();
    let (code, room) = request(pool, host, Method::POST, ROOMS, body.clone()).await;
    assert_eq!(code, 200);
    assert_eq!(request(pool, host, Method::POST, ROOMS, body).await.1, room);
    assert_eq!(room["status"], "inviting");
    assert!(room.get("sheet").is_none());
    // Inject a known slate only into this isolated test database.
    sqlx::query("UPDATE friendly_rooms SET series=$1 WHERE id=$2")
        .bind(json!(Series::new(0)))
        .bind(Uuid::parse_str(room["id"].as_str().unwrap()).unwrap())
        .execute(pool)
        .await
        .unwrap();
    (
        format!("{ROOMS}/{}", room["id"].as_str().unwrap()),
        json!({"invite":room["invite"]}),
    )
}

async fn join(pool: &PgPool, token: &str, data: &Value) -> (u16, Value) {
    request(pool, token, Method::POST, "/v1/rooms/join", data.clone()).await
}

#[sqlx::test]
async fn only_one_other_guest_can_claim_the_invite(pool: PgPool) {
    let a = guest(&pool).await;
    let b = guest(&pool).await;
    let c = guest(&pool).await;
    let (path, data) = create(&pool, &a).await;
    assert_eq!(join(&pool, &a, &data).await.0, 404);
    assert_eq!(
        request(&pool, &a, Method::POST, ROOMS, creation()).await.0,
        409
    );
    assert_eq!(
        request(
            &pool,
            &a,
            Method::POST,
            &format!("{path}/moves"),
            action(0, "north")
        )
        .await
        .0,
        409
    );
    let (one, two) = tokio::join!(join(&pool, &b, &data), join(&pool, &c, &data));
    assert!(matches!((one.0, two.0), (200, 404) | (404, 200)));
    let (other, stranger, board) = if one.0 == 200 {
        (&b, &c, one.1)
    } else {
        (&c, &b, two.1)
    };
    assert_eq!(join(&pool, other, &data).await.1, board);
    assert_eq!(board["player"], 2);
    assert_eq!(board["status"], "playing");
    for key in ["host", "visitor", "invite", "series", "seed"] {
        assert!(board.get(key).is_none());
    }
    assert_eq!(
        request(&pool, stranger, Method::GET, &path, Value::Null)
            .await
            .0,
        404
    );
    assert_eq!(
        request(
            &pool,
            stranger,
            Method::POST,
            &format!("{path}/moves"),
            action(0, "east")
        )
        .await
        .0,
        404
    );
    assert_eq!(
        request(&pool, stranger, Method::GET, ROOMS, Value::Null)
            .await
            .1["rooms"],
        json!([])
    );
    request(&pool, stranger, Method::DELETE, &path, Value::Null).await;
    let primary = request(&pool, &a, Method::GET, &path, Value::Null).await.1;
    assert_eq!(
        primary["sheet"]["current"]["board"],
        board["sheet"]["current"]["board"]
    );
    assert_eq!(
        request(&pool, other, Method::POST, ROOMS, creation())
            .await
            .0,
        409
    );
}

#[sqlx::test]
async fn independent_revisions_and_exact_receipts_survive_races(pool: PgPool) {
    let host = guest(&pool).await;
    let visitor = guest(&pool).await;
    let (path, invite) = create(&pool, &host).await;
    assert_eq!(join(&pool, &visitor, &invite).await.0, 200);
    let moves = format!("{path}/moves");
    let cmd = action(0, "north");
    let (left, right) = tokio::join!(
        request(&pool, &host, Method::POST, &moves, cmd.clone()),
        request(&pool, &visitor, Method::POST, &moves, cmd.clone())
    );
    assert_eq!((left.0, right.0), (200, 200));
    assert_eq!(left.1["revision"], 1);
    assert_eq!(right.1["revision"], 1);
    let (a, b) = tokio::join!(
        request(&pool, &host, Method::POST, &moves, action(1, "east")),
        request(&pool, &host, Method::POST, &moves, action(1, "west"))
    );
    assert!(matches!((a.0, b.0), (409, 200) | (200, 409)));
    assert_eq!(
        request(&pool, &visitor, Method::GET, &path, Value::Null)
            .await
            .1,
        right.1
    );
    assert_eq!(
        request(&pool, &host, Method::POST, &moves, cmd.clone())
            .await
            .1,
        left.1
    );
    let mut changed = cmd;
    changed["direction"] = json!("south");
    assert_eq!(
        request(&pool, &host, Method::POST, &moves, changed).await.0,
        409
    );
    let mut fake = action(2, "east");
    fake["player"] = json!(2);
    assert_eq!(
        request(&pool, &host, Method::POST, &moves, fake).await.0,
        400
    );
}

#[sqlx::test]
async fn results_wait_for_both_and_never_award_progress(pool: PgPool) {
    let host = guest(&pool).await;
    let visitor = guest(&pool).await;
    let (path, invite) = create(&pool, &host).await;
    let opening = join(&pool, &visitor, &invite).await.1;
    let moves = format!("{path}/moves");
    let route = [
        "north", "east", "east", "north", "north", "west", "east", "south", "north", "north",
        "east", "north", "east",
    ];
    for token in [&host, &visitor] {
        for (i, direction) in route.iter().enumerate() {
            let body = action(i, direction);
            let (code, turn) = request(&pool, token, Method::POST, &moves, body.clone()).await;
            assert_eq!(code, 200);
            assert_eq!(
                request(&pool, token, Method::POST, &moves, body).await.1,
                turn
            );
            if i + 1 < route.len() {
                assert_eq!(turn["sheet"]["results"], json!([]));
            } else if token == &host {
                assert_eq!(turn["status"], "submitted");
                assert_eq!(turn["previous"]["level"], 6);
                assert_eq!(turn["previous"]["frames"][5]["outcome"], "rescued");
                assert!(turn.get("sheet").is_none());
                assert_eq!(
                    request(&pool, &visitor, Method::GET, &path, Value::Null)
                        .await
                        .1,
                    opening
                );
            } else {
                assert_eq!(turn["status"], "complete");
                let score = &turn["sheet"]["results"];
                assert_eq!(score.as_array().unwrap().len(), 3);
                assert!(
                    score
                        .as_array()
                        .unwrap()
                        .iter()
                        .all(|r| r["first_halves"] == 1)
                );
                assert_eq!(
                    request(&pool, &host, Method::GET, &path, Value::Null)
                        .await
                        .1["sheet"],
                    turn["sheet"]
                );
            }
        }
        assert_eq!(
            request(&pool, token, Method::POST, &moves, action(13, "east"))
                .await
                .0,
            409
        );
        assert_eq!(
            request(&pool, token, Method::GET, "/v1/progress", Value::Null)
                .await
                .1,
            json!({"completed":[]})
        );
    }
}

#[sqlx::test]
async fn expiration_withdrawal_and_guest_deletion_close_access(pool: PgPool) {
    let a = guest(&pool).await;
    let b = guest(&pool).await;
    let body = creation();
    let initial = request(&pool, &a, Method::POST, ROOMS, body.clone())
        .await
        .1;
    sqlx::query("UPDATE friendly_rooms SET deadline=now()-interval '1 minute'")
        .execute(&pool)
        .await
        .unwrap();
    assert_eq!(
        join(&pool, &b, &json!({"invite":initial["invite"]}))
            .await
            .0,
        404
    );
    assert_eq!(request(&pool, &a, Method::POST, ROOMS, body).await.0, 404);
    let (path, invite) = create(&pool, &a).await;
    assert_eq!(join(&pool, &b, &invite).await.0, 200);
    for _ in 0..2 {
        assert_eq!(
            request(&pool, &b, Method::DELETE, &path, Value::Null)
                .await
                .0,
            200
        );
    }
    assert_eq!(
        request(&pool, &a, Method::GET, &path, Value::Null).await.0,
        404
    );
    let (next, code) = create(&pool, &a).await;
    join(&pool, &b, &code).await;
    request(&pool, &a, Method::DELETE, "/v1/guest", Value::Null).await;
    assert_eq!(
        request(&pool, &b, Method::GET, &next, Value::Null).await.0,
        404
    );
}

#[sqlx::test]
async fn admission_limits_count_rejected_lookups_and_cancelled_offers(pool: PgPool) {
    let a = guest(&pool).await;
    let invalid = json!({"invite":"bad"});
    for _ in 0..10 {
        assert_eq!(join(&pool, &a, &invalid).await.0, 404);
    }
    assert_eq!(join(&pool, &a, &invalid).await.0, 429);
    for _ in 0..12 {
        let (path, _) = create(&pool, &a).await;
        request(&pool, &a, Method::DELETE, &path, Value::Null).await;
    }
    assert_eq!(
        request(&pool, &a, Method::POST, ROOMS, creation()).await.0,
        429
    );
}
