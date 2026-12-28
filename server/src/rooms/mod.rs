//! Private, opt-in, unranked matches. Only an authenticated participant may read a room.
mod admission;
use super::{CONFLICT, CORRUPT, Db, Fault, Move, Reply, guest};
use actix_web::{HttpRequest, http::StatusCode, web};
use axiom_core::{
    Invalid,
    mirror::{Player, Series},
};
use serde_json::{Value, json};
use sqlx::{PgPool, types::Json};
use uuid::Uuid;

const UNAVAILABLE: Fault = Fault(StatusCode::NOT_FOUND, "room_unavailable");
const BUSY: Fault = Fault(StatusCode::CONFLICT, "already_in_room");
const LIMITED: Fault = Fault(StatusCode::TOO_MANY_REQUESTS, "room_limit");

pub(super) fn routes(cfg: &mut web::ServiceConfig) {
    cfg.service(
        web::scope("/rooms")
            .route("", web::get().to(list))
            .route("", web::post().to(admission::create))
            .route("/join", web::post().to(admission::join))
            .route("/{id}", web::get().to(show))
            .route("/{id}", web::delete().to(remove))
            .route("/{id}/moves", web::post().to(play)),
    );
}

#[derive(sqlx::FromRow)]
struct Room {
    id: Uuid,
    host: Uuid,
    visitor: Option<Uuid>,
    complete: bool,
    invite: String,
    series: Json<Series>,
    deadline: String,
}

impl Room {
    fn player(&self, user: Uuid) -> Result<Player, Fault> {
        if user == self.host {
            Ok(Player::Host)
        } else if self.visitor == Some(user) {
            Ok(Player::Visitor)
        } else {
            Err(UNAVAILABLE)
        }
    }

    fn public(&self, user: Uuid) -> Result<Value, Fault> {
        let player = self.player(user)?;
        let mut out = json!({"id":self.id,"player":player.number(),"deadline":self.deadline,
            "revision":self.series.revision(player)});
        if self.visitor.is_none() {
            out["status"] = json!("inviting");
            out["invite"] = json!(self.invite);
            return Ok(out);
        }
        let visible = self.series.sheet_for(player).map_err(|_| CORRUPT)?;
        if self.complete == visible.results.is_empty() {
            return Err(CORRUPT);
        }
        out["status"] = json!(if self.complete {
            "complete"
        } else if visible.current.is_some() {
            "playing"
        } else {
            "submitted"
        });
        // Provide the player's own terminal feedback, never the other seat's position.
        if !self.complete
            && visible
                .current
                .as_ref()
                .is_none_or(|c| c.board.frames.len() == 1)
            && let Some(last) = self.series.previous_for(player).map_err(|_| CORRUPT)?
        {
            out["previous"] = json!(last);
        }
        if self.complete || visible.current.is_some() {
            out["sheet"] = json!(visible);
        }
        Ok(out)
    }
}

