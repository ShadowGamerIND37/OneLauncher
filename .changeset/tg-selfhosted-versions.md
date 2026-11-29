---
"tglauncher_app": patch
---

Fix the empty Versions list: the version catalog is now self-hosted in this repo (`versions/metadata.json`, served via raw.githubusercontent) and compiled into the binary as a bundled fallback, so versions always render even offline. Restored the functional backend content paths (bundle catalogs, ToS, moderation lists, translations) that the rebrand had repointed to a non-existent path.
