---
"tglauncher_app": patch
---

Self-host the Terms of Service / Privacy Policy in this repo (`legal/tos.json`, TG-written text — no more third-party legal text) and compile it into the binary as a fallback, so the terms page always shows the text even when the backend is unreachable. Also restored the consent gate's backend host lists (the rebrand had repointed them to non-existent hosts, which broke the decline-TOS network gate).
