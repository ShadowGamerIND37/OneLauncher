use interfrost::api::minecraft::{Os, OsRule, Rule, RuleAction};

use tglauncher_common::os_ext::OsExt;

#[must_use]
pub fn validate_rules(rules: &[Rule], java_arch: &str, updated: bool) -> bool {
    let mut rule = rules
        .iter()
        .map(|r| validate_rule(r, java_arch, updated))
        .collect::<Vec<Option<bool>>>();

    if rules
        .iter()
        .all(|r| matches!(r.action, RuleAction::Disallow))
    {
        rule.push(Some(true));
    }

    !(rule.iter().any(|r| r == &Some(false)) || rule.iter().all(Option::is_none))
}

#[must_use]
pub fn validate_rule(rule: &Rule, java_arch: &str, updated: bool) -> Option<bool> {
    let result = match rule {
        Rule { os: Some(os), .. } => validate_os_rule(os, java_arch, updated),
        Rule {
            features: Some(features),
            ..
        } => {
            !features.is_demo_user.unwrap_or(true)
                || features.has_custom_resolution.unwrap_or(false)
                || !features.has_quick_plays_support.unwrap_or(true)
                || !features.is_quick_play_multiplayer.unwrap_or(true)
                || !features.is_quick_play_realms.unwrap_or(true)
                || !features.is_quick_play_singleplayer.unwrap_or(true)
        }
        _ => return Some(true),
    };

    match rule.action {
        RuleAction::Allow => Some(result),
        RuleAction::Disallow => {
            if result {
                Some(false)
            } else {
                None
            }
        }
    }
}

#[must_use]
pub fn validate_os_rule(rule: &OsRule, java_arch: &str, updated: bool) -> bool {
    os_rule_matches(
        rule,
        &Os::native(),
        &Os::native_arch(java_arch),
        java_arch,
        updated,
    )
}

/// Host-independent core of [`validate_os_rule`] so the manifest semantics can be
/// unit-tested on any machine.
#[must_use]
pub fn os_rule_matches(
    rule: &OsRule,
    host_os: &Os,
    host_arch: &Os,
    java_arch: &str,
    updated: bool,
) -> bool {
    let mut rule_match = true;

    if let Some(arch) = &rule.arch {
        // A rule's "arch" matches the running JVM's architecture. "x86"/"arm" are
        // the manifests' names for the 32-bit variants, everything else is exact.
        rule_match &= arch_matches(arch, java_arch);
    }

    if let Some(name) = &rule.name {
        // Entries that name an architecture ("linux-arm64", "osx-arm64", ...) are
        // only ever exact: matching them through their OS family would make an
        // ARM-only allow rule apply to x86_64 hosts. Plain family names
        // ("linux", "osx", "windows") match the family in updated manifests and
        // only the exact arch in legacy ones.
        // (This used to be `||`, which is always true and made every entry -
        // including the ARM ones - take the family path.)
        let exact_only = !updated || name.get_os() != *name;
        rule_match &= if exact_only {
            host_arch == name
        } else {
            host_os == &name.get_os() || host_arch == name
        };
    }

    rule_match
}

