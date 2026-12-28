//! Connected guest play. There is no route for uploading a save or a result.
mod harbor;
mod rooms;
use actix_web::{HttpRequest, HttpResponse, ResponseError, http::StatusCode, web};
use axiom_core::{Direction, Invalid, Outcome, RESCUES, Record, View};
use serde::Deserialize;
use serde_json::{Value, json};
use sha2::{Digest, Sha256};
use sqlx::{PgPool, Postgres, Transaction, types::Json};
use std::fmt;
use uuid::Uuid;

type Db<'a> = Transaction<'a, Postgres>;
type Reply = Result<web::Json<Value>, Fault>;

#[derive(Debug)]
struct Fault(StatusCode, &'static str);

impl fmt::Display for Fault {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(self.1)
    }
}
impl ResponseError for Fault {
    fn status_code(&self) -> StatusCode {
        self.0
    }
    fn error_response(&self) -> HttpResponse {
        HttpResponse::build(self.0).json(json!({"error":self.1}))
    }
}
impl From<sqlx::Error> for Fault {
    fn from(_: sqlx::Error) -> Self {
        Self(StatusCode::SERVICE_UNAVAILABLE, "storage_unavailable")
    }
}
const UNAUTHORIZED: Fault = Fault(StatusCode::UNAUTHORIZED, "guest_required");
const MISSING: Fault = Fault(StatusCode::NOT_FOUND, "attempt_unavailable");
const CONFLICT: Fault = Fault(StatusCode::CONFLICT, "request_reused");
const CORRUPT: Fault = Fault(StatusCode::SERVICE_UNAVAILABLE, "cannot_replay");
const FULL: Fault = Fault(StatusCode::TOO_MANY_REQUESTS, "pilot_full");

pub fn api(config: &mut web::ServiceConfig) {
    config
        .app_data(
            web::JsonConfig::default()
                .limit(1024)
                .error_handler(|_, _| Fault(StatusCode::BAD_REQUEST, "invalid_request").into()),
        )
        .service(
            web::scope("/v1")
                .configure(rooms::routes)
                .route("/guests", web::post().to(create_guest))
                .route("/guest", web::delete().to(forget_guest))
                .route("/harbor", web::get().to(harbor::index))
                .route("/progress", web::get().to(progress))
                .route("/attempts", web::post().to(start))
                .route("/attempts/{id}", web::get().to(resume))
                .route("/attempts/{id}/moves", web::post().to(play)),
        );
}

async fn create_guest(pool: web::Data<PgPool>) -> Reply {
    let mut db = pool.begin().await?;
    // Serialize admission across workers. The hard limit bounds this private pilot.
    sqlx::query("SELECT pg_advisory_xact_lock(1096304973)")
        .execute(&mut *db)
        .await?;
    sqlx::query("DELETE FROM guests WHERE expires_at <= now()")
        .execute(&mut *db)
        .await?;
    let count: i64 = sqlx::query_scalar("SELECT count(*) FROM guests")
        .fetch_one(&mut *db)
        .await?;
    if count >= 100 {
        return Err(FULL);
    }
    let token = format!("{}{}", Uuid::new_v4().simple(), Uuid::new_v4().simple());
    sqlx::query("INSERT INTO guests(id,token_hash) VALUES($1,$2)")
        .bind(Uuid::new_v4())
        .bind(Sha256::digest(token.as_bytes()).to_vec())
        .execute(&mut *db)
        .await?;
    db.commit().await?;
    Ok(web::Json(json!({"token":token})))
}

async fn guest<'a>(pool: &'a PgPool, req: &HttpRequest) -> Result<(Db<'a>, Uuid), Fault> {
    let token = req
        .headers()
        .get("Authorization")
        .and_then(|h| h.to_str().ok())
        .and_then(|h| h.strip_prefix("Bearer "))
        .filter(|s| s.len() == 64)
        .ok_or(UNAUTHORIZED)?;
    let mut db = pool.begin().await?;
    // Serialize this guest's writes, including account removal, multiple phones and retries.
    let id = sqlx::query_scalar(
        "SELECT id FROM guests WHERE token_hash=$1 AND expires_at>now() FOR UPDATE",
    )
    .bind(Sha256::digest(token.as_bytes()).to_vec())
    .fetch_optional(&mut *db)
    .await?
    .ok_or(UNAUTHORIZED)?;
    Ok((db, id))
}

async fn forget_guest(pool: web::Data<PgPool>, req: HttpRequest) -> Reply {
    let (mut db, id) = guest(&pool, &req).await?;
    sqlx::query("DELETE FROM guests WHERE id=$1")
        .bind(id)
        .execute(&mut *db)
        .await?;
    db.commit().await?;
    Ok(web::Json(json!({"deleted":true})))
}

async fn progress(pool: web::Data<PgPool>, req: HttpRequest) -> Reply {
    let (mut db, id) = guest(&pool, &req).await?;
    let levels: Vec<i16> =
        sqlx::query_scalar("SELECT level FROM completions WHERE owner_id=$1 ORDER BY level")
            .bind(id)
            .fetch_all(&mut *db)
            .await?;
    db.commit().await?;
    Ok(web::Json(json!({"completed":levels})))
}

#[derive(Deserialize)]
#[serde(deny_unknown_fields)]
struct Start {
    request_id: Uuid,
    level: u8,
    week_of: Option<String>,
}

fn receipt(id: Uuid, view: &View, week: Option<&str>) -> Value {
    let mut result = json!({"attempt_id":id,"revision":view.frames.len()-1,"view":view});
    if let Some(monday) = week {
        result["week_of"] = json!(monday);
    }
    result
}

