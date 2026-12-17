"""UTF-8 CSV loading and boundary validation for variant 22."""

from __future__ import annotations

import csv
import math
from pathlib import Path

from .errors import DataError
from .types import ProjectTaskRecord

CSV_HEADER = ["name", "assignee", "hours", "status", "priority"]


def load_records(path: Path) -> list[ProjectTaskRecord]:
    """Read variant-22 CSV records and convert values at the input boundary.

    An empty physical file and a file containing only the exact header both return
    an empty list. A non-empty file with a missing or different header is invalid.

    Args:
        path: UTF-8 CSV source file.

    Raises:
        DataError: If the file cannot be read or one row is structurally invalid.
    """
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None:
                return []
            if reader.fieldnames != CSV_HEADER:
                raise DataError("Некоректний заголовок CSV")
            return [
                _parse_record(row, row_number) for row_number, row in enumerate(reader, start=2)
            ]
    except OSError as error:
        raise DataError(f"Не вдалося прочитати CSV-файл: {path}") from error


def _parse_record(
    row: dict[str, str | None],
    row_number: int,
) -> ProjectTaskRecord:
    """Convert one DictReader row to the typed project-task dictionary."""
    name = _required_text(row, "name", row_number)
    assignee = _required_text(row, "assignee", row_number)
    status = _required_text(row, "status", row_number).casefold()
    hours = _non_negative_float(row, "hours", row_number)
    priority = _non_negative_int(row, "priority", row_number)
    return {
        "name": name,
        "assignee": assignee,
        "hours": hours,
        "status": status,
        "priority": priority,
    }


def _required_text(row: dict[str, str | None], field: str, row_number: int) -> str:
    try:
        value = row[field]
    except KeyError as error:
        raise DataError(f"Рядок {row_number}: відсутнє поле {field}") from error
    if value is None or not value.strip():
        raise DataError(f"Рядок {row_number}: поле {field} порожнє")
    return value.strip()


def _non_negative_float(row: dict[str, str | None], field: str, row_number: int) -> float:
    value = _required_text(row, field, row_number)
    try:
        number = float(value)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: поле {field} має бути числом") from error
    if not math.isfinite(number) or number < 0:
        raise DataError(f"Рядок {row_number}: поле {field} має бути невід'ємним числом")
    return number


def _non_negative_int(row: dict[str, str | None], field: str, row_number: int) -> int:
    value = _required_text(row, field, row_number)
    try:
        number = int(value)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: поле {field} має бути цілим числом") from error
    if number < 0:
        raise DataError(f"Рядок {row_number}: поле {field} має бути невід'ємним")
    return number
