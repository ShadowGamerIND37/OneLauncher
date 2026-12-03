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


# A panic message is only the first line of the failure: the values that did
# not match (`left:` / `right:`) follow on the next lines, and without them the
# comment says a test failed but not why.
CONTEXT_LINES = 6


def interesting(lines: list[str]) -> list[str]:
    hits = [
        index
        for index, line in enumerate(lines)
        if re.search(r"\berror\b|\bpanicked\b|\baborting\b|\bkilled\b|\bfatal\b|could not compile", line, re.I)
        and not NOISE.match(line)
    ]
    if not hits:
        return [line for line in lines if line.strip() and not NOISE.match(line)]

    keep: list[str] = []
    shown_until = -1
    for index in hits:
        for offset in range(index, min(index + CONTEXT_LINES + 1, len(lines))):
            if offset <= shown_until:
                continue
            line = lines[offset]
            # stop at the next test result, so one failure does not drag in
            # the tests that ran after it
            if line.startswith(("test ", "running ", "failures:", "---- ")) and offset > index:
                break
            if line.strip():
                keep.append(line)
            shown_until = offset
    return keep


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
