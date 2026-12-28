//! Catch the Dawn. Port occupancy is discrete and independent of frame timing.
use super::{Error, Stream};
use serde::Serialize;

#[derive(Clone, Debug, PartialEq, Eq, Serialize)]
pub struct Rail {
    pub port: usize,
    pub travel: usize,
}

#[derive(Clone, Debug, PartialEq, Eq, Serialize)]
pub struct Orbit {
    pub ports: usize,
    /// Position at beat zero and every later selectable arrival.
    pub path: Vec<usize>,
    pub rails: Vec<Rail>,
    pub max_wait: usize,
    pub reverse_after: Option<usize>,
    pub boost_at: Option<usize>,
    pub arrival: Option<usize>,
}

impl Orbit {
    fn chart(
        ports: usize,
        start: usize,
        clockwise: bool,
        reverse_after: Option<usize>,
        boost_at: Option<usize>,
        max_wait: usize,
    ) -> Self {
        let mut path = vec![start];
        let mut port = start;
        let mut step = if clockwise { 1 } else { ports - 1 };
        for t in 1..=max_wait + 4 {
            if reverse_after == Some(t - 1) {
                step = ports - step;
            }
            let distance = if boost_at == Some(t) { 2 } else { 1 };
            port = (port + step * distance) % ports;
            path.push(port);
        }
        Self {
            ports,
            path,
            rails: vec![],
            max_wait,
            reverse_after,
            boost_at,
            arrival: None,
        }
    }

    fn intro(clockwise: bool) -> Self {
        let mut board = Self::chart(8, 1, clockwise, None, None, 2);
        board.rails = vec![Rail { port: 4, travel: 2 }, Rail { port: 7, travel: 2 }];
        board
    }

    pub(super) fn puzzle(stage: u32, mut stream: Stream) -> Self {
        if stage <= 2 {
            return Self::intro(stage == 1);
        }
        // Choose one reachable port at the required time. Distractors must never
        // intersect the capsule at any legal arrival for their own travel time.
        for _ in 0..20 {
            let ports = if stage < 6 {
                8
            } else {
                8 + 2 * stream.below(3)
            };
            let max_wait = if stage < 4 {
                2
            } else if stage < 8 {
                3
            } else {
                4
            };
            let start = stream.below(ports);
            // Reverse the opening direction on each new puzzle, including fallback layouts.
            let clockwise = !stage.is_multiple_of(2);
            let reverse =
                (stage >= 5 && !stage.is_multiple_of(3)).then(|| 1 + stream.below(max_wait));
            let boost = (stage >= 6 && stage % 3 != 2).then(|| 2 + stream.below(max_wait));
            let mut board = Self::chart(ports, start, clockwise, reverse, boost, max_wait);
            let total = if stage < 4 { 2 } else { 3 };
            let winner = stream.below(total);
            for i in 0..total {
                let travel = if stage < 4 { 2 } else { 1 + stream.below(4) };
                let visits = &board.path[travel..=travel + max_wait];
                let candidates: Vec<_> = (0..ports)
                    .filter(|&p| {
                        let times = visits.iter().filter(|&&slot| slot == p).count();
                        p != start
                            && board.rails.iter().all(|r| r.port != p)
                            && times == usize::from(i == winner)
                    })
                    .collect();
                if candidates.is_empty() {
                    break;
                }
                board.rails.push(Rail {
                    port: candidates[stream.below(candidates.len())],
                    travel,
                });
            }
            if board.rails.len() == total {
                return board;
            }
        }
        Self::intro(!stage.is_multiple_of(2))
    }

    pub(super) fn resolve(
        &mut self,
        rail: Option<usize>,
        wait: usize,
    ) -> Result<Option<bool>, Error> {
        if wait > self.max_wait {
            return Err(Error::Illegal);
        }
        let Some(index) = rail else {
            self.arrival = None;
            return Ok(None);
        };
        let rail = self.rails.get(index).ok_or(Error::Illegal)?;
        self.arrival = Some(wait + rail.travel);
        Ok(Some(self.path[wait + rail.travel] == rail.port))
    }

    pub(super) fn solution(&self) -> (usize, usize) {
        self.rails
            .iter()
            .enumerate()
            .find_map(|(index, r)| {
                (0..=self.max_wait)
                    .find(|&t| self.path[t + r.travel] == r.port)
                    .map(|t| (index, t))
            })
            .expect("constructive orbital solution")
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn reciprocal_lessons_change_both_choices() {
        let mut normal = Orbit::intro(true);
        assert_eq!(normal.resolve(Some(0), 0), Ok(Some(false)));
        assert_eq!(normal.arrival, Some(2));
        assert_eq!(normal.path[2], 3);
        assert_eq!(normal.resolve(Some(0), 1), Ok(Some(true)));
        let mut reverse = Orbit::intro(false);
        assert_eq!(reverse.resolve(Some(0), 1), Ok(Some(false)));
        assert_eq!(reverse.path[3], 6);
        assert_eq!(reverse.resolve(Some(1), 0), Ok(Some(true)));
        assert_eq!(reverse.resolve(None, 2), Ok(None));
        assert_eq!(reverse.resolve(Some(2), 0), Err(Error::Illegal));
        assert_eq!(reverse.resolve(Some(0), usize::MAX), Err(Error::Illegal));
    }

    #[test]
    fn all_launch_pairs_have_one_unambiguous_success() {
        for n in 0..1000 {
            let mut o = Orbit::puzzle(n + 1, Stream(n));
            let mut solutions = vec![];
            for i in 0..o.rails.len() {
                for t in 0..=o.max_wait {
                    if o.resolve(Some(i), t) == Ok(Some(true)) {
                        solutions.push((i, t));
                    }
                }
            }
            assert_eq!(solutions, vec![o.solution()]);
            assert!(o.path.iter().all(|&p| p < o.ports));
        }
    }
}
