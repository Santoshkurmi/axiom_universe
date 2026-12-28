//! The sole Android boundary. Only the local game uses this API.
//! JSON snapshots use the same View schema as a service receipt.
use axiom_core::{Direction, Record, mirror::Series};
use serde::Deserialize;
use serde_json::{Value, json};

uniffi::setup_scaffolding!();

#[uniffi::export]
pub fn local_turn(save: String, direction: Option<String>) -> String {
    resolve(&save, direction.as_deref()).to_string()
}

fn resolve(save: &str, direction: Option<&str>) -> Value {
    if save.len() > 2048 {
        return json!({"error":"too_large"});
    }
    let Ok(mut game) = serde_json::from_str::<Record>(save) else {
        return json!({"error":"invalid_save"});
    };
    let result = match direction {
        None => game.view(),
        Some(raw) => {
            let Ok(order) = Direction::deserialize(serde_json::Value::String(raw.to_owned()))
            else {
                return json!({"error":"invalid_direction"});
            };
            game.play(order)
        }
    };
    match result {
        Ok(view) => json!({"save":game, "view":view, "facts":view.observations()}),
        Err(e) => json!({"error":e}),
    }
}

// The opaque save is only for this phone. Presentation consumes the redacted sheet.
#[uniffi::export]
pub fn mirror_turn(save: Option<String>, seed: i32, direction: Option<String>) -> String {
    let mut series = match save {
        None => Series::new(seed as u32),
        Some(raw) => {
            if raw.len() > 4096 {
                return json!({"error":"too_large"}).to_string();
            }
            let Ok(series) = serde_json::from_str::<Series>(&raw) else {
                return json!({"error":"invalid_save"}).to_string();
            };
            series
        }
    };
    let result = match direction {
        None => series.sheet(),
        Some(raw) => {
            let Ok(order) = Direction::deserialize(Value::String(raw)) else {
                return json!({"error":"invalid_direction"}).to_string();
            };
            series.play(order)
        }
    };
    match result {
        Ok(sheet) => json!({"save":json!(series).to_string(),"sheet":sheet}),
        Err(e) => json!({"error":e}),
    }
    .to_string()
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn valid_snapshot_round_trips_and_can_continue() {
        let initial = serde_json::to_string(&Record::new(1, 99).unwrap()).unwrap();
        let raw = local_turn(initial, Some("north".into()));
        let reply: Value = serde_json::from_str(&raw).unwrap();
        assert_eq!(reply["view"]["frames"][1]["skiff"], 11);
        assert_eq!(reply["save"]["moves"], json!(["north"]));
        let save = reply["save"].to_string();
        assert_eq!(resolve(&save, None), reply);
        assert_eq!(
            resolve(&save, Some("east"))["view"]["frames"][2]["skiff"],
            12
        );
    }
    #[test]
    fn malformed_or_illegal_inputs_never_return_a_partial_save() {
        let save = serde_json::to_string(&Record::new(6, 0).unwrap()).unwrap();
        for (raw, action, error) in [
            ("{}", None, "invalid_save"),
            ("[]", None, "invalid_save"),
            (&"x".repeat(2049), None, "too_large"),
            (&save, Some("south"), "blocked"),
            (&save, Some("skip"), "invalid_direction"),
            (
                &save.replace("\"edition\":1", "\"edition\":2"),
                None,
                "edition",
            ),
        ] {
            assert_eq!(resolve(raw, action), json!({"error":error}));
        }
    }

    #[test]
    fn mirror_save_round_trip_and_malformed_inputs() {
        let first: Value = serde_json::from_str(&mirror_turn(None, 0, None)).unwrap();
        assert_eq!(first["sheet"]["results"], json!([]));
        let saved = first["save"].as_str().unwrap().to_owned();
        let next: Value =
            serde_json::from_str(&mirror_turn(Some(saved.clone()), 44, Some("north".into())))
                .unwrap();
        assert_eq!(next["sheet"]["current"]["board"]["frames"][1]["skiff"], 11);
        assert!(mirror_turn(Some(saved), 0, Some("skip".into())).contains("invalid_direction"));
        assert!(mirror_turn(Some("bad".into()), 0, None).contains("invalid_save"));
    }
}
