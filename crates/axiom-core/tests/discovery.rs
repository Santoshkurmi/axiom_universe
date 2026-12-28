use axiom_core::discovery::{Command::*, Discovery, Error, Game, Phase, Pick};

#[test]
fn save_read_and_archive_are_deterministic_and_bounded() {
    for game in [Game::Orbit, Game::Delta, Game::Freight] {
        let mut s = Discovery::new(game, u32::MAX);
        for stage in 1..=40 {
            let v = s.apply(game, Open).unwrap();
            assert_eq!(v.stage, stage);
            assert_eq!(v.cleared, stage - 1);
            assert_eq!(v.phase, Phase::Planning);
            assert!(!v.ready);
            assert_eq!(s.apply(game, Submit), Err(Error::Incomplete));
            assert_eq!(s.apply(game, Next), Err(Error::Locked));
            let planned = s.apply(game, Plan { pick: v.hint }).unwrap();
            assert!(planned.ready);
            let raw = serde_json::to_string(&s).unwrap();
            assert!(raw.len() < 8192);
            s = serde_json::from_str(&raw).unwrap();
            assert_eq!(planned, s.apply(game, Open).unwrap());
            let win = s.apply(game, Submit).unwrap();
            assert_eq!(win.phase, Phase::Won);
            assert_eq!(s.apply(game, Submit), Err(Error::Locked));
            assert_eq!(s.apply(game, Retry), Err(Error::Locked));
            let next = s.apply(game, Next).unwrap();
            assert!(next.archive.len() <= 6);
            let original = s.clone();
            let played = s.apply(game, Review { stage }).unwrap();
            assert_eq!(s, original);
            assert_eq!(played.scene, win.scene);
            assert_eq!(played.pick, win.pick);
            assert!(played.reviewing);
        }
        assert_eq!(
            s.apply(game, Review { stage: 1 }),
            Err(Error::MissingReplay)
        );
    }
}

#[test]
fn retries_keep_feedback_and_do_not_award_a_miss() {
    for (game, pick) in [
        (
            Game::Orbit,
            Pick::Orbit {
                rail: Some(0),
                wait: 0,
            },
        ),
        (
            Game::Delta,
            Pick::Delta {
                starts: vec![Some(1)],
            },
        ),
        (Game::Freight, Pick::Freight { order: vec![0, 1] }),
    ] {
        let mut s = Discovery::new(game, 100);
        s.apply(game, Plan { pick: pick.clone() }).unwrap();
        let fail = s.apply(game, Submit).unwrap();
        assert_eq!((fail.phase, fail.cleared, fail.misses), (Phase::Miss, 0, 1));
        let retry = s.apply(game, Retry).unwrap();
        assert_eq!(retry.pick, pick);
        assert_eq!(retry.phase, Phase::Planning);
        assert!(!s.apply(game, Clear).unwrap().ready);
    }
}

#[test]
fn rejected_choices_cannot_replace_a_plan() {
    let mut s = Discovery::new(Game::Delta, 7);
    let original = s.clone();
    assert_eq!(s.apply(Game::Orbit, Open), Err(Error::WrongGame));
    assert_eq!(
        s.apply(
            Game::Delta,
            Plan {
                pick: Pick::Freight { order: vec![1, 0] }
            }
        ),
        Err(Error::WrongGame)
    );
    assert_eq!(
        s.apply(
            Game::Delta,
            Plan {
                pick: Pick::Delta {
                    starts: vec![Some(3)]
                }
            }
        ),
        Err(Error::Illegal)
    );
    assert_eq!(s, original);
}

#[test]
fn unknown_editions_and_broken_history_stop_cleanly() {
    let mut raw = serde_json::to_value(Discovery::new(Game::Freight, 0)).unwrap();
    for (key, value, expected) in [
        ("edition", 2, Error::Edition),
        ("stage", 0, Error::InvalidSave),
        ("stage", 9, Error::InvalidSave),
    ] {
        let mut modified = raw.clone();
        modified[key] = serde_json::json!(value);
        let mut s: Discovery = serde_json::from_value(modified).unwrap();
        assert_eq!(s.apply(Game::Freight, Open), Err(expected));
    }
    raw["submitted"] = serde_json::json!(true);
    let mut invalid: Discovery = serde_json::from_value(raw).unwrap();
    assert_eq!(invalid.apply(Game::Freight, Open), Err(Error::InvalidSave));
}

#[test]
fn a_new_puzzle_changes_the_visible_setup_across_every_transition() {
    for game in [Game::Orbit, Game::Delta, Game::Freight] {
        for seed in [0, 1, 37, u32::MAX] {
            let mut slot = Discovery::new(game, seed);
            let mut previous = slot.apply(game, Open).unwrap();
            for _ in 0..50 {
                slot.apply(
                    game,
                    Plan {
                        pick: previous.hint,
                    },
                )
                .unwrap();
                slot.apply(game, Submit).unwrap();
                let next = slot.apply(game, Next).unwrap();
                assert_ne!(previous.scene, next.scene);
                previous = next;
            }
        }
    }
}
