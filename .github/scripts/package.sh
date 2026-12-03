#!/usr/bin/env bash
# Runs `cargo packager`, working around an AppImage toolchain regression.
#
# `appimagetool` - which cargo-packager fetches from the linuxdeploy plugins'
# rolling `continuous` release, so it changes without this repo changing - now
# *fails* an AppDir when any entry is not readable/executable by group and
# others (it used to warn). cargo-packager writes its downloaded AppRun with
# mode 0764 and then copies it into the AppDir, so the copy lands at 0744, which
# is exactly the case that now aborts: every Linux package since the 2026-12-01
# rebuild of that tool fails with nothing but "exit code 1".
#
# So: give the cached AppRun a world-executable mode before packaging, and if
# packaging still trips the check, open up the AppDir and try once more.
#
# Usage: package.sh [cargo packager arguments...]
set -uo pipefail

LOG=packager.log

wants_appimage() {
    # Formats arrive as one comma-separated value ("--formats deb,appimage"), so
    # split on commas before looking for the word.
    printf '%s' " $* " | tr ',' ' ' | grep -qw appimage
}

seed_apprun() {
    local arch cache url
    arch="$(uname -m)"
    cache="${HOME}/.cache/.cargo-packager/AppImage"
    url="https://github.com/tauri-apps/binary-releases/releases/download/apprun-old/AppRun-${arch}"
    mkdir -p "$cache"
    # cargo-packager only downloads the file when it is missing, so seeding it
    # here is what decides the mode of the copy inside the AppDir.
    if [ ! -s "$cache/AppRun-${arch}" ]; then
        curl -fsSL --retry 3 -o "$cache/AppRun-${arch}" "$url" || return 0
    fi
    chmod 755 "$cache/AppRun-${arch}"
}

open_up_appdir() {
    local appdir
    appdir="$(find target -maxdepth 6 -type d -name '*.AppDir' -print -quit 2>/dev/null)"
    [ -n "$appdir" ] || return 0
    echo "making ${appdir} readable and executable for every user"
    chmod -R a+rX "$appdir" || true
}

report_failure() {
    local status="$1"
    echo "::group::cargo packager output"
    tail -n 120 "$LOG" || true
    echo "::endgroup::"
    echo "--- disk ---"
    df -h / 2>/dev/null || true
    du -sh target 2>/dev/null || true
    # Annotations are single-line, and the log needs a GitHub session to read,
    # so join the interesting tail into the annotation itself.
    local summary
    summary="$(grep -v '^[[:space:]]*$' "$LOG" | tail -n 25 | tr '\n' ' ' | tr -s ' ')"
    echo "::error title=cargo packager failed (exit ${status})::${summary//'%'/'%25'}"
}

if wants_appimage "$@"; then
    seed_apprun
fi

status=0
cargo packager "$@" --verbose > "$LOG" 2>&1 || status=$?

if [ "$status" -ne 0 ] && wants_appimage "$@"; then
    echo "cargo packager failed; opening up the AppDir and retrying once"
    grep -v '^[[:space:]]*$' "$LOG" | tail -n 15 || true
    open_up_appdir
    status=0
    cargo packager "$@" --verbose > "$LOG" 2>&1 || status=$?
fi

if [ "$status" -ne 0 ]; then
    report_failure "$status"
    exit "$status"
fi

tail -n 20 "$LOG" || true
