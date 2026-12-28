use axiom_core::{Direction::*, Invalid, Outcome::*, Record, STUDIO};

#[test]
fn recorded_order_is_spent_even_when_blocked() {
    let mut record = Record::new(STUDIO, 0).unwrap();
    record.pontoon = Some(7); // C2
    let initial = record.view().unwrap();
    assert_eq!(
        initial.recording.unwrap(),
        [East, East, North, East, South, East]
    );
    assert_eq!(record.play(South), Err(Invalid::Blocked));
    assert!(record.moves.is_empty());
    for (i, (direction, tug)) in [
        (East, 11),
        (North, 12),
        (East, 12),
        (South, 13),
        (East, 18),
        (East, 19),
    ]
    .into_iter()
    .enumerate()
    {
        let view = record.play(direction).unwrap();
        assert_eq!(view.current().sentinel, tug);
        assert_eq!(view.current().blocked, i == 2);
        assert_eq!(view.current().picked_up, i >= 1);
        assert_eq!(
            view.current().outcome,
            if i == 5 { Rescued } else { Active }
        );
    }
    assert_eq!(record.play(West), Err(Invalid::Finished));
    let mut no_pontoon = record.clone();
    no_pontoon.pontoon = None;
    let missed = no_pontoon.view().unwrap();
    assert_eq!(missed.current().sentinel, 14);
    assert_eq!(missed.current().outcome, Exhausted);
    assert_eq!(record.view().unwrap().current().outcome, Rescued);
}

#[test]
fn basic_gate_is_separate_from_passenger_ending() {
    let mut record = Record::new(STUDIO, 0).unwrap();
    record.pontoon = Some(7);
    for order in [East, West, East, East, East, East] {
        record.play(order).unwrap();
    }
    let view = record.view().unwrap();
    assert_eq!(view.current().outcome, Rescued);
    assert!(!view.current().picked_up);
}

#[test]
fn occupied_cells_and_cross_mode_edits_are_forbidden() {
    let mut record = Record::new(STUDIO, 0).unwrap();
    for cell in [10, 16, 19, 20, 24, 25, 255] {
        record.pontoon = Some(cell);
        assert_eq!(record.view(), Err(Invalid::Pontoon));
    }
    record.level = 1;
    record.pontoon = Some(3);
    assert_eq!(record.view(), Err(Invalid::Pontoon));
}
