//! A guest's confirmed route becomes a tug in a different, unranked harbor.
//! Only the orders travel. The source board, seed and route to the new dock do not.
use crate::{DIRECTIONS, Direction, EDITION, Frame, Invalid, Outcome, RESCUES, Record, View};
use serde::{Deserialize, Serialize};

pub const HANDOFF: u8 = 20;

#[derive(Clone, Debug, PartialEq, Eq, Deserialize, Serialize)]
#[serde(deny_unknown_fields)]
pub struct Relay {
    edition: u16,
    recording: Vec<Direction>,
    skiff: u8,
    tug: u8,
    berth: u8,
    pad: u8,
    pontoon: Option<u8>,
    moves: Vec<Direction>,
}

impl Relay {
    pub fn offer(source: &Record) -> Result<Self, Invalid> {
        let view = source.view()?;
        if !RESCUES.contains(&source.level)
            || view.current().outcome != Outcome::Rescued
            || !(4..=7).contains(&source.moves.len())
        {
            return Err(Invalid::NoHandoff);
        }
        construct(&source.moves)
            .map(|(relay, _, _)| relay)
            .ok_or(Invalid::NoHandoff)
    }

    pub fn revision(&self) -> usize {
        self.moves.len()
    }

    pub fn view(&self) -> Result<View, Invalid> {
        if self.edition != EDITION {
            return Err(Invalid::Edition);
        }
        let landmarks = [self.skiff, self.tug, self.berth, self.pad];
        if !(4..=7).contains(&self.recording.len())
            || self.moves.len() > self.recording.len()
            || landmarks
                .iter()
                .enumerate()
                .any(|(i, c)| *c >= 25 || landmarks[..i].contains(c))
        {
            return Err(Invalid::NoHandoff);
        }
        if self
            .pontoon
            .is_some_and(|p| p >= 25 || landmarks.contains(&p))
            || (self.pontoon.is_none() && !self.moves.is_empty())
        {
            return Err(Invalid::Pontoon);
        }
        let start = Frame {
            skiff: self.skiff,
            sentinel: self.tug,
            picked_up: false,
            outcome: Outcome::Active,
            direction: None,
            response: None,
            blocked: false,
            projection: None,
            queued: None,
        };
        let mut board = View {
            edition: EDITION,
            level: HANDOFF,
            name: "A borrowed wake",
            limit: self.recording.len() as u8,
            berth: self.berth,
            pad: self.pad,
            wall: self.pontoon,
            passenger: None,
            frames: vec![start],
            legal: vec![],
            recording: Some(self.recording.clone()),
            journey: None,
        };
        board.update_legal();
        for (&order, &response) in self.moves.iter().zip(&self.recording) {
            board.advance(order, Some(response))?;
        }
        Ok(board)
    }

    /// Placement and the first accepted move are one atomic decision.
    pub fn play(&mut self, order: Direction, placement: Option<u8>) -> Result<View, Invalid> {
        if placement.is_some() != self.moves.is_empty() {
            return Err(Invalid::Pontoon);
        }
        let mut next = self.clone();
        if next.moves.is_empty() {
            next.pontoon = placement;
        }
        let mut board = next.view()?;
        let response = self
            .recording
            .get(self.moves.len())
            .ok_or(Invalid::Finished)?;
        board.advance(order, Some(*response))?;
        next.moves.push(order);
        *self = next;
        Ok(board)
    }
}

fn finish(line: &[Direction], mut tug: u8, wall: Option<u8>) -> u8 {
    for &order in line {
        tug = order.step(tug, wall).unwrap_or(tug);
    }
    tug
}

