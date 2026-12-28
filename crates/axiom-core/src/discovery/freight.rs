//! The Empty Platform. One track, integer time and inclusive delivery deadlines.
use super::{Error, Stream};
use serde::Serialize;

#[derive(Clone, Copy, Debug, PartialEq, Eq, Serialize)]
pub struct Train {
    pub ready: usize,
    pub duration: usize,
    pub due: usize,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq, Serialize)]
pub struct Slot {
    pub train: usize,
    pub start: usize,
    pub end: usize,
}

#[derive(Clone, Debug, PartialEq, Eq, Serialize)]
pub struct Freight {
    pub trains: Vec<Train>,
    pub closure: Option<usize>,
    pub slots: Vec<Slot>,
}

impl Freight {
    fn intro(express_first: bool) -> Self {
        Self {
            trains: vec![
                Train {
                    ready: 0,
                    duration: 3,
                    due: if express_first { 5 } else { 3 },
                },
                Train {
                    ready: 1,
                    duration: 1,
                    due: if express_first { 2 } else { 4 },
                },
            ],
            closure: None,
            slots: vec![],
        }
    }

    pub(super) fn puzzle(stage: u32, mut stream: Stream) -> Self {
        if stage <= 2 {
            return Self::intro(stage == 1);
        }
        let count = if stage < 5 { 3 } else { 4 };
        for _ in 0..16 {
            let mut order: Vec<_> = (0..count).collect();
            for i in 1..count {
                order.swap(i, stream.below(i + 1));
            }
            let trains = (0..count)
                .map(|_| Train {
                    ready: stream.below(4),
                    duration: 1 + stream.below(3),
                    due: 0,
                })
                .collect();
            let mut puzzle = Self {
                trains,
                slots: vec![],
                closure: stage.is_multiple_of(2).then(|| 1 + stream.below(6)),
            };
            // Set deadlines from a witness order. Drop the witness after generation.
            let schedule = puzzle.schedule(&order).expect("permutation");
            if let Some(closed) = puzzle.closure.take() {
                // A closure must actually delay the witness. A painted stripe with
                // no effect on the proposed timetable teaches nothing.
                let unrestricted = puzzle.schedule(&order).expect("permutation");
                if unrestricted == schedule {
                    continue;
                }
                puzzle.closure = Some(closed);
            }
            for s in schedule {
                puzzle.trains[s.train].due = s.end + stream.below(2);
            }
            let wins = puzzle.winners();
            if !wins.is_empty() && wins.len() <= if count == 3 { 3 } else { 8 } {
                return puzzle;
            }
        }
        let hold = usize::from(stage.is_multiple_of(2));
        let mut trains = vec![
            Train {
                ready: 0,
                duration: 3,
                due: 6 + hold,
            },
            Train {
                ready: 1,
                duration: 1,
                due: 2,
            },
            Train {
                ready: 2,
                duration: 1,
                due: 3 + hold,
            },
        ];
        if count == 4 {
            trains.push(Train {
                ready: 0,
                duration: 1,
                due: 7 + hold,
            });
        }
        Self {
            trains,
            closure: (hold == 1).then_some(2),
            slots: vec![],
        }
    }

    fn schedule(&self, order: &[usize]) -> Result<Vec<Slot>, Error> {
        let mut slots = Vec::new();
        let mut end = 0;
        if order.len() > self.trains.len() {
            return Err(Error::Illegal);
        }
        for (i, &id) in order.iter().enumerate() {
            if order[..i].contains(&id) {
                return Err(Error::Illegal);
            }
            let train = self.trains.get(id).ok_or(Error::Illegal)?;
            let mut start = end.max(train.ready);
            // Occupancy is [start, end), so touching endpoints are allowed.
            if let Some(t) = self.closure
                && start <= t
                && t < start + train.duration
            {
                start = t + 1;
            }
            end = start + train.duration;
            slots.push(Slot {
                train: id,
                start,
                end,
            });
        }
        Ok(slots)
    }

    pub(super) fn resolve(&mut self, order: &[usize]) -> Result<Option<bool>, Error> {
        self.slots = self.schedule(order)?;
        Ok((order.len() == self.trains.len()).then(|| self.on_time(&self.slots)))
    }

    fn on_time(&self, slots: &[Slot]) -> bool {
        slots.iter().all(|s| s.end <= self.trains[s.train].due)
    }

    // Four trains at most, hence no more than 24 leaves.
    fn winners(&self) -> Vec<Vec<usize>> {
        fn visit(game: &Freight, i: usize, order: &mut Vec<usize>, wins: &mut Vec<Vec<usize>>) {
            if i == order.len() {
                let schedule = game.schedule(order).expect("permutation");
                if game.on_time(&schedule) {
                    wins.push(order.clone());
                }
                return;
            }
            for j in i..order.len() {
                order.swap(i, j);
                visit(game, i + 1, order, wins);
                order.swap(i, j);
            }
        }
        let mut wins = vec![];
        visit(self, 0, &mut (0..self.trains.len()).collect(), &mut wins);
        wins
    }

    pub(super) fn solution(&self) -> Vec<usize> {
        self.winners()
            .into_iter()
            .next()
            .expect("validated freight schedule")
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn holding_a_train_can_save_both() {
        let mut job = Freight::intro(true);
        assert_eq!(job.resolve(&[0, 1]), Ok(Some(false)));
        assert_eq!(job.slots[1].end, 4);
        assert_eq!(job.resolve(&[1, 0]), Ok(Some(true)));
        assert_eq!(
            job.slots[0],
            Slot {
                train: 1,
                start: 1,
                end: 2
            }
        );
        assert_eq!(
            job.slots[1],
            Slot {
                train: 0,
                start: 2,
                end: 5
            }
        );
        assert_eq!(Freight::intro(false).winners(), vec![vec![0, 1]]);
        assert_eq!(job.resolve(&[0]), Ok(None));
        for invalid in [vec![1, 1], vec![0, 1, 0], vec![9]] {
            assert_eq!(job.resolve(&invalid), Err(Error::Illegal));
        }
    }
    #[test]
    fn all_schedules_respect_closed_intervals_and_exclusive_use() {
        for n in 1..=1000 {
            let mut board = Freight::puzzle(n, Stream(n));
            let order = board.solution();
            assert_eq!(board.resolve(&order), Ok(Some(true)));
            let mut end = 0;
            for s in &board.slots {
                let train = board.trains[s.train];
                assert!(s.start >= train.ready && s.start >= end);
                assert!(s.end <= train.due);
                assert_eq!(s.end - s.start, train.duration);
                assert!(!board.closure.is_some_and(|t| (s.start..s.end).contains(&t)));
                end = s.end;
            }
        }
    }
}
