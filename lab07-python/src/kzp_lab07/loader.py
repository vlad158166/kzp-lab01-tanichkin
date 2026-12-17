"""UTF-8 CSV loader that creates validated Lab 07 task objects."""

from __future__ import annotations

import csv
import math
from pathlib import Path

from .errors import DataError
from .models import DevelopmentTask, ProjectTask, TestingTask

CSV_HEADER = ["name", "assignee", "hours", "status", "priority"]


def load_records(path: Path) -> list[ProjectTask]:
    """Read CSV and instantiate the documented subtype for every row."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None:
                return []
            if reader.fieldnames != CSV_HEADER:
                raise DataError("Некоректний заголовок CSV")
            return [_parse_task(row, number) for number, row in enumerate(reader, start=2)]
    except OSError as error:
        raise DataError(f"Не вдалося прочитати CSV-файл: {path}") from error


def _parse_task(row: dict[str, str | None], row_number: int) -> ProjectTask:
    name = _required_text(row, "name", row_number)
    assignee = _required_text(row, "assignee", row_number)
    status = _required_text(row, "status", row_number).casefold()
    hours = _non_negative_float(row, "hours", row_number)
    priority = _non_negative_int(row, "priority", row_number)
    task_type = TestingTask if status == "review" else DevelopmentTask
    try:
        return task_type(name, assignee, hours, status, priority)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: {error}") from error


def _required_text(row: dict[str, str | None], field: str, row_number: int) -> str:
    value = row.get(field)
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
