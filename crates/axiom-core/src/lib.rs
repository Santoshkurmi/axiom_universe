//! Deterministic Wake rules. Cell zero is A1, increasing east then south.
use Direction::*;
use Outcome::*;
use serde::{Deserialize, Serialize};

pub const EDITION: u16 = 1;
/// Public catalog available to the guest service.
pub const RESCUES: [u8; 12] = [1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14];
/// Separate device-only practice catalog. Never count it as a seventh station.
pub const PRACTICE: u8 = 7;
pub const STUDIO: u8 = 8;
const TUG: [Direction; 6] = [East, East, North, East, South, East];
pub mod atlas;
pub mod discovery;
pub mod mirror;
mod practice;
pub mod relay;
pub mod train;
pub const DIRECTIONS: [Direction; 4] = [North, East, South, West];

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum Direction {
    North,
    East,
    South,
    West,
}

impl Direction {
    fn rotate(self, clockwise: bool) -> Self {
        DIRECTIONS[(self as usize + if clockwise { 1 } else { 3 }) % 4]
    }
    fn step(self, from: u8, wall: Option<u8>) -> Option<u8> {
        let to = match self {
            North if from >= 5 => from - 5,
            East if from % 5 < 4 => from + 1,
            South if from < 20 => from + 5,
            West if !from.is_multiple_of(5) => from - 1,
            _ => return None,
        };
        (wall != Some(to)).then_some(to)
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum Outcome {
    Active,
    Rescued,
    Collision,
    Exhausted,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize)]
#[serde(rename_all = "snake_case")]
pub enum Invalid {
    Edition,
    Level,
    Blocked,
    Finished,
    TooLong,
    Pontoon,
    TurnOrder,
    NoHandoff,
}

/// Local save or server-private history. Never accept this type as a network command.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(deny_unknown_fields)]
pub struct Record {
    pub edition: u16,
    pub level: u8,
    pub seed: u32,
    pub moves: Vec<Direction>,
    #[serde(default, skip_serializing_if = "Option::is_none")]
    pub pontoon: Option<u8>,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub struct Frame {
    pub skiff: u8,
    pub sentinel: u8,
    pub picked_up: bool,
    pub outcome: Outcome,
    pub direction: Option<Direction>,
    pub response: Option<Direction>,
    pub blocked: bool,
    /// A separate projected track. It never blocks the skiff or holds the pad.
    #[serde(skip_serializing_if = "Option::is_none")]
    pub projection: Option<u8>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub queued: Option<Direction>,
}

/// Everything a player may observe. No private law or seed.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub struct View {
    pub edition: u16,
    pub level: u8,
    pub name: &'static str,
    pub limit: u8,
    pub berth: u8,
    pub pad: u8,
    pub wall: Option<u8>,
    pub passenger: Option<u8>,
    pub frames: Vec<Frame>,
    pub legal: Vec<Direction>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub recording: Option<Vec<Direction>>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub journey: Option<train::Journey>,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
struct Positions {
    skiff: u8,
    sentinel: u8,
}

impl Positions {
    fn step(self, order: Direction, response: Option<Direction>, wall: Option<u8>) -> Option<Self> {
        Some(Self {
            skiff: order.step(self.skiff, wall)?,
            sentinel: response
                .and_then(|d| d.step(self.sentinel, wall))
                .unwrap_or(self.sentinel),
        })
    }

    fn collided(self, next: Self) -> bool {
        next.skiff == next.sentinel || (next.skiff == self.sentinel && next.sentinel == self.skiff)
    }
}

impl View {
    pub fn current(&self) -> &Frame {
        self.frames
            .last()
            .expect("a board always has its initial frame")
    }
    fn update_legal(&mut self) {
        let pos = self.current().skiff;
        self.legal.clear();
        if self.current().outcome == Active {
            self.legal.extend(
                DIRECTIONS
                    .into_iter()
                    .filter(|d| d.step(pos, self.wall).is_some()),
            );
        }
    }
    fn advance(&mut self, order: Direction, response: Option<Direction>) -> Result<(), Invalid> {
        let prev = self.current();
        if prev.outcome != Active {
            return Err(Invalid::Finished);
        }
        let before = Positions {
            skiff: prev.skiff,
            sentinel: prev.sentinel,
        };
        let after = before
            .step(order, response, self.wall)
            .ok_or(Invalid::Blocked)?;
        let Positions { skiff, sentinel } = after;
        let outcome = if before.collided(after) {
            Collision
        } else if skiff == self.berth
            && sentinel == self.pad
            && (self.recording.is_none() || self.frames.len() == usize::from(self.limit))
        {
            Rescued
        } else if self.frames.len() >= usize::from(self.limit) {
            Exhausted
        } else {
            Active
        };
        let picked_up = prev.picked_up || (outcome != Collision && self.passenger == Some(skiff));
        // At the maintenance bay the observer sees a stop, but cannot see an
        // attempted direction when both the left and right exits are closed.
        let blocked = response.is_some() && before.sentinel == sentinel;
        let ambiguous = self.level == 9
            && blocked
            && [order.rotate(true), order.rotate(false)]
                .into_iter()
                .all(|d| d.step(before.sentinel, self.wall).is_none());
        self.frames.push(Frame {
            skiff,
            sentinel,
            picked_up,
            outcome,
            direction: Some(order),
            response: if ambiguous { None } else { response },
            blocked,
            projection: prev
                .projection
                .map(|pos| order.rotate(false).step(pos, self.wall).unwrap_or(pos)),
            queued: (self.level == 12).then_some(order),
        });
        if let Some(journey) = &mut self.journey {
            journey.resolve(self.level, outcome, picked_up);
        }
        self.update_legal();
        Ok(())
    }
}

impl Record {
    pub fn new(level: u8, seed: u32) -> Result<Self, Invalid> {
        let game = Self {
            edition: EDITION,
            level,
            seed,
            moves: vec![],
            pontoon: None,
        };
        game.view()?;
        Ok(game)
    }

