"""Command-line boundary for the Lab 06 Python package."""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

from .analysis import summarize
from .errors import DataError
from .loader import load_records
from .reporting import format_report, write_report


def _configure_utf8(stream: object) -> None:
    """Request UTF-8 console output when the current stream supports it."""
    try:
        stream.reconfigure(encoding="utf-8")  # type: ignore[attr-defined]
    except (AttributeError, ValueError):
        pass


def main(argv: list[str] | None = None) -> int:
    """Read CSV, write the deterministic report, and return a process exit code."""
    parser = argparse.ArgumentParser(description="Формує звіт Lab 06 для проєктних задач.")
    parser.add_argument("input_csv", type=Path, help="Шлях до вхідного CSV")
    parser.add_argument("output_report", type=Path, help="Шлях до вихідного звіту")
    args = parser.parse_args(argv)
    _configure_utf8(sys.stdout)
    _configure_utf8(sys.stderr)
    try:
        summary = summarize(load_records(args.input_csv), "hours", hours="Години")
        write_report(args.output_report, format_report(summary))
    except DataError as error:
        print(f"Помилка даних: {error}", file=sys.stderr)
        return 2
    print(f"Звіт записано: {args.output_report}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
