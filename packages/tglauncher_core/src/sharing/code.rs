use std::fmt;

use serde::{Deserialize, Deserializer, Serialize, Serializer};

pub const CODE_LENGTH: usize = 8;
pub const SHARE_LINK_BASE: &str = "https://github.com/ShadowGamerIND37/OneLauncher";
pub const SHARE_LINK_HOSTS: &[&str] = &["github.com", "www.github.com"];
/// Path segment [`ShareCode::web_link`] puts the code under.
pub const SHARE_LINK_PATH: &str = "share";
pub const APP_LINK_HOST: &str = "share";

const APP_SCHEMES: &[&str] = &["tglauncher", "tglauncher-dev", "tglauncher", "tglauncher-dev"];
const ALPHABET: &[u8; 32] = b"0123456789ABCDEFGHJKMNPQRSTVWXYZ";

/// The path segments in front of the code in a link made by
/// [`ShareCode::web_link`], derived from the same base so the two cannot drift
/// apart (they did: the link pointed at the repository root, which
/// [`ShareCode::parse`] then refused).
fn share_link_prefix() -> Vec<&'static str> {
    let mut prefix: Vec<&'static str> = SHARE_LINK_BASE
        .split('/')
        .skip(3)
        .filter(|part| !part.is_empty())
        .collect();
    prefix.push(SHARE_LINK_PATH);
    prefix
}

#[derive(Debug, Clone, PartialEq, Eq, Hash, PartialOrd, Ord)]
pub struct ShareCode(String);

impl ShareCode {
    #[must_use]
    pub fn generate() -> Self {
        let mut bits: u64 = rand::random();
        let code = (0..CODE_LENGTH)
            .map(|_| {
                let index = (bits & 0x1f) as usize;
                bits >>= 5;
                ALPHABET[index] as char
            })
            .collect();
        Self(code)
    }

    #[must_use]
    pub fn parse(input: &str) -> Option<Self> {
        let input = input.trim();
        if input.contains("://") {
            return Self::from_link(input);
        }
        Self::from_code(input)
    }

    fn from_code(input: &str) -> Option<Self> {
        let mut code = String::with_capacity(CODE_LENGTH);
        for ch in input.chars() {
            if ch == '-' || ch.is_whitespace() {
                continue;
            }
            let normal = match ch.to_ascii_uppercase() {
                'O' => '0',
                'I' | 'L' => '1',
                other => other,
            };
            if !normal.is_ascii() || !ALPHABET.contains(&(normal as u8)) {
                return None;
            }
            code.push(normal);
        }
        (code.len() == CODE_LENGTH).then_some(Self(code))
    }

    fn from_link(input: &str) -> Option<Self> {
        let url = url::Url::parse(input).ok()?;
        let scheme = url.scheme().to_ascii_lowercase();
        let host = url.host_str()?.to_ascii_lowercase();
        let segments: Vec<&str> = url
            .path_segments()?
            .filter(|segment| !segment.is_empty())
            .collect();
        let (code, prefix) = segments.split_last()?;
        let ours = if APP_SCHEMES.contains(&scheme.as_str()) {
            host == APP_LINK_HOST && prefix.is_empty()
        } else if scheme == "https" && SHARE_LINK_HOSTS.contains(&host.as_str()) {
            // Only links that live where [`Self::web_link`] puts them count, so a
            // repository file whose name looks like a code is not a share link.
            // Compared segment by segment, so repeated separators and a trailing
            // slash do not change the answer.
            *prefix == share_link_prefix().as_slice()
        } else {
            false
        };
        if !ours {
            return None;
        }
        Self::from_code(code)
    }

    #[must_use]
    pub fn as_str(&self) -> &str {
        &self.0
    }

    #[must_use]
    pub fn pretty(&self) -> String {
        let (head, tail) = self.0.split_at(CODE_LENGTH / 2);
        format!("{head}-{tail}")
    }

    #[must_use]
    pub fn web_link(&self) -> String {
        format!("{SHARE_LINK_BASE}/{SHARE_LINK_PATH}/{}", self.0)
    }

    #[must_use]
    pub fn app_link(&self, scheme: &str) -> String {
        format!("{scheme}://{APP_LINK_HOST}/{}", self.0)
    }
}

impl fmt::Display for ShareCode {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(&self.pretty())
    }
}

impl Serialize for ShareCode {
    fn serialize<S: Serializer>(&self, serializer: S) -> Result<S::Ok, S::Error> {
        serializer.serialize_str(&self.0)
    }
}

impl<'de> Deserialize<'de> for ShareCode {
    fn deserialize<D: Deserializer<'de>>(deserializer: D) -> Result<Self, D::Error> {
        let raw = String::deserialize(deserializer)?;
        Self::from_code(&raw).ok_or_else(|| serde::de::Error::custom("not a share code"))
    }
}

#[cfg(test)]
mod link_tests {
    use super::{SHARE_LINK_BASE, SHARE_LINK_PATH, ShareCode};

    #[test]
    fn a_web_link_parses_back_into_its_code() {
        let code = ShareCode::parse("ABCDEFGH").expect("valid code");
        let link = code.web_link();
        assert_eq!(
            link,
            format!("{SHARE_LINK_BASE}/{SHARE_LINK_PATH}/ABCDEFGH"),
            "the link has to point where parse looks"
        );
        assert_eq!(ShareCode::parse(&link), Some(code.clone()));
        // trailing slash and an extra separator are the same link
        assert_eq!(ShareCode::parse(&format!("{link}/")), Some(code.clone()));
        assert_eq!(
            ShareCode::parse(&link.replace("/share/", "//share//")),
            Some(code)
        );
    }

    #[test]
    fn app_links_parse_back_into_their_code() {
        let code = ShareCode::parse("ABCDEFGH").expect("valid code");
        for scheme in ["tglauncher", "tglauncher-dev"] {
            assert_eq!(
                ShareCode::parse(&code.app_link(scheme)),
                Some(code.clone())
            );
        }
    }

    #[test]
    fn links_outside_the_share_path_are_not_codes() {
        let base = SHARE_LINK_BASE;
        for link in [
            // a repository file that happens to be named like a code
            format!("{base}/blob/main/ABCDEFGH"),
            format!("{base}/ABCDEFGH"),
            format!("{base}/share/ABCDEFGH/extra"),
            "https://example.test/share/ABCDEFGH".to_string(),
            "http://github.com/share/ABCDEFGH".to_string(),
        ] {
            assert_eq!(ShareCode::parse(&link), None, "{link}");
        }
    }
}
