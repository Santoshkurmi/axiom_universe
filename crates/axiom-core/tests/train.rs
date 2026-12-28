use axiom_core::{
    Direction::{self, *},
    Outcome::*,
    RESCUES, Record, View,
    train::*,
};

fn sail(stop: u8, seed: u32, route: &[Direction]) -> View {
    let mut r = Record::new(stop, seed).unwrap();
    for &d in route {
        assert!(r.view().unwrap().journey.unwrap().onward.is_empty());
        let accepted = r.play(d).unwrap();
        assert_eq!(r.view().unwrap(), accepted);
    }
    r.view().unwrap()
}

#[test]
fn expedition_forks_only_after_the_ticket_rescue() {
    assert!((SIGNAL..=SURFACE).all(|s| !RESCUES.contains(&s)));
    let signal = sail(SIGNAL, 0, &[North, East, East, North]);
    assert_eq!(signal.journey.unwrap().onward, [TICKET]);
    let failed = sail(TICKET, 0, &[East]);
    assert_eq!(failed.current().outcome, Collision);
    assert!(failed.journey.unwrap().onward.is_empty());
    let short = sail(TICKET, 0, &[North, North, East, North, East]);
    assert_eq!(short.journey.unwrap().onward, [UNDERPASS, SURFACE]);
    let collected = sail(TICKET, 0, &[North, East, North, North, North, South, East]);
    assert_eq!(collected.journey.unwrap().onward, [TOWER, SURFACE]);
}

#[test]
fn brace_absorbs_a_surge_that_would_divert_the_ring() {
    for seed in [0, 1] {
        let order = [North, East, East, North];
        let dry = sail(UNDERPASS, seed, &order);
        let tide = sail(TOWER, seed, &order);
        assert_eq!(dry.current().outcome, Rescued);
        assert_eq!(tide.current().outcome, Exhausted);
        let t = tide.journey.unwrap().surge.unwrap() as usize;
        assert_eq!(dry.frames[t].response, Some(South));
        assert_eq!(tide.frames[t].response, Some(East));
    }
}

#[test]
fn surveyed_routes_and_the_long_railway_stay_open() {
    for (seed, route) in [
        (0, [North, North, East, East]),
        (1, [North, East, North, East]),
    ] {
        let tower = sail(TOWER, seed, &route);
        assert_eq!(tower.current().outcome, Rescued);
        assert!(tower.journey.unwrap().onward.is_empty());
    }
    let long = sail(SURFACE, 0, &[North, North, North, East, East, East]);
    assert_eq!(long.current().outcome, Rescued);
    assert_eq!(long.limit, 6);
    assert_eq!(long.journey.unwrap().surge, None);
}
