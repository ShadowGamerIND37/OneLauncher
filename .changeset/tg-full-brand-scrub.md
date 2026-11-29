---
"tglauncher_app": minor
---

Complete the TG rebrand: rename all internal `oneclient_*` crates to `tglauncher_*` (the binary is now `tglauncher_app.exe`), and remove every remaining OneClient/Polyfrost string from the product — display text, lang keys, URL scheme arms, env vars (`TGLAUNCHER_*`), docs, issue templates, packaging and signing configs. Only the functional Polyfrost backend endpoints remain (data-v2/meta/share/translations.r2/status/repo/plus `.polyfrost.org`), since those hostnames are required for bundles, version metadata, translations, shares and publishing; visible links (Discord, legal, docs) now point at the GitHub repo.
