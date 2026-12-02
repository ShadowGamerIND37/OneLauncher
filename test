<div align="center">

<img src=".github/media/RepoBanner.png" alt="TG Launcher" width="100%" />

# TG Launcher

**A fast, open-source Minecraft launcher — now fully rebranded and self-hosted.**

[![Release](https://img.shields.io/github/v/release/ShadowGamerIND37/OneLauncher?label=release&color=6366f1)](https://github.com/ShadowGamerIND37/OneLauncher/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0--only-22c55e)](./LICENSE)
[![Built with Rust](https://img.shields.io/badge/built%20with-Rust-000000?logo=rust&logoColor=white)](https://www.rust-lang.org/)
[![Changesets](https://img.shields.io/badge/changesets-enabled-6366f1)](./.changeset)

TG Launcher is a 100% open-source Minecraft client. Pick a version and loader, press play —
the launcher handles Java, the game files and the loader for you. Mods and modpacks are
**never installed automatically**; you choose exactly what goes into your instance.

</div>

---

## ⬇️ Download

| Platform | Download |
|---|---|
| 🪟 **Windows — installer (NSIS)** | [`TGLauncher_2.13.0_x64-setup.exe`](https://github.com/ShadowGamerIND37/OneLauncher/raw/main/dist/TGLauncher_2.13.0_x64-setup.exe) |
| 🪟 **Windows — portable** | [`TGLauncher_2.13.0_windows_x86_64.exe`](https://github.com/ShadowGamerIND37/OneLauncher/raw/main/dist/TGLauncher_2.13.0_windows_x86_64.exe) *(x86_64 = x64, same build)* |
| 🍎 **macOS (Intel & Apple Silicon)** | [GitHub Releases](https://github.com/ShadowGamerIND37/OneLauncher/releases/latest) — DMG / App Bundle |
| 🐧 **Linux (x86_64)** | [GitHub Releases](https://github.com/ShadowGamerIND37/OneLauncher/releases/latest) — AppImage / DEB / RPM, plus [AUR](https://aur.archlinux.org/packages/tglauncher-bin), [COPR](https://copr.fedorainfracloud.org/coprs/tg/tglauncher/) and Flatpak |

> All published binaries are code-signed for free by [SignPath.io](https://signpath.io) — see [Code signing](#code-signing) below.

<details>
<summary>🐧 <b>Flatpak install</b></summary>

```sh
flatpak install ./TGLauncher_2.13.0_linux_x86_64.flatpak
```

</details>

<details>
<summary>🐧 <b>Fedora / RHEL (COPR)</b></summary>

```sh
sudo dnf copr enable tg/tglauncher
sudo dnf install tglauncher-bin
```

</details>

<details>
<summary>🐧 <b>Arch (AUR)</b></summary>

```sh
yay -S tglauncher-bin        # or your AUR helper of choice
```

</details>

---

## ✨ Features

- **🚀 One-click play** — versions, loaders (Fabric, Forge, NeoForge, Quilt, Ornithe) and Java are managed for you
- **👤 Flexible sign-in** — Microsoft account, **ely.by** account, or an **offline (crack)** account; switch accounts in Settings → Accounts
- **🧩 Mods stay manual** — browse and install modpacks/mods from Modrinth & CurseForge yourself; nothing is ever downloaded into your game automatically
- **📦 Instances** — isolated per-version game folders with their own mods, settings and saves
- **🎨 Wardrobe & cosmetics**, **📊 stats**, **💬 chat & lobby**, **☁️ cloud sync** of instances and settings
- **🔗 Deep links** — `tglauncher://` links open straight into the launcher
- **🌍 Translated** UI (Crowdin) and **🖼️ self-hosted** version catalog — the version list works even offline
- **🔄 Auto-updating** builds on Windows/macOS/Linux packages

### Mods

Optional TG mod jars live in [`dist/mods/`](dist/mods) (`TGPolyPlus`, `TGOneConfig`, `tgvanillahud`, `tgclient-hud` — the rebranded TG Client HUD, built from `mods/tgclient-hud/`).
The launcher does **not** install them on its own — drop them into your instance's mods folder
(or use the in-app mod browser) if you want them.

---

## 🛠️ Building from source

Requirements: **Rust 1.97+** ([rustup](https://rustup.rs/)).

```sh
# Run the app
cargo run -p tglauncher_app

# Release binary
cargo build -p tglauncher_app --release        # -> target/release/tglauncher_app(.exe)
```

Packaging uses [**cargo-packager**](https://github.com/crabnebula-dev/cargo-packager)
(config in [`packages/tglauncher_app/Cargo.toml`](./packages/tglauncher_app/Cargo.toml)):

```sh
cargo install cargo-packager --locked
cargo build --release -p tglauncher_app
cargo packager --release -p tglauncher_app --formats nsis   # Windows: nsis · macOS: app,dmg · Linux: deb,appimage
```

The workspace version lives in the root [`Cargo.toml`](./Cargo.toml) (`[workspace.package]`).
User-facing changes need a change file in [`.changeset/`](./.changeset)
(`knope document-change`); the release workflow turns them into versions, `CHANGELOG.md`
entries and GitHub release notes.

---

## 🤝 Contributing

Contributions are welcome! Please read [`CONTRIBUTING.md`](./CONTRIBUTING.md) first,
and check the [issue tracker](https://github.com/ShadowGamerIND37/OneLauncher/issues)
before starting something big. PRs need a changeset for user-facing changes
(the CI `changeset` check enforces it — label `no changeset` for docs/binaries-only PRs).

---

## 🔏 Code signing

This program uses free code signing provided by [SignPath.io](https://signpath.io?utm_source=foundation&utm_medium=github&utm_campaign=0install)
and a certificate by the [SignPath Foundation](https://signpath.org?utm_source=foundation&utm_medium=github&utm_campaign=0install).
Thanks to them for supporting OSS!

---

## 📜 License

[GPL-3.0-only](./LICENSE) © TG Launcher contributors.

<div align="center">
<sub>TG Launcher is not affiliated with Mojang or Microsoft. Minecraft is a trademark of Mojang Synergies AB.</sub>
</div>
