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
fi

exit "$status"
