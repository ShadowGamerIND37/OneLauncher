#!/usr/bin/env python3
"""Turn compiler errors from a captured build log into GitHub annotations.

Run logs are only reachable through a web UI session; annotations show up
inline on the pull request instead, which is what people actually read.

Usage: annotate_errors.py [LOG ...]
"""

import re
import sys

LINE = re.compile(
    r"^(?P<path>[^\s:][^:]*?):(?P<line>\d+):(?P<col>\d+): error(?:\[[^\]]+\])?: (?P<message>.*)$"
)


def annotate(path: str) -> int:
    try:
        with open(path, encoding="utf-8", errors="replace") as handle:
            lines = handle.read().splitlines()
    except OSError:
        return 0

    # A failing test that exists in the log is reported by the failing tests
    # themselves (the tail annotation) or by the test summary in the workflow;
    # annotating every "test ... ok" line would bury them.
    reported = 0
    inside_test_block = False
    for line in lines:
        if line.startswith(("---- ", "failures:")):
            inside_test_block = True
        match = LINE.match(line)
        if not match:
            continue
        path = match["path"]
        column = match["col"]
        if path.startswith("test ") or path.startswith("failures") or inside_test_block:
            continue
        message = match["message"].replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
        print(
            "::error file={path},line={line},col={col}::{message}".format(
                path=path, line=match["line"], col=column, message=message
            )
        )
        reported += 1
    return reported


def main(argv: list[str]) -> int:
    total = sum(annotate(path) for path in argv[1:])
    print(f"annotated {total} compile error(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
