use axiom_core::{Direction::*, Invalid, Outcome::*, RESCUES, Record};

#[test]
fn twelve_connected_stations_preserve_the_local_only_slots() {
    assert_eq!(RESCUES, [1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14]);
    for level in RESCUES {
        assert!(Record::new(level, 0).is_ok());
    }
}

#[test]
fn bay_probe_separates_laws_and_allows_a_recovery() {
    let mut right = Record::new(9, 0).unwrap();
    let mut left = Record::new(9, 1).unwrap();
    assert_eq!(right.view(), left.view());
    assert_eq!(right.play(East).unwrap().current().sentinel, 5);
    assert!(left.play(East).unwrap().current().blocked);
    assert_eq!(left.play(West).unwrap().current().outcome, Rescued);
    for input in [West, West, East] {
        right.play(input).unwrap();
    }
    assert_eq!(right.view().unwrap().current().outcome, Rescued);
}

#[test]
fn ferry_can_enter_a_vacated_cell_and_projection_cannot_power_the_pad() {
    let mut ferry = Record::new(10, 0).unwrap();
    let first = ferry.play(East).unwrap();
    assert_eq!(first.frames[0].sentinel, first.current().skiff);
    assert_eq!(first.current().outcome, Active);
    for d in [North, East, North] {
        ferry.play(d).unwrap();
    }
    assert_eq!(ferry.view().unwrap().current().outcome, Rescued);
    let mut witness = Record::new(11, 0).unwrap();
    let view = witness.view().unwrap();
    assert_eq!(view.current().projection, Some(view.pad));
    assert_ne!(view.current().sentinel, view.pad);
    for d in [West, West, North, North] {
        witness.play(d).unwrap();
    }
    let end = witness.view().unwrap();
    assert_eq!(end.current().projection, Some(16));
    assert_eq!(end.current().outcome, Rescued);
}

#[test]
fn invalid_input_does_not_shift_the_queue() {
    let mut r = Record::new(12, 0).unwrap();
    let first = r.play(North).unwrap();
    assert_eq!(first.current().queued, Some(North));
    assert_eq!(first.current().response, None);
    assert!(!first.current().blocked);
    assert_eq!(r.play(West), Err(Invalid::Blocked));
    assert_eq!(r.view().unwrap(), first);
    assert_eq!(r.play(East).unwrap().current().response, Some(East));
    r.play(East).unwrap();
    let last = r.play(North).unwrap();
    assert_eq!(last.current().response, Some(South));
    assert_eq!(last.current().outcome, Rescued);
    assert_eq!(r.view().unwrap(), last);
}

#[test]
fn leave_the_berth_and_reenter_after_a_stop() {
    let mut r = Record::new(13, 0).unwrap();
    r.play(North).unwrap();
    let near = r.play(North).unwrap();
    assert_eq!(near.current().skiff, near.berth);
    assert_eq!(near.current().outcome, Active);
    assert!(r.play(West).unwrap().current().blocked);
    assert_eq!(r.play(East).unwrap().current().outcome, Rescued);
}

#[test]
fn fare_changes_after_exactly_two_accepted_moves() {
    let mut r = Record::new(14, 0).unwrap();
    r.play(North).unwrap();
    assert_eq!(r.play(East).unwrap().current().response, Some(South));
    assert_eq!(r.play(East).unwrap().current().response, Some(North));
    let last = r.play(North).unwrap();
    assert_eq!(last.current().outcome, Rescued);
    assert_eq!(last.current().response, Some(West));
}

#[test]
fn maintenance_bay_hides_the_direction_of_an_ambiguous_stop() {
    let mut right = Record::new(9, 0).unwrap();
    let mut left = Record::new(9, 1).unwrap();
    for order in [North, South] {
        let a = right.play(order).unwrap();
        let b = left.play(order).unwrap();
        assert_eq!(a, b);
        assert!(a.current().blocked);
        assert_eq!(a.current().response, None);
        assert_eq!(
            serde_json::to_value(a).unwrap(),
            serde_json::to_value(b).unwrap()
        );
    }
    // A genuine probe separates the observations.
    assert_ne!(right.play(East), left.play(East));
}
