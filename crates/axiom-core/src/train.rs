//! Personal Last Train expedition. Only a rescue opens the next passage.
use crate::Outcome;
use serde::Serialize;

pub const SIGNAL: u8 = 15;
pub const TICKET: u8 = 16;
pub const UNDERPASS: u8 = 17;
pub const TOWER: u8 = 18;
pub const SURFACE: u8 = 19;

#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub struct Journey {
    /// The surveyor reveals the exact tide. The fitted brace absorbs it on the other route.
    pub surge: Option<u8>,
    pub onward: Vec<u8>,
}

pub(super) fn surge(seed: u32) -> u8 {
    2 + (seed & 1) as u8
}

impl Journey {
    pub(super) fn start(level: u8, seed: u32) -> Option<Self> {
        (SIGNAL..=SURFACE).contains(&level).then_some(Self {
            surge: matches!(level, UNDERPASS | TOWER).then_some(surge(seed)),
            onward: vec![],
        })
    }

    pub(super) fn resolve(&mut self, level: u8, outcome: Outcome, passenger: bool) {
        if outcome != Outcome::Rescued {
            return;
        }
        self.onward = match level {
            SIGNAL => vec![TICKET],
            TICKET if passenger => vec![TOWER, SURFACE],
            TICKET => vec![UNDERPASS, SURFACE],
            _ => vec![],
        };
    }
}
