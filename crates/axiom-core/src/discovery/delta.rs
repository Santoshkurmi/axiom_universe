//! Living Bridge. Every shade source contributes once. Sheltered shells rise together.
use super::{Error, Stream};
use serde::Serialize;

#[derive(Clone, Debug, PartialEq, Eq, Serialize)]
pub struct Delta {
    pub trees: Vec<usize>,
    pub widths: Vec<usize>,
    pub need: Vec<u8>,
    pub shade: Vec<u8>,
    pub raised: Vec<bool>,
}

impl Delta {
    fn layout(trees: Vec<usize>, widths: Vec<usize>, need: Vec<u8>) -> Self {
        Self {
            trees,
            widths,
            need,
            shade: vec![],
            raised: vec![],
        }
    }

    pub(super) fn puzzle(stage: u32, mut stream: Stream) -> Self {
        if stage <= 2 {
            return Self::layout(vec![if stage == 1 { 2 } else { 0 }], vec![2], vec![1; 3]);
        }
        // Derive the habitat from a legal placement. No hidden tie breaker:
        // one shell rises for each gap with at least the marked shade depth.
        if stage == 3 {
            return Self::layout(vec![0, 3], vec![2], vec![1; 4]);
        }
        if stage == 4 {
            return Self::layout(vec![2], vec![2, 2], vec![1; 5]);
        }
        if stage == 5 {
            return Self::layout(vec![4 * stream.below(2)], vec![2, 2], vec![1; 5]);
        }
        // Alternate wider and narrower spans. Even if the stream repeats, the
        // previous bridge cannot appear again as the next puzzle.
        for _ in 0..24 {
            let widths = vec![2 + stream.below(2), 2 + stream.below(2)];
            let span = widths[0] + widths[1];
            let count = span + usize::from(span.is_multiple_of(2) != stage.is_multiple_of(2));
            let first = stream.below(count - widths[0] + 1);
            let second = stream.below(count - widths[1] + 1);
            if first == second {
                continue;
            }
            let mut trees = vec![];
            let mut need = vec![1; count];
            for (i, demand) in need.iter_mut().enumerate() {
                let cover = usize::from((first..first + widths[0]).contains(&i))
                    + usize::from((second..second + widths[1]).contains(&i));
                if cover == 0 {
                    trees.push(i);
                }
                if cover == 2 {
                    *demand = 2;
                }
            }
            if trees.len() > 2 {
                continue;
            }
            if !need.contains(&2) {
                let covered: Vec<_> = (0..count).filter(|k| !trees.contains(k)).collect();
                let extra = covered[stream.below(covered.len())];
                need[extra] = 2;
                trees.push(extra);
            }
            return Self::layout(trees, widths, need);
        }
        if stage.is_multiple_of(2) {
            Self::layout(vec![0], vec![2, 2], vec![2, 1, 1, 1])
        } else {
            Self::layout(vec![0, 2], vec![2, 2], vec![2, 1, 1, 1, 1])
        }
    }

    pub(super) fn resolve(&mut self, starts: &[Option<usize>]) -> Result<Option<bool>, Error> {
        if starts.len() != self.widths.len() {
            return Err(Error::Illegal);
        }
        let mut shade = vec![0; self.need.len()];
        for &i in &self.trees {
            shade[i] += 1;
        }
        for (&left, &width) in starts.iter().zip(&self.widths) {
            if let Some(start) = left {
                if start > shade.len() - width {
                    return Err(Error::Illegal);
                }
                for value in &mut shade[start..start + width] {
                    *value += 1;
                }
            }
        }
        self.raised = shade
            .iter()
            .zip(&self.need)
            .map(|(n, need)| n >= need)
            .collect();
        self.shade = shade;
        Ok(starts
            .iter()
            .all(Option::is_some)
            .then(|| self.raised.iter().all(|&v| v)))
    }

    pub(super) fn solution(&self) -> Vec<Option<usize>> {
        let mut copy = self.clone();
        let mut starts = vec![None; self.widths.len()];
        for a in 0..=self.need.len() - self.widths[0] {
            starts[0] = Some(a);
            for b in 0..=self.need.len() - *self.widths.last().unwrap() {
                if starts.len() == 2 {
                    starts[1] = Some(b);
                }
                if copy.resolve(&starts) == Ok(Some(true)) {
                    return starts;
                }
            }
        }
        unreachable!("layout built from a complete shade plan")
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn natural_shade_reverses_the_best_move() {
        for (stage, good) in [(1, 0), (2, 1)] {
            let mut d = Delta::puzzle(stage, Stream(0));
            assert_eq!(d.resolve(&[None]), Ok(None));
            assert_eq!(d.resolve(&[Some(1 - good)]), Ok(Some(false)));
            assert_eq!(d.resolve(&[Some(good)]), Ok(Some(true)));
            assert_eq!(d.resolve(&[Some(usize::MAX)]), Err(Error::Illegal));
            assert_eq!(d.resolve(&[]), Err(Error::Illegal));
        }
    }

    #[test]
    fn canopies_matter_even_with_overlapping_shade() {
        for i in 0..1000 {
            let mut d = Delta::puzzle(i + 1, Stream(i));
            let solution = d.solution();
            assert_eq!(d.resolve(&solution), Ok(Some(true)));
            for j in 0..solution.len() {
                let mut missing = solution.clone();
                missing[j] = None;
                assert_eq!(d.resolve(&missing), Ok(None));
                assert!(d.raised.contains(&false));
            }
        }
    }
}