/// Manifest `arch` names against the running JVM's `os.arch`. The two spellings in
/// the wild differ (manifests say "arm64", macOS ARM JVMs report "aarch64"), so
/// the compact families are compared by name list.
fn arch_matches(rule_arch: &str, java_arch: &str) -> bool {
    let normalized = java_arch.to_ascii_lowercase();
    match rule_arch.to_ascii_lowercase().as_str() {
        "x86" => matches!(normalized.as_str(), "x86" | "i386" | "i486" | "i586" | "i686"),
        "arm" => matches!(normalized.as_str(), "arm" | "arm32"),
        "arm64" | "aarch64" => matches!(normalized.as_str(), "aarch64" | "arm64"),
        "x86_64" | "amd64" | "x64" => {
            matches!(normalized.as_str(), "amd64" | "x86_64" | "x64")
        }
        other => normalized == other,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    /// `OsRule` is `non_exhaustive` upstream, so rules are built from the
    /// manifest text the way Minecraft ships them.
    fn rule(arch: Option<&str>, name: Option<&str>) -> OsRule {
        serde_json::from_value(serde_json::json!({ "arch": arch, "name": name }))
            .expect("valid os rule")
    }

    #[test]
    fn linux_arm_rule_never_matches_an_x86_64_host() {
        let arm = rule(None, Some("linux-arm64"));
        assert!(!os_rule_matches(
            &arm,
            &Os::Linux,
            &Os::Linux,
            "amd64",
            true
        ));
        assert!(os_rule_matches(
            &arm,
            &Os::Linux,
            &Os::LinuxArm64,
            "aarch64",
            true
        ));
    }

    #[test]
    fn updated_manifests_match_plain_os_families() {
        let linux = rule(None, Some("linux"));
        assert!(os_rule_matches(
            &linux,
            &Os::Linux,
            &Os::Linux,
            "amd64",
            true
        ));
        assert!(os_rule_matches(
            &linux,
            &Os::Linux,
            &Os::LinuxArm64,
            "aarch64",
            true
        ));
        assert!(!os_rule_matches(
            &linux,
            &Os::Windows,
            &Os::Windows,
            "amd64",
            true
        ));

        // an osx-arm64 entry must not apply to an Intel Mac through "osx"
        let osx_arm = rule(None, Some("osx-arm64"));
        assert!(os_rule_matches(
            &osx_arm,
            &Os::Osx,
            &Os::OsxArm64,
            "aarch64",
            true
        ));
        assert!(!os_rule_matches(
            &osx_arm,
            &Os::Osx,
            &Os::Osx,
            "amd64",
            true
        ));
    }

    #[test]
    fn legacy_manifests_need_an_exact_arch_match() {
        let linux = rule(None, Some("linux"));
        assert!(os_rule_matches(
            &linux,
            &Os::Linux,
            &Os::Linux,
            "amd64",
            false
        ));
        assert!(!os_rule_matches(
            &linux,
            &Os::Linux,
            &Os::LinuxArm64,
            "aarch64",
            false
        ));
    }

    #[test]
    fn thirty_two_bit_arch_rules_match_their_own_arch() {
        let x86 = rule(Some("x86"), None);
        assert!(os_rule_matches(
            &x86,
            &Os::Windows,
            &Os::Windows,
            "x86",
            true
        ));
        assert!(!os_rule_matches(
            &x86,
            &Os::Windows,
            &Os::Windows,
            "amd64",
            true
        ));

        let arm = rule(Some("arm"), None);
        assert!(os_rule_matches(
            &arm,
            &Os::Linux,
            &Os::LinuxArm32,
            "arm",
            true
        ));
        assert!(!os_rule_matches(
            &arm,
            &Os::Linux,
            &Os::LinuxArm64,
            "aarch64",
            true
        ));
    }

    #[test]
    fn sixty_four_bit_arch_rules_are_not_ignored() {
        for manifest_arch in ["arm64", "aarch64"] {
            let arm = rule(Some(manifest_arch), None);
            // macOS ARM JVMs report os.arch=aarch64 while manifests say arm64
            for jvm_arch in ["aarch64", "arm64"] {
                assert!(os_rule_matches(
                    &arm,
                    &Os::Osx,
                    &Os::OsxArm64,
                    jvm_arch,
                    true
                ));
            }
            assert!(!os_rule_matches(&arm, &Os::Osx, &Os::Osx, "amd64", true));
        }

        for manifest_arch in ["x86_64", "amd64"] {
            let x64 = rule(Some(manifest_arch), None);
            assert!(os_rule_matches(
                &x64,
                &Os::Linux,
                &Os::Linux,
                "amd64",
                true
            ));
            assert!(os_rule_matches(
                &x64,
                &Os::Linux,
                &Os::Linux,
                "x86_64",
                true
            ));
            // a rule that names the 64-bit PC arch must not match an ARM host
            assert!(!os_rule_matches(
                &x64,
                &Os::Linux,
                &Os::LinuxArm64,
                "aarch64",
                true
            ));
        }
    }
}
