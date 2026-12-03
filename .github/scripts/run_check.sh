#!/usr/bin/env bash
# Runs one command, keeps its output in a log, and - when it fails - reports the
# compiler errors as pull request annotations.
#
# Usage: run_check.sh LOG COMMAND [ARG ...]
set -uo pipefail

log="$1"
shift

"$@" 2>&1 | tee "$log"
status=${PIPESTATUS[0]}

if [ "$status" -ne 0 ]; then
    echo "::group::$log failures"
    tail -n 60 "$log" || true
    echo "::endgroup::"
    annotated=$(python3 .github/scripts/annotate_errors.py "$log" | tail -n 1) || true
    echo "$annotated"
    case "$annotated" in
        "annotated 0 "*|"") python3 .github/scripts/annotate_tail.py "$log" ;;
    esac
    # Also leave the interesting part in a file the workflow can attach to the
    # pull request: annotations made from this step are reported against
    # .github/workflows/tglauncher_check.yml as a whole, which loses the text.
    python3 .github/scripts/summarise_log.py "$log" --out "$log.summary" >/dev/null 2>&1 || true
fi

exit "$status"