    fn response(&self, turn: usize, order: Direction) -> Result<Option<Direction>, Invalid> {
        match self.level {
            STUDIO => TUG.get(turn).copied().map(Some).ok_or(Invalid::Finished),
            5 | 9 => Ok(Some(order.rotate(self.seed & 1 == 0))),
            12 => Ok(turn.checked_sub(1).map(|i| self.moves[i].rotate(true))),
            14 => Ok(Some(order.rotate(turn < 2))),
            train::TOWER if turn + 1 == usize::from(train::surge(self.seed)) => Ok(Some(East)),
            _ => Ok(Some(order.rotate(true))),
        }
    }

    pub fn view(&self) -> Result<View, Invalid> {
        if self.edition != EDITION {
            return Err(Invalid::Edition);
        }
        // skiff, sentinel, berth, pad and wall use row-major cell indices.
        let (name, limit, skiff, sentinel, berth, pad, wall, passenger) = match self.level {
            1 => ("Two lights", 6, 16, 0, 8, 12, Some(5), None),
            2 => ("The other berth", 6, 16, 0, 8, 7, Some(5), None),
            3 => ("The meeting", 4, 15, 11, 7, 23, None, None),
            4 => ("Breakwater", 4, 22, 6, 24, 17, Some(16), None),
            5 => ("The silent crossing", 4, 22, 2, 22, 7, None, None),
            6 => ("The second passenger", 7, 20, 11, 7, 23, Some(13), Some(16)),
            PRACTICE => {
                let board = practice::generate(self.seed);
                (
                    "Drift practice",
                    board.turns,
                    board.start.skiff,
                    board.start.sentinel,
                    board.end.skiff,
                    board.end.sentinel,
                    Some(board.wall),
                    None,
                )
            }
            STUDIO => ("The echo tug", 6, 20, 10, 24, 19, self.pontoon, Some(16)),
            9 => ("Maintenance bay", 4, 17, 0, 17, 5, Some(1), None),
            10 => ("The courteous ferry", 4, 15, 16, 7, 23, None, None),
            11 => ("The wrong witness", 4, 24, 16, 12, 8, None, None),
            12 => ("Two clocks", 4, 20, 2, 12, 13, None, None),
            13 => ("Pass through", 4, 24, 5, 14, 12, Some(2), None),
            14 => ("The return fare", 4, 22, 11, 14, 11, None, None),
            train::SIGNAL => ("Signal house", 5, 22, 5, 14, 17, Some(10), None),
            train::TICKET => ("Ticket hall", 7, 20, 11, 7, 23, Some(13), Some(16)),
            train::UNDERPASS | train::TOWER => ("Pump room", 4, 21, 0, 13, 12, Some(5), None),
            train::SURFACE => ("Surface railway", 6, 21, 0, 9, 18, Some(5), None),
            _ => return Err(Invalid::Level),
        };
        if let Some(cell) = self.pontoon
            && (self.level != STUDIO
                || cell >= 25
                || [skiff, sentinel, berth, pad].contains(&cell)
                || passenger == Some(cell))
        {
            return Err(Invalid::Pontoon);
        }
        if self.moves.len() > usize::from(limit) {
            return Err(Invalid::TooLong);
        }
        let initial = Frame {
            skiff,
            sentinel,
            picked_up: false,
            outcome: Active,
            direction: None,
            response: None,
            blocked: false,
            projection: (self.level == 11).then_some(8),
            queued: None,
        };
        let mut view = View {
            edition: EDITION,
            level: self.level,
            name,
            limit,
            berth,
            pad,
            wall,
            passenger,
            frames: vec![initial],
            legal: vec![],
            recording: (self.level == STUDIO).then(|| TUG.to_vec()),
            journey: train::Journey::start(self.level, self.seed),
        };
        view.update_legal();
        for (turn, &order) in self.moves.iter().enumerate() {
            view.advance(order, self.response(turn, order)?)?;
        }
        Ok(view)
    }

    /// Mutate only after validation, even when replaying a damaged save.
    pub fn play(&mut self, order: Direction) -> Result<View, Invalid> {
        let mut view = self.view()?;
        view.advance(order, self.response(self.moves.len(), order)?)?;
        self.moves.push(order);
        Ok(view)
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn swap_fails_and_vacated_cell_is_safe() {
        let mut board = Record::new(1, 0).unwrap().view().unwrap();
        board.frames[0].sentinel = 17;
        let mut other = board.clone();
        board.advance(East, Some(West)).unwrap();
        assert_eq!(board.current().outcome, Collision);
        other.advance(East, Some(South)).unwrap();
        assert_eq!(other.current().outcome, Active);
    }

    #[test]
    fn edges_and_walls_never_wrap() {
        for cell in 0..25 {
            for d in DIRECTIONS {
                if let Some(next) = d.step(cell, None) {
                    assert!(next < 25);
                    assert_eq!(d.rotate(true).rotate(true).step(next, None), Some(cell));
                    assert_eq!(d.step(cell, Some(next)), None);
                }
            }
        }
        for (d, c) in [(North, 4), (South, 20), (East, 9), (West, 10)] {
            assert_eq!(d.step(c, None), None);
        }
    }
}
