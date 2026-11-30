# TG Client HUD — local-by-default networking

The mod makes **no network calls by default**. Presence heartbeats, cosmetic
resolution, skin/cape CDN fetches, store traffic and account IPC remote calls
are all disabled until you explicitly configure a backend.

Everything the mod needs locally (HUD modules, settings, local cosmetics
equip, cached assets under `config/tgclientcore/asset-cache`) works offline.

## Opt-in self-hosted backend

1. Copy `config/backend_url.txt.example` to
   `<game dir>/config/tgclientcore/backend_url.txt` and set your base URL, or
2. pass `-Dtgclient.backend.url=https://your-host` on the JVM command line.

HTTPS is required; plain HTTP is accepted only for `localhost`/`127.0.0.1`
development. When no URL is configured, the mod logs
`No TgClient backend configured - running in local mode (no network calls)`
once and stays silent afterwards.

The launcher-side account switcher talks to the launcher over loopback IPC
(`TGCLIENT_ACCOUNT_PORT` / `TGCLIENT_ACCOUNT_CAPABILITY` env vars) and needs
no public endpoint.
