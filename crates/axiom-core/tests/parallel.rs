use axiom_core::{
    Direction::{self, *},
    Invalid,
    mirror::{
        Player::{self, *},
        Series,
    },
};

const LINE: [Direction; 13] = [
    North, East, East, North, North, West, East, South, North, North, East, North, East,
];

#[test]
fn either_player_can_go_first_without_leaking_results() {
    for (first, second) in [(Host, Visitor), (Visitor, Host)] {
        let mut series = Series::new(0);
        let untouched = series.sheet_for(second).unwrap();
        for (i, d) in LINE.iter().enumerate() {
            let out = series.play_for(first, *d).unwrap();
            assert!(out.results.is_empty());
            assert_eq!(series.sheet_for(second).unwrap(), untouched);
            assert_eq!(series.revision(first), i + 1);
            assert_eq!(series.revision(second), 0);
        }
        assert!(series.sheet_for(first).unwrap().current.is_none());
        assert_eq!(series.play_for(first, East), Err(Invalid::Finished));
        for (i, d) in LINE.iter().enumerate() {
            let out = series.play_for(second, *d).unwrap();
            if i + 1 < LINE.len() {
                assert!(out.results.is_empty());
                assert!(series.sheet_for(first).unwrap().results.is_empty());
            }
        }
        let card = series.sheet_for(second).unwrap();
        assert_eq!(card, series.sheet_for(first).unwrap());
        assert_eq!(card.results.len(), 3);
        assert!(
            card.results
                .iter()
                .all(|r| r.first_halves == 1 && r.divergence.is_none())
        );
    }
}

#[test]
fn independently_saved_interleaved_turns_survive_restore() {
    let mut s = Series::new(0);
    for d in LINE {
        for p in [Player::Visitor, Player::Host] {
            let shown = s.play_for(p, d).unwrap();
            s = serde_json::from_str(&serde_json::to_string(&s).unwrap()).unwrap();
            assert_eq!(s.sheet_for(p).unwrap(), shown);
        }
    }
    assert_eq!(s.revision(Host), s.revision(Visitor));
    assert_eq!(s.sheet().unwrap(), s.sheet_for(Host).unwrap());
}

#[test]
fn opponent_board_and_hidden_state_are_absent() {
    let mut s = Series::new(0);
    s.play_for(Visitor, South).unwrap();
    let before = s.clone();
    assert_eq!(s.play_for(Visitor, South), Err(Invalid::Blocked));
    assert_eq!(s, before);
    let raw = serde_json::to_value(s.sheet_for(Host).unwrap()).unwrap();
    assert!(raw.get("seed").is_none() && raw.get("orders").is_none());
    assert_eq!(
        raw["current"]["board"]["frames"].as_array().unwrap().len(),
        1
    );
    assert_eq!(raw["current"]["player"], 1);
    assert_eq!(raw["results"], serde_json::json!([]));
    assert_eq!(s.sheet(), Err(Invalid::TurnOrder));
}

#[test]
fn personal_feedback_never_crosses_the_player_boundary() {
    let mut series = Series::new(0);
    for d in &LINE[..4] {
        series.play_for(Host, *d).unwrap();
    }
    let feedback = series.previous_for(Host).unwrap().unwrap();
    assert_eq!(feedback.level, 1);
    assert_eq!(feedback.current().outcome, axiom_core::Outcome::Rescued);
    assert_eq!(series.previous_for(Visitor).unwrap(), None);
    for d in LINE {
        series.play_for(Visitor, d).unwrap();
    }
    assert_eq!(series.previous_for(Host).unwrap(), Some(feedback));
    assert_eq!(series.previous_for(Visitor).unwrap().unwrap().level, 6);
}
