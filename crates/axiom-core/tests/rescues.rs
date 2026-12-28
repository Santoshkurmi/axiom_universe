use axiom_core::{Direction::*, Invalid, Outcome::*, Record};

#[test]
fn published_routes_and_replay_round_trip() {
    for (level, seed, route, pickup) in [
        (1, 0, vec![North, East, East, North], false),
        (2, 0, vec![East, North, East, North], false),
        (3, 0, vec![North, North, East, East], false),
        (4, 0, vec![East, North, East, South], false),
        (5, 0, vec![North, West, East, South], false),
        (5, 1, vec![North, East, West, South], false),
        (6, 0, vec![North, North, East, North, East], false),
        (6, 0, vec![North, North, East, East, North], false),
        (
            6,
            0,
            vec![North, East, North, North, North, South, East],
            true,
        ),
    ] {
        let mut record = Record::new(level, seed).unwrap();
        for order in route {
            let observed = record.play(order).unwrap();
            let saved = serde_json::to_vec(&record).unwrap();
            let loaded: Record = serde_json::from_slice(&saved).unwrap();
            assert_eq!(loaded.view().unwrap(), observed);
        }
        let view = record.view().unwrap();
        assert_eq!(view.current().outcome, Rescued);
        assert_eq!(view.current().picked_up, pickup);
        assert!(view.legal.is_empty());
        let before = record.clone();
        assert_eq!(record.play(North), Err(Invalid::Finished));
        assert_eq!(record, before);
    }
}

#[test]
fn hidden_law_is_observed_only_after_a_move() {
    let mut a = Record::new(5, 0).unwrap();
    let mut b = Record::new(5, 1).unwrap();
    assert_eq!(a.view(), b.view());
    assert_eq!(a.play(North).unwrap().current().sentinel, 3);
    assert_eq!(b.play(North).unwrap().current().sentinel, 1);
    for d in [East, West, South] {
        a.play(d).unwrap();
    }
    assert_eq!(a.view().unwrap().current().outcome, Exhausted);
}

#[test]
fn invalid_moves_do_not_spend_beats_and_wall_can_hold_the_machine() {
    let mut game = Record::new(1, 0).unwrap();
    let event = game.play(East).unwrap();
    assert!(event.current().blocked);
    assert_eq!(event.current().sentinel, 0);
    for order in [East, North, North] {
        game.play(order).unwrap();
    }
    let near = game.view().unwrap();
    assert_eq!(near.current().outcome, Active);
    assert_eq!((near.current().skiff, near.current().sentinel), (8, 2));
    let mut b = Record::new(4, 0).unwrap();
    assert_eq!(b.play(South), Err(Invalid::Blocked));
    b.play(West).unwrap();
    assert_eq!(b.play(North), Err(Invalid::Blocked));
    assert_eq!(b.moves, vec![West]);
}

#[test]
fn reject_corrupt_histories_and_collision_continuation() {
    assert_eq!(Record::new(0, 0), Err(Invalid::Level));
    let mut game = Record::new(3, 0).unwrap();
    assert_eq!(game.play(East).unwrap().current().outcome, Collision);
    game.moves.push(North);
    assert_eq!(game.view(), Err(Invalid::Finished));
    game.moves = vec![East; 5];
    assert_eq!(game.view(), Err(Invalid::TooLong));
    game.edition = 0;
    assert_eq!(game.view(), Err(Invalid::Edition));
}