async fn locked(db: &mut Db<'_>, user: Uuid, id: Uuid) -> Result<Room, Fault> {
    sqlx::query_as(
        r#"SELECT id,host,visitor,invite,series,complete,
            to_char(deadline AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"') AS deadline
            FROM friendly_rooms WHERE id=$1 AND (host=$2 OR visitor=$2)
            AND deadline > clock_timestamp() FOR UPDATE"#,
    )
    .bind(id)
    .bind(user)
    .fetch_optional(&mut **db)
    .await?
    .ok_or(UNAVAILABLE)
}

async fn list(pool: web::Data<PgPool>, req: HttpRequest) -> Reply {
    let (mut db, user) = guest(&pool, &req).await?;
    let entries: Vec<Value> = sqlx::query_scalar(
        r#"SELECT jsonb_build_object('id',id,'complete',complete,
            'deadline',to_char(deadline AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"'))
            FROM friendly_rooms WHERE (host=$1 OR visitor=$1) AND deadline > clock_timestamp()
            ORDER BY complete,opened_at DESC LIMIT 9"#,
    )
    .bind(user)
    .fetch_all(&mut *db)
    .await?;
    db.commit().await?;
    Ok(web::Json(json!({"rooms":entries})))
}

async fn show(pool: web::Data<PgPool>, req: HttpRequest, id: web::Path<Uuid>) -> Reply {
    let (mut db, user) = guest(&pool, &req).await?;
    let view = locked(&mut db, user, *id).await?.public(user)?;
    db.commit().await?;
    Ok(web::Json(view))
}

async fn remove(pool: web::Data<PgPool>, req: HttpRequest, id: web::Path<Uuid>) -> Reply {
    let (mut db, user) = guest(&pool, &req).await?;
    // Idempotent and identical on unknown, expired and non-member IDs.
    sqlx::query("DELETE FROM friendly_rooms WHERE id=$1 AND (host=$2 OR visitor=$2)")
        .bind(*id)
        .bind(user)
        .execute(&mut *db)
        .await?;
    db.commit().await?;
    Ok(web::Json(json!({"removed":true})))
}

async fn play(
    pool: web::Data<PgPool>,
    req: HttpRequest,
    path: web::Path<Uuid>,
    body: web::Json<Move>,
) -> Reply {
    let (mut db, user) = guest(&pool, &req).await?;
    let mut room = locked(&mut db, user, *path).await?;
    let player = room.player(user)?;
    let seat = player.number() as i16;
    let direction = json!(body.direction);
    let key = i16::from(body.revision);
    let prior: Option<(i16, String, Value)> = sqlx::query_as(
        "SELECT revision,direction,receipt FROM friendly_actions
         WHERE room_id=$1 AND seat=$2 AND action_id=$3",
    )
    .bind(room.id)
    .bind(seat)
    .bind(body.action_id)
    .fetch_optional(&mut *db)
    .await?;
    if let Some((revision, order, receipt)) = prior {
        if revision != key || direction != order {
            return Err(CONFLICT);
        }
        db.commit().await?;
        return Ok(web::Json(receipt));
    }
    if room.visitor.is_none()
        || room.complete
        || usize::from(body.revision) != room.series.revision(player)
    {
        return Err(Fault(StatusCode::CONFLICT, "not_your_turn"));
    }
    let sheet = room
        .series
        .play_for(player, body.direction)
        .map_err(|e| match e {
            Invalid::Blocked => Fault(StatusCode::UNPROCESSABLE_ENTITY, "blocked"),
            Invalid::Finished => Fault(StatusCode::CONFLICT, "submitted"),
            _ => CORRUPT,
        })?;
    let done = !sheet.results.is_empty();
    // Both seats and the one final scorecard are reconstructed from accepted actions.
    // Check the deadline again at mutation time, including after any row-lock wait.
    let updated = sqlx::query(
        "UPDATE friendly_rooms SET series=$2, complete=$3,
         deadline=CASE WHEN $3 THEN LEAST(now()+interval '7 days',
             (SELECT min(expires_at) FROM guests WHERE id IN (host,visitor))) ELSE deadline END
         WHERE id=$1 AND deadline>clock_timestamp()",
    )
    .bind(room.id)
    .bind(&room.series)
    .bind(done)
    .execute(&mut *db)
    .await?;
    if updated.rows_affected() != 1 {
        return Err(UNAVAILABLE);
    }
    let receipt = locked(&mut db, user, room.id).await?.public(user)?;
    sqlx::query(
        "INSERT INTO friendly_actions(room_id,seat,action_id,revision,direction,receipt)
        VALUES($1,$2,$3,$4,$5,$6)",
    )
    .bind(room.id)
    .bind(seat)
    .bind(body.action_id)
    .bind(key)
    .bind(direction.as_str().ok_or(CORRUPT)?)
    .bind(&receipt)
    .execute(&mut *db)
    .await?;
    db.commit().await?;
    Ok(web::Json(receipt))
}
