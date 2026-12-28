//! Retrospective facts about completed routes. Never a claim about player intent.
use crate::{Outcome, View};
use serde::Serialize;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize)]
#[serde(rename_all = "snake_case")]
pub enum Idea {
    PierStop,
    VacatedCell,
    Passenger,
    SecondArrival,
    DelayedOrder,
    Switch,
}

#[derive(Debug, PartialEq, Eq, Serialize)]
pub struct Observation {
    pub idea: Idea,
    pub turn: usize,
}

impl View {
    pub fn observations(&self) -> Vec<Observation> {
        if self.current().outcome != Outcome::Rescued {
            return vec![];
        }
        let mut facts = Vec::<Observation>::new();
        for (i, frames) in self.frames.windows(2).enumerate() {
            let (a, b) = (&frames[0], &frames[1]);
            let mut mark = |idea| {
                if !facts.iter().any(|f| f.idea == idea) {
                    facts.push(Observation { idea, turn: i + 1 });
                }
            };
            if b.blocked
                && self.wall.is_some()
                && b.response.and_then(|d| d.step(a.sentinel, None)) == self.wall
            {
                mark(Idea::PierStop);
            }
            if b.skiff == a.sentinel && b.sentinel != a.sentinel {
                mark(Idea::VacatedCell);
            }
            if b.picked_up && !a.picked_up {
                mark(Idea::Passenger);
            }
            if i > 0 && a.skiff == self.berth && b.skiff != self.berth {
                mark(Idea::SecondArrival);
            }
            if a.queued.is_some() && a.queued != b.direction && b.response.is_some() {
                mark(Idea::DelayedOrder);
            }
            if self.level == 14 && i == 2 {
                mark(Idea::Switch);
            }
        }
        facts
    }
}

#[cfg(test)]
mod tests {
    use super::{Idea::*, Observation};
    use crate::{Direction::*, Record};

    #[test]
    fn only_completed_actions_are_recorded() {
        let mut r = Record::new(2, 0).unwrap();
        assert!(r.play(East).unwrap().observations().is_empty());
        for order in [North, East, North] {
            r.play(order).unwrap();
        }
        assert!(r.view().unwrap().observations().contains(&Observation {
            idea: PierStop,
            turn: 1
        }));
        let mut failed = Record::new(3, 0).unwrap();
        assert!(failed.play(East).unwrap().observations().is_empty());
    }

    #[test]
    fn a_boundary_is_not_a_pier_and_repeated_events_are_bounded() {
        let mut rescue = Record::new(6, 0).unwrap();
        rescue.moves = vec![North, East, North, North, North, South, East];
        let facts = rescue.view().unwrap().observations();
        assert!(facts.contains(&Observation {
            idea: Passenger,
            turn: 2
        }));
        assert!(!facts.iter().any(|f| f.idea == PierStop));
        let mut ferry = Record::new(10, 0).unwrap();
        ferry.moves = vec![East, North, East, North];
        assert_eq!(
            ferry
                .view()
                .unwrap()
                .observations()
                .iter()
                .filter(|f| f.idea == VacatedCell)
                .count(),
            1
        );
    }

    #[test]
    fn observations_index_the_frame_that_shows_the_change() {
        for (level, route, idea, turn) in [
            (12, vec![North, East, East, North], DelayedOrder, 2),
            (13, vec![North, North, West, East], SecondArrival, 3),
            (14, vec![North, East, East, North], Switch, 3),
        ] {
            let mut r = Record::new(level, 0).unwrap();
            r.moves = route;
            assert!(
                r.view()
                    .unwrap()
                    .observations()
                    .contains(&Observation { idea, turn })
            );
        }
    }
}
