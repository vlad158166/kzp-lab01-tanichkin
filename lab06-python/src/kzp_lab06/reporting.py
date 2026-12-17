"""Deterministic text-report formatting and UTF-8 file output."""

from __future__ import annotations

from collections.abc import Mapping
from pathlib import Path
from typing import cast

from .errors import DataError
from .types import ProjectTaskRecord


def format_report(summary: Mapping[str, object]) -> str:
    """Format the selected variant-22 task summary as stable Ukrainian text."""
    hours_by_assignee = cast(dict[str, float], summary["hours_by_assignee"])
    highest_priority_tasks = cast(list[ProjectTaskRecord], summary["highest_priority_tasks"])
    assignees = cast(set[str], summary["assignees"])
    count = cast(int, summary["count"])
    total = cast(float, summary["total_hours"])

    lines = [
        "Результати обробки проєктних задач",
        "",
        f"Кількість незавершених задач: {count}",
        f"Унікальні виконавці: {', '.join(sorted(assignees)) or 'немає'}",
        f"Сумарні години: {total:.2f}",
        "",
        "Години за виконавцями:",
    ]
    lines.extend(
        f"{assignee}: {hours_by_assignee[assignee]:.2f}" for assignee in sorted(hours_by_assignee)
    )
    if not hours_by_assignee:
        lines.append("немає")

    lines.extend(["", "Задачі найвищого пріоритету:"])
    lines.extend(
        f"- {record['name']} ({record['assignee']}), пріоритет {record['priority']}"
        for record in highest_priority_tasks
    )
    if not highest_priority_tasks:
        lines.append("немає")
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Create the parent directory and write a UTF-8 report with LF newlines.

    Raises:
        DataError: If the report cannot be created or written.
    """
    try:
        path.parent.mkdir(parents=True, exist_ok=True)
        with path.open("w", encoding="utf-8", newline="\n") as target:
            target.write(text)
    except OSError as error:
        raise DataError(f"Не вдалося записати звіт: {path}") from error
