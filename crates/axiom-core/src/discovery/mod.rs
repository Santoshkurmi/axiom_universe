//! Versioned offline game slots. Wake's 5×5 record format and guest contract stay independent.
pub mod delta;
pub mod freight;
pub mod orbit;
use delta::Delta;
use freight::Freight;
use orbit::Orbit;
use serde::{Deserialize, Serialize};

const EDITION: u16 = 1;
const MAX_STAGE: u32 = 1_000_000_000;
const MEMORY: usize = 6;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
pub enum Game {
    #[serde(rename = "orbit.catch-dawn")]
    Orbit,
    #[serde(rename = "delta.living-bridge")]
    Delta,
    #[serde(rename = "freight.empty-platform")]
    Freight,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(tag = "kind", rename_all = "snake_case", deny_unknown_fields)]
pub enum Pick {
    Orbit { rail: Option<usize>, wait: usize },
    Delta { starts: Vec<Option<usize>> },
    Freight { order: Vec<usize> },
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(tag = "kind", rename_all = "snake_case")]
pub enum Scene {
    Orbit(Orbit),
    Delta(Delta),
    Freight(Freight),
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(tag = "kind", rename_all = "snake_case", deny_unknown_fields)]
pub enum Command {
    Open,
    Plan { pick: Pick },
    Clear,
    Submit,
    Retry,
    Next,
    Review { stage: u32 },
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize)]
#[serde(rename_all = "snake_case")]
pub enum Phase {
    Planning,
    Miss,
    Won,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize)]
#[serde(rename_all = "snake_case")]
pub enum Error {
    Edition,
    InvalidSave,
    WrongGame,
    Illegal,
    Incomplete,
    Locked,
    MissingReplay,
}

#[derive(Clone, Debug, PartialEq, Eq, Serialize, Deserialize)]
#[serde(deny_unknown_fields)]
struct Win {
    stage: u32,
    pick: Pick,
    misses: u32,
}

#[derive(Clone, Debug, PartialEq, Eq, Serialize, Deserialize)]
#[serde(deny_unknown_fields)]
pub struct Discovery {
    edition: u16,
    game: Game,
    seed: u32,
    stage: u32,
    pick: Pick,
    submitted: bool,
    misses: u32,
    wins: Vec<Win>,
}

#[derive(Debug, PartialEq, Eq, Serialize)]
pub struct View {
    pub edition: u16,
    pub game: Game,
    pub stage: u32,
    pub misses: u32,
    pub phase: Phase,
    pub ready: bool,
    pub pick: Pick,
    pub scene: Scene,
    pub hint: Pick,
    pub cleared: u32,
    pub archive: Vec<u32>,
    pub reviewing: bool,
}

// Deterministic puzzle stream only. Never use it for network tokens or identity.
struct Stream(u32);
impl Stream {
    fn below(&mut self, n: usize) -> usize {
        self.0 = self.0.wrapping_mul(1664525).wrapping_add(1013904223);
        (self.0 >> 8) as usize % n
    }
}

impl Game {
    fn generate(self, seed: u32, stage: u32) -> Scene {
        let stream = Stream(seed ^ stage.wrapping_mul(0x9e3779b9));
        match self {
            Game::Orbit => Scene::Orbit(Orbit::puzzle(stage, stream)),
            Game::Delta => Scene::Delta(Delta::puzzle(stage, stream)),
            Game::Freight => Scene::Freight(Freight::puzzle(stage, stream)),
        }
    }
}

impl Scene {
    fn empty(&self) -> Pick {
        match self {
            Scene::Orbit(_) => Pick::Orbit {
                rail: None,
                wait: 0,
            },
            Scene::Delta(d) => Pick::Delta {
                starts: vec![None; d.widths.len()],
            },
            Scene::Freight(_) => Pick::Freight { order: vec![] },
        }
    }

    fn hint(&self) -> Pick {
        match self {
            Scene::Orbit(o) => {
                let (r, wait) = o.solution();
                Pick::Orbit {
                    rail: Some(r),
                    wait,
                }
            }
            Scene::Delta(d) => Pick::Delta {
                starts: d.solution(),
            },
            Scene::Freight(f) => Pick::Freight {
                order: f.solution(),
            },
        }
    }

