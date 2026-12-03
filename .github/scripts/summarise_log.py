#!/usr/bin/env python3
"""Summarise a failed build log for a pull request comment.

Run logs live behind a web session, so CI failures are hard to read remotely.
This prints the interesting part of a log (errors, panics, the kill messages)
with ANSI colour codes removed.

Usage: summarise_log.py LOG [--limit N] [--out FILE]
"""

import argparse
import re
import sys

ANSI = re.compile(r"\x1b\[[0-9;]*[A-Za-z]")
NOISE = re.compile(r"^\s*(Checking|Compiling|Downloaded|Downloading|Fresh|Blocking)\b")


def interesting(lines: list[str]) -> list[str]:
    hits = [
        line
        for line in lines
        if re.search(r"\berror\b|\bpanicked\b|\baborting\b|\bkilled\b|\bfatal\b|could not compile", line, re.I)
        and not NOISE.match(line)
    ]
    if not hits:
        hits = [line for line in lines if line.strip() and not NOISE.match(line)]
    return hits


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("log")
    parser.add_argument("--limit", type=int, default=40)
    parser.add_argument("--out")
    args = parser.parse_args()

    try:
        with open(args.log, encoding="utf-8", errors="replace") as handle:
            lines = [ANSI.sub("", line).rstrip("\n") for line in handle]
    except OSError as err:
        print(f"could not read {args.log}: {err}", file=sys.stderr)
        return 0

    selected = interesting(lines)[-args.limit :]
    text = "\n".join(selected) if selected else "(log was empty)"
    if args.out:
        with open(args.out, "w", encoding="utf-8") as handle:
            handle.write(text + "\n")
    print(text)
    return 0


if __name__ == "__main__":
    sys.exit(main())
