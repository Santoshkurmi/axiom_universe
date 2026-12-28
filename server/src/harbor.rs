//! Server calendar and owner-scoped navigation. Contains no private game state.
use super::{Db, Fault, Reply, guest};
use actix_web::{HttpRequest, web};
use serde_json::{Value, json};
use sqlx::PgPool;

pub(super) struct Feature {
    pub monday: String,
    pub level: u8,
    pub seed: u32,
}

// Public teaching content. Alternate movement, observation and timing problems.
const ORDER: [u8; 12] = [4, 9, 10, 12, 2, 5, 13, 11, 6, 14, 3, 1];

fn selection(week: i32) -> (u8, u32) {
    let level = ORDER[week.rem_euclid(12) as usize];
    // Flip the unknown turn direction on the next catalog cycle.
    (level, week.div_euclid(12) as u32)
}

pub(super) async fn feature(db: &mut Db<'_>) -> Result<Feature, Fault> {
    let (monday, week): (String, i32) = sqlx::query_as(
        "SELECT to_char(day, 'YYYY-MM-DD'), (day - DATE '2026-12-28') / 7
         FROM (SELECT date_trunc('week', now() AT TIME ZONE 'UTC')::date AS day) calendar",
    )
    .fetch_one(&mut **db)
    .await?;
    let (level, seed) = selection(week);
    Ok(Feature {
        monday,
        level,
        seed,
    })
}

pub(super) async fn index(pool: web::Data<PgPool>, req: HttpRequest) -> Reply {
    let (mut db, owner) = guest(&pool, &req).await?;
    let current = feature(&mut db).await?;
    let routes: Vec<Value> = sqlx::query_scalar(
        "SELECT DISTINCT ON (level) jsonb_build_object(
            'attempt_id', id, 'level', level, 'revision', revision)
         FROM attempts WHERE owner_id=$1 AND week_of IS NULL
         ORDER BY level, serial_no DESC",
    )
    .bind(owner)
    .fetch_all(&mut *db)
    .await?;
    // Retain the most recent try and a separate completion fact even after a restart.
    let weeks: Vec<Value> = sqlx::query_scalar(
        "SELECT DISTINCT ON (a.week_of) jsonb_build_object(
           'week_of', to_char(a.week_of, 'YYYY-MM-DD'), 'attempt_id', a.id,
           'level', a.level, 'revision', a.revision,
           'cleared', bool_or(COALESCE(m.receipt->'view'->'frames'-> (-1) ->>'outcome' = 'rescued', false))
             OVER (PARTITION BY a.week_of))
         FROM attempts a LEFT JOIN actions m ON a.id=m.attempt_id AND m.revision=a.revision
         WHERE a.owner_id=$1 AND a.week_of IS NOT NULL
         ORDER BY a.week_of DESC, a.serial_no DESC LIMIT 6")
         .bind(owner).fetch_all(&mut *db).await?;
    let completed: Vec<i16> =
        sqlx::query_scalar("SELECT level FROM completions WHERE owner_id=$1 ORDER BY level")
            .bind(owner)
            .fetch_all(&mut *db)
            .await?;
    db.commit().await?;
    Ok(web::Json(json!({
        "completed":completed,"routes":routes,"weeks":weeks,
        "featured":{"week_of":current.monday,"level":current.level}
    })))
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn calendar_covers_public_catalog_and_changes_law_on_repeat() {
        let mut cycle: Vec<_> = (0..12).map(|i| selection(i).0).collect();
        cycle.sort_unstable();
        assert_eq!(cycle, axiom_core::RESCUES);
        for i in -24..24 {
            let (level, seed) = selection(i);
            let (repeat, other) = selection(i + 12);
            assert_eq!(level, repeat);
            assert_ne!(seed & 1, other & 1);
        }
    }
}
