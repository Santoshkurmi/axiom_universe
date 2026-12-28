//! Edition one offline practice. Enumerate reachable pairs and require a pier stop
//! on every shortest solution. This is one tactic family, not competitive content.
use super::{DIRECTIONS, Positions};
use std::collections::VecDeque;

#[derive(Debug, PartialEq, Eq)]
pub(super) struct Puzzle {
    pub start: Positions,
    pub end: Positions,
    pub wall: u8,
    pub turns: u8,
}

impl Positions {
    fn index(self) -> usize {
        usize::from(self.skiff) * 25 + usize::from(self.sentinel)
    }
}

// Fixed integer operations and enumeration order are part of the edition.
// Changing them requires preserving this implementation for old saves.
struct Stream(u32);
impl Stream {
    fn next(&mut self) -> u32 {
        self.0 = self.0.wrapping_mul(1664525).wrapping_add(1013904223);
        self.0
    }
    fn cell(&mut self) -> u8 {
        ((self.next() >> 8) % 25) as u8
    }
}

fn distances(start: Positions, wall: u8, allow_pier_stop: bool) -> [u8; 625] {
    let mut distance = [u8::MAX; 625];
    distance[start.index()] = 0;
    let mut queue = VecDeque::from([start]);
    while let Some(before) = queue.pop_front() {
        let depth = distance[before.index()];
        if depth == 6 {
            continue;
        }
        for order in DIRECTIONS {
            let response = order.rotate(true);
            if !allow_pier_stop && response.step(before.sentinel, None) == Some(wall) {
                continue;
            }
            let Some(after) = before.step(order, Some(response), Some(wall)) else {
                continue;
            };
            if before.collided(after) || distance[after.index()] != u8::MAX {
                continue;
            }
            distance[after.index()] = depth + 1;
            queue.push_back(after);
        }
    }
    distance
}

pub(super) fn generate(seed: u32) -> Puzzle {
    let mut stream = Stream(seed);
    for _ in 0..12 {
        let start = Positions {
            skiff: stream.cell(),
            sentinel: stream.cell(),
        };
        let wall = stream.cell();
        if start.skiff == start.sentinel || [start.skiff, start.sentinel].contains(&wall) {
            continue;
        }
        let all = distances(start, wall, true);
        let avoiding = distances(start, wall, false);
        let offset = stream.next() as usize % 625;
        for n in 0..625 {
            let i = (offset + n) % 625;
            let turns = all[i];
            if !(4..=6).contains(&turns) || avoiding[i] <= turns {
                continue;
            }
            let end = Positions {
                skiff: (i / 25) as u8,
                sentinel: (i % 25) as u8,
            };
            if [end.skiff, end.sentinel]
                .iter()
                .any(|p| [start.skiff, start.sentinel].contains(p))
            {
                continue;
            }
            return Puzzle {
                start,
                end,
                wall,
                turns,
            };
        }
    }
    // Known five-turn wall route from The second passenger. No unbounded reroll.
    Puzzle {
        start: Positions {
            skiff: 20,
            sentinel: 11,
        },
        end: Positions {
            skiff: 7,
            sentinel: 23,
        },
        wall: 13,
        turns: 5,
    }
}

#[cfg(test)]
mod tests {
    use crate::{Outcome, PRACTICE, Record, View};

    // Independent traversal through the public play rules, including terminal checks.
    fn search(board: &View, used_pier: bool, wins: &mut usize) {
        let frame = board.current();
        if frame.outcome == Outcome::Rescued {
            assert!(used_pier);
            assert_eq!(board.frames.len() - 1, usize::from(board.limit));
            *wins += 1;
        }
        for &direction in &board.legal {
            let mut branch = board.clone();
            let response = direction.rotate(true);
            let touches = response.step(frame.sentinel, None) == board.wall;
            branch.advance(direction, Some(response)).unwrap();
            search(&branch, used_pier || touches, wins);
        }
    }

    #[test]
    fn bounded_solvable_and_uses_the_pier() {
        let mut distinct = std::collections::HashSet::new();
        for seed in (0..32).chain([u32::MAX, 0x80000000]) {
            let record = Record::new(PRACTICE, seed).unwrap();
            let view = record.view().unwrap();
            assert_eq!(view, record.view().unwrap());
            let mut wins = 0;
            search(&view, false, &mut wins);
            assert!(wins > 0, "seed {seed}");
            distinct.insert((
                view.current().skiff,
                view.current().sentinel,
                view.berth,
                view.pad,
                view.wall,
            ));
        }
        assert!(distinct.len() >= 8);
    }
}
