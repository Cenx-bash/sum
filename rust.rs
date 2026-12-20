use std::{fs, path::PathBuf};

pub const DEFAULT_HOME: &str = "https://duckduckgo.com";

/// Home page, favorites and history, saved as plain text.
pub struct Store {
    dir: PathBuf,
    pub home: String,
    pub favorites: Vec<String>,
    pub history: Vec<String>,
}

impl Store {
    pub fn load() -> Self {
        let base = std::env::var_os("HOME")
            .or_else(|| std::env::var_os("APPDATA"))
            .map(PathBuf::from)
            .unwrap_or_default();
        let dir = base.join(".xpbrowser");
        let lines = |name: &str| -> Vec<String> {
            fs::read_to_string(dir.join(name))
                .map(|s| s.lines().map(String::from).collect())
                .unwrap_or_default()
        };
        let home = lines("home").into_iter().next().unwrap_or_else(|| DEFAULT_HOME.into());
        let (favorites, history) = (lines("favorites"), lines("history"));
        Self { dir, home, favorites, history }
    }

    pub fn visit(&mut self, url: &str) {
        if self.history.first().map(String::as_str) != Some(url) {
            self.history.insert(0, url.into());
            self.history.truncate(200);
            self.save();
        }
    }

    pub fn save(&self) {
        let write = || -> std::io::Result<()> {
            fs::create_dir_all(&self.dir)?;
            fs::write(self.dir.join("home"), &self.home)?;
            fs::write(self.dir.join("favorites"), self.favorites.join("\n"))?;
            fs::write(self.dir.join("history"), self.history.join("\n"))
        };
        if let Err(e) = write() {
            eprintln!("could not save settings: {e}");
        }
  
  }
}