// At most 25 starts × 7 prospective stops × 25 launches × 8 orientations.
// A two-leg skiff course has no filler moves. The production save discards the witness.
fn construct(line: &[Direction]) -> Option<(Relay, u8, Vec<Direction>)> {
    let n = line.len();
    for tug in 0..25 {
        let ordinary = finish(line, tug, None);
        let mut pos = tug;
        for &order in line {
            let Some(wall) = order.step(pos, None) else {
                continue;
            };
            pos = wall;
            if wall == tug {
                continue;
            }
            let pad = finish(line, tug, Some(wall));
            if pad == ordinary || pad == tug {
                continue;
            }
            for skiff in (0..25).rev() {
                if [wall, pad, tug].contains(&skiff) {
                    continue;
                }
                for first in DIRECTIONS {
                    for clockwise in [true, false] {
                        let second = first.rotate(clockwise);
                        let route: Vec<_> = (0..n)
                            .map(|i| if i < n / 2 { first } else { second })
                            .collect();
                        if route == line {
                            continue;
                        }
                        let Some(berth) =
                            route.iter().try_fold(skiff, |c, d| d.step(c, Some(wall)))
                        else {
                            continue;
                        };
                        if [pad, tug].contains(&berth) {
                            continue;
                        }
                        let candidate = Relay {
                            edition: EDITION,
                            recording: line.to_vec(),
                            skiff,
                            tug,
                            berth,
                            pad,
                            pontoon: None,
                            moves: vec![],
                        };
                        let proof = Relay {
                            pontoon: Some(wall),
                            moves: route.clone(),
                            ..candidate.clone()
                        };
                        if proof
                            .view()
                            .is_ok_and(|v| v.current().outcome == Outcome::Rescued)
                        {
                            return Some((candidate, wall, route));
                        }
                    }
                }
            }
        }
    }
    None
}

#[cfg(test)]
mod tests {
    use super::*;
    use Direction::*;
    fn sample() -> Record {
        let mut source = Record::new(1, u32::MAX).unwrap();
        source.moves = vec![North, East, East, North];
        source
    }

    #[test]
    fn only_closed_successful_regular_routes_are_offered() {
        assert_eq!(
            Relay::offer(&Record::new(1, 0).unwrap()),
            Err(Invalid::NoHandoff)
        );
        let mut lost = Record::new(3, 0).unwrap();
        lost.play(East).unwrap();
        assert_eq!(Relay::offer(&lost), Err(Invalid::NoHandoff));
        let mut short = Record::new(9, 1).unwrap();
        short.moves = vec![East, West];
        assert_eq!(Relay::offer(&short), Err(Invalid::NoHandoff));
        let mut campaign = Record::new(crate::train::SIGNAL, 0).unwrap();
        campaign.moves = sample().moves;
        assert_eq!(Relay::offer(&campaign), Err(Invalid::NoHandoff));
    }

    #[test]
    fn handoff_replays_a_witness_and_requires_the_pontoon() {
        for line in [
            sample().moves,
            vec![North, North, East, North, East],
            vec![North, East, North, North, North, South, East],
            vec![North, West, East, South],
        ] {
            let (mut relay, wall, route) = construct(&line).unwrap();
            let original = relay.clone();
            assert_eq!(relay.view().unwrap().wall, None);
            assert_ne!(finish(&line, relay.tug, None), relay.pad);
            assert_ne!(route, line);
            for (i, order) in route.into_iter().enumerate() {
                let view = relay.play(order, (i == 0).then_some(wall)).unwrap();
                assert_eq!(view.current().response, Some(line[i]));
                assert_eq!(
                    view.current().outcome,
                    if i + 1 == line.len() {
                        Outcome::Rescued
                    } else {
                        Outcome::Active
                    }
                );
                let restored: Relay =
                    serde_json::from_value(serde_json::to_value(&relay).unwrap()).unwrap();
                assert_eq!(restored.view().unwrap(), view);
            }
            assert!(relay.view().unwrap().frames.iter().any(|f| f.blocked));
            assert_eq!(relay.play(East, None), Err(Invalid::Finished));
            assert_eq!(original.revision(), 0);
        }
    }

    #[test]
    fn no_hidden_source_data_or_reposition_after_launch() {
        let source = sample();
        let mut relay = Relay::offer(&source).unwrap();
        let (_, wall, route) = construct(&source.moves).unwrap();
        let public = serde_json::to_value(relay.view().unwrap()).unwrap();
        assert!(public.get("seed").is_none());
        assert_eq!(public["recording"], serde_json::json!(source.moves));
        let before = relay.clone();
        for bad in [
            None,
            Some(relay.berth),
            Some(relay.tug),
            Some(relay.pad),
            Some(relay.skiff),
            Some(25),
        ] {
            assert_eq!(relay.play(North, bad), Err(Invalid::Pontoon));
            assert_eq!(relay, before);
        }
        relay.play(route[0], Some(wall)).unwrap();
        assert_eq!(relay.play(route[1], Some(wall)), Err(Invalid::Pontoon));
        assert_eq!(relay.revision(), 1);
        assert_eq!(source, sample());
    }
}