    fn resolve(&mut self, pick: &Pick) -> Result<Option<bool>, Error> {
        match (self, pick) {
            (Scene::Orbit(o), Pick::Orbit { rail, wait }) => o.resolve(*rail, *wait),
            (Scene::Delta(d), Pick::Delta { starts }) => d.resolve(starts),
            (Scene::Freight(f), Pick::Freight { order }) => f.resolve(order),
            _ => Err(Error::WrongGame),
        }
    }
}

impl Discovery {
    pub fn new(game: Game, seed: u32) -> Self {
        Self {
            edition: EDITION,
            game,
            seed,
            stage: 1,
            pick: game.generate(seed, 1).empty(),
            submitted: false,
            misses: 0,
            wins: vec![],
        }
    }

    fn phase(&self, result: Option<bool>) -> Result<Phase, Error> {
        match (self.submitted, result) {
            (false, _) => Ok(Phase::Planning),
            (true, Some(true)) => Ok(Phase::Won),
            (true, Some(false)) if self.misses > 0 => Ok(Phase::Miss),
            _ => Err(Error::InvalidSave),
        }
    }

    fn validate(&self, game: Game) -> Result<(), Error> {
        if self.edition != EDITION {
            return Err(Error::Edition);
        }
        if self.game != game {
            return Err(Error::WrongGame);
        }
        if !(1..=MAX_STAGE).contains(&self.stage)
            || self.wins.len() != MEMORY.min((self.stage - 1) as usize)
        {
            return Err(Error::InvalidSave);
        }
        if self
            .wins
            .iter()
            .rev()
            .enumerate()
            .any(|(n, win)| win.stage != self.stage - 1 - n as u32)
        {
            return Err(Error::InvalidSave);
        }
        Ok(())
    }

    fn view(&self, review: Option<u32>) -> Result<View, Error> {
        let mut scene = self.game.generate(self.seed, self.stage);
        let result = scene.resolve(&self.pick)?;
        let phase = self.phase(result)?;
        let cleared = if phase == Phase::Won {
            self.stage
        } else {
            self.stage - 1
        };
        let mut view = View {
            game: self.game,
            edition: self.edition,
            stage: self.stage,
            phase,
            pick: self.pick.clone(),
            hint: scene.hint(),
            scene,
            misses: self.misses,
            ready: result.is_some(),
            cleared,
            archive: self.wins.iter().rev().map(|w| w.stage).collect(),
            reviewing: false,
        };
        if let Some(stage) = review {
            let w = self
                .wins
                .iter()
                .find(|w| w.stage == stage)
                .ok_or(Error::MissingReplay)?;
            let mut old = self.game.generate(self.seed, stage);
            if old.resolve(&w.pick)? != Some(true) {
                return Err(Error::InvalidSave);
            }
            view.stage = stage;
            view.misses = w.misses;
            view.phase = Phase::Won;
            view.pick = w.pick.clone();
            view.ready = true;
            view.hint = old.hint();
            view.scene = old;
            view.reviewing = true;
        }
        Ok(view)
    }

    /// A failed command cannot change the durable slot. Review is read-only.
    pub fn apply(&mut self, game: Game, command: Command) -> Result<View, Error> {
        self.validate(game)?;
        if let Command::Review { stage } = command {
            return self.view(Some(stage));
        }
        if command == Command::Open {
            return self.view(None);
        }
        let mut scene = game.generate(self.seed, self.stage);
        let result = scene.resolve(&self.pick)?;
        let phase = self.phase(result)?;
        let mut next = self.clone();
        match command {
            Command::Plan { pick } if phase == Phase::Planning => {
                next.pick = pick;
            }
            Command::Clear if phase == Phase::Planning => {
                next.pick = scene.empty();
            }
            Command::Submit if phase == Phase::Planning => {
                if !result.ok_or(Error::Incomplete)? {
                    next.misses = next.misses.saturating_add(1);
                }
                next.submitted = true;
            }
            Command::Retry if phase == Phase::Miss => {
                next.submitted = false;
            }
            Command::Next if phase == Phase::Won && self.stage < MAX_STAGE => {
                next.wins.push(Win {
                    stage: self.stage,
                    pick: self.pick.clone(),
                    misses: self.misses,
                });
                if next.wins.len() > MEMORY {
                    next.wins.remove(0);
                }
                next.stage += 1;
                next.misses = 0;
                next.submitted = false;
                next.pick = game.generate(self.seed, next.stage).empty();
            }
            _ => return Err(Error::Locked),
        }
        let out = next.view(None)?;
        *self = next;
        Ok(out)
    }
}
