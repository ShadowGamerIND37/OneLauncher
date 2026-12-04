# TG Launcher downloads

Windows builds (both files are the **same x64 / AMD64 build** — `x86_64` is the
Rust target-triple name for the same architecture Microsoft calls `x64`):

- `TGLauncher_<version>_windows_x86_64.exe` — portable executable ("x86_64" = x64)
- `TGLauncher_<version>_x64-setup.exe` — NSIS installer

These two files are refreshed automatically after every successful build of
`main` (the note at the bottom of this file names the build) — so if the commit
date on the folder looks old but the note names a recent run, the files are
current.

Linux/macOS packages are not mirrored here; download them from the **Artifacts**
section of the newest run of the *TG Launcher Nightly* workflow. Their labels
follow the same `x86_64` / `aarch64` names. `mods/` holds the optional TG mod jars (`TGPolyPlus`, `TGOneConfig`, `tgvanillahud`,
`tgclient-hud`) — the launcher never installs them automatically; add them manually
if you want them.


<!-- dist-mirror:start -->
_These two files are published automatically from build [47291722990](https://github.com/ShadowGamerIND37/TGLauncher/actions/runs/47291722990) (commit `ccf30cc`, 2026-12-04). Do not edit them by hand._
<!-- dist-mirror:end -->
