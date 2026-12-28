use super::{BUSY, LIMITED, UNAVAILABLE, locked};
use crate::{Db, Fault, Reply, guest};
use actix_web::{HttpRequest, web};
use axiom_core::mirror::Series;
use serde::Deserialize;
use sqlx::{PgPool, types::Json};
use uuid::Uuid;

#[derive(Deserialize)]
#[serde(deny_unknown_fields)]
pub(super) struct Create {
    request_id: Uuid,
}

#[derive(Deserialize)]
#[serde(deny_unknown_fields)]
pub(super) struct Join {
    invite: String,
}

// guest() holds the participant's row until commit, serializing create vs join.
async fn occupied(db: &mut Db<'_>, user: Uuid) -> Result<bool, Fault> {
    Ok(sqlx::query_scalar(
        "SELECT EXISTS(SELECT FROM friendly_rooms WHERE (host=$1 OR visitor=$1)
            AND NOT complete AND deadline>clock_timestamp())",
    )
    .bind(user)
    .fetch_one(&mut **db)
    .await?)
}

pub(super) async fn create(
    pool: web::Data<PgPool>,
    req: HttpRequest,
    body: web::Json<Create>,
) -> Reply {
    let (mut db, user) = guest(&pool, &req).await?;
    let prior: Option<Uuid> = sqlx::query_scalar(
        "SELECT room_id FROM friendly_creations WHERE host=$1 AND request_id=$2",
    )
    .bind(user)
    .bind(body.request_id)
    .fetch_optional(&mut *db)
    .await?;
    if let Some(id) = prior {
        let existing = locked(&mut db, user, id).await?.public(user)?;
        db.commit().await?;
        return Ok(web::Json(existing));
    }
    if occupied(&mut db, user).await? {
        return Err(BUSY);
    }
    let count:i64=sqlx::query_scalar(
        "SELECT count(*) FROM friendly_creations WHERE host=$1 AND created_at > now()-interval '24 hours'")
        .bind(user).fetch_one(&mut *db).await?;
    if count >= 12 {
        return Err(LIMITED);
    }
    // Trim old material at admission. Queries independently enforce expiry.
    sqlx::query("DELETE FROM friendly_rooms WHERE deadline<=now()")
        .execute(&mut *db)
        .await?;
    let room = Uuid::new_v4();
    let series = Series::new(Uuid::new_v4().as_u128() as u32);
    // The invite is independent of both the room ID and hidden game state.
    let invite = Uuid::new_v4().simple().to_string()[..12].to_ascii_uppercase();
    sqlx::query(
        "INSERT INTO friendly_rooms(id,host,invite,series,deadline)
        SELECT $1,id,$3,$4,LEAST(expires_at,now()+interval '30 minutes') FROM guests WHERE id=$2",
    )
    .bind(room)
    .bind(user)
    .bind(invite)
    .bind(Json(series))
    .execute(&mut *db)
    .await?;
    sqlx::query("INSERT INTO friendly_creations(host,request_id,room_id) VALUES($1,$2,$3)")
        .bind(user)
        .bind(body.request_id)
        .bind(room)
        .execute(&mut *db)
        .await?;
    let view = locked(&mut db, user, room).await?.public(user)?;
    db.commit().await?;
    Ok(web::Json(view))
}

pub(super) async fn join(
    pool: web::Data<PgPool>,
    req: HttpRequest,
    body: web::Json<Join>,
) -> Reply {
    let (mut db, user) = guest(&pool, &req).await?;
    let invite = body.invite.trim().to_ascii_uppercase();
    // Count unsuccessful attempts too. A rejected lookup must not roll this counter back.
    let count: i32 = sqlx::query_scalar(
        "INSERT INTO friendly_join_limits (guest_id,minute,requests)
         VALUES($1,clock_timestamp(),1)
         ON CONFLICT (guest_id) DO UPDATE SET
           minute=CASE WHEN friendly_join_limits.minute + interval '1 minute' <= excluded.minute
               THEN excluded.minute ELSE friendly_join_limits.minute END,
           requests=CASE WHEN friendly_join_limits.minute + interval '1 minute' > excluded.minute
              THEN least(friendly_join_limits.requests+1,11) ELSE 1 END
         RETURNING requests",
    )
    .bind(user)
    .fetch_one(&mut *db)
    .await?;
    if count > 10 {
        db.commit().await?;
        return Err(LIMITED);
    }
    if invite.len() != 12 || !invite.bytes().all(|b| b.is_ascii_hexdigit()) {
        db.commit().await?;
        return Err(UNAVAILABLE);
    }
    let target: Option<(Uuid, Option<Uuid>)> = sqlx::query_as(
        "SELECT id,visitor FROM friendly_rooms WHERE invite=$1 AND host<>$2
          AND (visitor IS NULL OR visitor=$2) AND deadline>clock_timestamp() FOR UPDATE",
    )
    .bind(invite)
    .bind(user)
    .fetch_optional(&mut *db)
    .await?;
    let Some((id, visitor)) = target else {
        db.commit().await?;
        return Err(UNAVAILABLE);
    };
    if visitor.is_none() {
        if occupied(&mut db, user).await? {
            db.commit().await?;
            return Err(BUSY);
        }
        let affected = sqlx::query(
            "UPDATE friendly_rooms SET visitor=$2,
             deadline=LEAST(now()+interval '24 hours',
                (SELECT min(expires_at) FROM guests WHERE id IN (friendly_rooms.host,$2)))
             WHERE id=$1 AND visitor IS NULL AND deadline>clock_timestamp()",
        )
        .bind(id)
        .bind(user)
        .execute(&mut *db)
        .await?;
        if affected.rows_affected() != 1 {
            db.commit().await?;
            return Err(UNAVAILABLE);
        }
    }
    // The original visitor may repeat a lost join even after moves were made.
    let view = locked(&mut db, user, id).await?.public(user)?;
    db.commit().await?;
    Ok(web::Json(view))
}
