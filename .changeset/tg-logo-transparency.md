---
"tglauncher_app": patch
---

Fix the launcher logo rendering: the master emblem PNG had an opaque white card behind the purple tile, so every icon (window, taskbar, tray, in-app navbar icon) showed a white border on dark backgrounds. The master now has a transparent background and all icon assets (PNG/ICO/ICNS/tray/StoreLogo/logo.svg/icon-logo.svg/iconset/DMG) were regenerated. Also fixed the onboarding/navbar showing two logo tiles: `theme::wordmark` rendered the square emblem SVG next to the logo icon — it now renders the "TG LAUNCHER" text wordmark again (splash screen too).
