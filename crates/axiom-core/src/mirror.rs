//! Friendly, same-device play. Public teaching boards only, no official results.
use crate::{Direction, EDITION, Invalid, Outcome, Record, View};
use serde::{Deserialize, Serialize};

const BOARDS: usize = 3;
const SEATS: usize = 2;

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
#[serde(deny_unknown_fields)]
pub struct Series {
    edition: u16,
    seed: u32,
    orders: [Vec<Direction>; BOARDS * SEATS],
}

#[derive(Debug, Serialize, PartialEq, Eq)]
pub struct Current {
    pub player: usize,
    pub round: usize,
    pub board: View,
}

#[derive(Debug, Serialize, PartialEq, Eq)]
pub struct Comparison {
    pub first: View,
    pub second: View,
    /// One board is worth two half-points. The second seat receives the remainder.
    pub first_halves: u8,
    /// Frame index of the first different order. No assertion that it caused a win.
    pub divergence: Option<usize>,
}

#[derive(Debug, Serialize, PartialEq, Eq)]
pub struct Sheet {
    pub current: Option<Current>,
    pub results: Vec<Comparison>,
}

impl Series {
    pub fn new(seed: u32) -> Self {
        Self {
            edition: EDITION,
            seed,
            orders: Default::default(),
        }
    }

    fn board(&self, index: usize) -> Result<View, Invalid> {
        // Each seat sees the same edition, starting cells, hidden law and budget.
        let level = match index % BOARDS {
            0 => [1, 2, 4, 10][(self.seed & 3) as usize],
            1 => [5, 9, 12][((self.seed >> 2) % 3) as usize],
            _ => [6, 13, 14, 11][((self.seed >> 8) & 3) as usize],
        };
        let mut record = Record::new(level, self.seed >> 10)?;
        record.moves.clone_from(&self.orders[index]);
        record.view()
    }

    pub fn sheet(&self) -> Result<Sheet, Invalid> {
        if self.edition != EDITION {
            return Err(Invalid::Edition);
        }
        let mut finished = Vec::with_capacity(BOARDS * SEATS);
        for i in 0..self.orders.len() {
            let board = self.board(i)?;
            if board.current().outcome == Outcome::Active {
                if self.orders[i + 1..].iter().any(|later| !later.is_empty()) {
                    return Err(Invalid::TurnOrder);
                }
                return Ok(Sheet {
                    current: Some(Current {
                        player: i / BOARDS + 1,
                        round: i % BOARDS + 1,
                        board,
                    }),
                    results: Vec::new(),
                });
            }
            finished.push(board);
        }
        let second = finished.split_off(BOARDS);
        let results = finished
            .into_iter()
            .zip(second)
            .map(|(first, second)| {
                let first_halves = score(&first, &second);
                let divergence = first
                    .frames
                    .iter()
                    .zip(&second.frames)
                    .position(|(a, b)| a.direction != b.direction);
                Comparison {
                    first,
                    second,
                    first_halves,
                    divergence,
                }
            })
            .collect();
        Ok(Sheet {
            current: None,
            results,
        })
    }

    pub fn play(&mut self, order: Direction) -> Result<Sheet, Invalid> {
        let current = self.sheet()?.current.ok_or(Invalid::Finished)?;
        if !current.board.legal.contains(&order) {
            return Err(Invalid::Blocked);
        }
        let i = (current.player - 1) * BOARDS + current.round - 1;
        let mut next = self.clone();
        next.orders[i].push(order);
        let view = next.sheet()?;
        *self = next;
        Ok(view)
    }
}

fn score(first: &View, second: &View) -> u8 {
    use std::cmp::Ordering;
    match (
        first.current().outcome == Outcome::Rescued,
        second.current().outcome == Outcome::Rescued,
    ) {
        (true, true) => match first.frames.len().cmp(&second.frames.len()) {
            Ordering::Less => 2,
            Ordering::Equal => 1,
            Ordering::Greater => 0,
        },
        (true, false) => 2,
        (false, true) => 0,
        (false, false) => 1,
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use Direction::*;
    #[test]
    fn player_change_hides_all_results_and_resumes_identically() {
        let mut series = Series::new(0);
        let board = series.sheet().unwrap().current.unwrap().board;
        for d in [
            North, East, East, North, North, West, East, South, North, North, East, North, East,
        ] {
            let view = series.play(d).unwrap();
            assert!(view.results.is_empty());
            let restored: Series =
                serde_json::from_slice(&serde_json::to_vec(&series).unwrap()).unwrap();
            assert_eq!(view, restored.sheet().unwrap());
        }
        let handoff = series.sheet().unwrap().current.unwrap();
        assert_eq!((handoff.player, handoff.round), (2, 1));
        assert_eq!(handoff.board, board);
        for d in [
            East, East, North, North, West, East, North, West, East, South, North, East, North,
            North, North, South,
        ] {
            assert!(series.play(d).unwrap().results.is_empty());
        }
        let end = series.play(East).unwrap();
        assert!(end.current.is_none());
        assert_eq!(
            end.results
                .iter()
                .map(|r| r.first_halves)
                .collect::<Vec<_>>(),
            [2, 1, 2]
        );
        assert_eq!(end.results[0].divergence, Some(1));
        assert_eq!(end.results[1].divergence, None);
        assert_eq!(end.results[2].divergence, Some(2));
        assert_eq!(series.play(North), Err(Invalid::Finished));
    }

    #[test]
    fn simultaneous_failure_draws_and_reverse_wins() {
        let mut r = Record::new(3, 0).unwrap();
        let failed = r.play(East).unwrap();
        assert_eq!(score(&failed, &failed), 1);
        let mut r = Record::new(3, 0).unwrap();
        r.moves = vec![North, North, East, East];
        assert_eq!(score(&failed, &r.view().unwrap()), 0);
    }

    #[test]
    fn no_future_inputs_or_skipped_seats() {
        let mut series = Series::new(0);
        let before = series.clone();
        series.orders[3].push(East);
        assert_eq!(series.sheet(), Err(Invalid::TurnOrder));
        let mut series = before.clone();
        series.edition = 0;
        assert_eq!(series.sheet(), Err(Invalid::Edition));
        let mut series = Series::new(0);
        series.play(South).unwrap();
        let before = series.clone();
        assert_eq!(series.play(South), Err(Invalid::Blocked));
        assert_eq!(series, before);
    }

    #[test]
    fn matching_boards_across_seeds() {
        for seed in [0, 1, 14, 256, 1024, u32::MAX] {
            let series = Series::new(seed);
            for i in 0..3 {
                assert_eq!(series.board(i), series.board(i + 3));
            }
        }
    }
}
