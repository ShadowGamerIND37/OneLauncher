#!/usr/bin/env python3
"""Emit the tail of a failed step's log as PR annotations.

Fallback for when the log does not use rustc's `file:line:col:` prefix (the
existing code base may not be warning-free, and clippy can fail for reasons
that have no source location at all).

Usage: annotate_tail.py LOG [LINES]
"""

import sys


def escape(text: str) -> str:
    return text.replace("%", "%25").replace("\r", "").replace("\n", "%0A")


def main(argv: list[str]) -> int:
    if len(argv) < 2:
        print("usage: annotate_tail.py LOG [LINES]", file=sys.stderr)
        return 2

    path = argv[1]
    limit = int(argv[2]) if len(argv) > 2 else 120
    try:
        with open(path, encoding="utf-8", errors="replace") as handle:
            lines = [line.rstrip("\n") for line in handle]
    except OSError as err:
        print(f"::error::could not read {path}: {err}")
        return 0

    interesting = [
        line
        for line in lines
        if line.strip() and not line.startswith(("::", "  Downloaded", "  Compiling", "   Compiling"))
    ]
    for line in interesting[-limit:]:
        print(f"::error::{escape(line)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
