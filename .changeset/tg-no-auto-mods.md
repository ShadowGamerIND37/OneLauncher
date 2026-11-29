---
"tglauncher_app": patch
"tglauncher_content": patch
---

Mods are strictly opt-in now: background bundle sync only records the catalog (no archive downloads at startup), `archives_for` never pulls anything, and archives download only when the user opens the bundle picker or explicitly installs (`ensure_archives_for`). Onboarding no longer pre-selects any bundle files — nothing is installed unless the user ticks it.
