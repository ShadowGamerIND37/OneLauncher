# TG Launcher downloads

Windows builds (both files are the **same x64 / AMD64 build** — `x86_64` is the
Rust target-triple name for the same architecture Microsoft calls `x64`):

- `TGLauncher_<version>_windows_x86_64.exe` — portable executable ("x86_64" = x64)
- `TGLauncher_<version>_x64-setup.exe` — NSIS installer

Linux/macOS packages published by CI use the matching `x86_64` / `aarch64`
labels. `mods/` holds the optional TG mod jars (`TGPolyPlus`, `TGOneConfig`, `tgvanillahud`,
`tgclient-hud`) — the launcher never installs them automatically; add them manually
if you want them.
