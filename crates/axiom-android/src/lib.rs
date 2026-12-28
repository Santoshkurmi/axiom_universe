//! The sole Android boundary. Only the local game uses this API.
//! JSON snapshots use the same View schema as a service receipt.
use axiom_core::{Direction, Record};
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
}