async fn start(pool: web::Data<PgPool>, req: HttpRequest, body: web::Json<Start>) -> Reply {
    let (mut db, owner) = guest(&pool, &req).await?;
    if !RESCUES.contains(&body.level) {
        return Err(Fault(StatusCode::BAD_REQUEST, "unknown_level"));
    }
    let prior: Option<Value> = sqlx::query_scalar(
        "SELECT initial_receipt FROM attempts WHERE owner_id=$1 AND request_id=$2",
    )
    .bind(owner)
    .bind(body.request_id)
    .fetch_optional(&mut *db)
    .await?;
    if let Some(prior) = prior {
        if prior["view"]["level"] != body.level
            || prior["week_of"].as_str() != body.week_of.as_deref()
        {
            return Err(CONFLICT);
        }
        db.commit().await?;
        return Ok(web::Json(prior));
    }
    let count: i64 = sqlx::query_scalar("SELECT count(*) FROM attempts WHERE owner_id=$1")
        .bind(owner)
        .fetch_one(&mut *db)
        .await?;
    if count >= 500 {
        return Err(FULL);
    }
    let id = Uuid::new_v4();
    let week = body.week_of.as_deref();
    let seed = if let Some(requested) = week {
        let current = harbor::feature(&mut db).await?;
        if current.monday != requested || current.level != body.level {
            return Err(Fault(StatusCode::CONFLICT, "feature_changed"));
        }
        current.seed
    } else {
        Uuid::new_v4().as_u128() as u32
    };
    let game = Record::new(body.level, seed).map_err(|_| CORRUPT)?;
    let initial = receipt(id, &game.view().map_err(|_| CORRUPT)?, week);
    sqlx::query(
        "INSERT INTO attempts(id,owner_id,request_id,history,initial_receipt,week_of)
        VALUES($1,$2,$3,$4,$5,$6::text::date)",
    )
    .bind(id)
    .bind(owner)
    .bind(body.request_id)
    .bind(Json(game))
    .bind(&initial)
    .bind(week)
    .execute(&mut *db)
    .await?;
    db.commit().await?;
    Ok(web::Json(initial))
}

async fn load(db: &mut Db<'_>, owner: Uuid, id: Uuid) -> Result<(Record, Option<String>), Fault> {
    let (Json(record), revision, week): (Json<Record>, i16, Option<String>) = sqlx::query_as(
        "SELECT history,revision,to_char(week_of, 'YYYY-MM-DD') FROM attempts WHERE owner_id=$1 AND id=$2 FOR UPDATE",
    )
    .bind(owner)
    .bind(id)
    .fetch_optional(&mut **db)
    .await?
    .ok_or(MISSING)?;
    if record.moves.len() != revision as usize {
        return Err(CORRUPT);
    }
    Ok((record, week))
}

async fn resume(pool: web::Data<PgPool>, req: HttpRequest, path: web::Path<Uuid>) -> Reply {
    let (mut db, owner) = guest(&pool, &req).await?;
    let (game, week) = load(&mut db, owner, *path).await?;
    let current = receipt(*path, &game.view().map_err(|_| CORRUPT)?, week.as_deref());
    db.commit().await?;
    Ok(web::Json(current))
}

#[derive(Deserialize)]
#[serde(deny_unknown_fields)]
struct Move {
    action_id: Uuid,
    revision: u8,
    direction: Direction,
}

async fn play(
    pool: web::Data<PgPool>,
    req: HttpRequest,
    path: web::Path<Uuid>,
    body: web::Json<Move>,
) -> Reply {
    let id = *path;
    let (mut db, owner) = guest(&pool, &req).await?;
    let (mut game, week) = load(&mut db, owner, id).await?;
    let direction = serde_json::to_value(body.direction).map_err(|_| CORRUPT)?;
    let previous: Option<(i16, String, Value)> = sqlx::query_as(
        "SELECT revision,direction,receipt FROM actions WHERE attempt_id=$1 AND action_id=$2",
    )
    .bind(id)
    .bind(body.action_id)
    .fetch_optional(&mut *db)
    .await?;
    // Exact retries remain valid even after later turns and terminal outcomes.
    if let Some((revision, order, saved)) = previous {
        if revision != i16::from(body.revision) + 1 || direction != order {
            return Err(CONFLICT);
        }
        db.commit().await?;
        return Ok(web::Json(saved));
    }
    if usize::from(body.revision) != game.moves.len() {
        return Err(Fault(StatusCode::CONFLICT, "stale_turn"));
    }
    let view = game.play(body.direction).map_err(|err| match err {
        Invalid::Finished => Fault(StatusCode::CONFLICT, "finished"),
        Invalid::Blocked => Fault(StatusCode::UNPROCESSABLE_ENTITY, "blocked"),
        _ => CORRUPT,
    })?;
    let next = receipt(id, &view, week.as_deref());
    sqlx::query("UPDATE attempts SET history=$2, revision=revision+1 WHERE id=$1")
        .bind(id)
        .bind(Json(&game))
        .execute(&mut *db)
        .await?;
    sqlx::query("INSERT INTO actions(attempt_id,action_id,revision,direction,receipt) VALUES($1,$2,$3,$4,$5)")
        .bind(id).bind(body.action_id).bind(i16::from(body.revision)+1)
        .bind(direction.as_str().ok_or(CORRUPT)?).bind(&next).execute(&mut *db).await?;
    if view.current().outcome == Outcome::Rescued {
        sqlx::query("INSERT INTO completions(owner_id,level,attempt_id) VALUES($1,$2,$3) ON CONFLICT (owner_id,level) DO NOTHING")
            .bind(owner).bind(i16::from(game.level)).bind(id).execute(&mut *db).await?;
    }
    db.commit().await?;
    Ok(web::Json(next))
}
