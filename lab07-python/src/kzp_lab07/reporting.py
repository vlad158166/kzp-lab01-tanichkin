"""Established Lab 06 text report over the immutable Lab 07 summary."""

from __future__ import annotations

from pathlib import Path

from .errors import DataError
from .models import ReportSummary


def format_report(summary: ReportSummary) -> str:
    """Keep the externally visible Lab 06 report exactly compatible."""
    lines = [
        "Результати обробки проєктних задач",
        "",
        f"Кількість незавершених задач: {summary.count}",
        f"Унікальні виконавці: {', '.join(sorted(summary.assignees)) or 'немає'}",
        f"Сумарні години: {summary.total_hours:.2f}",
        "",
        "Години за виконавцями:",
    ]
    lines.extend(f"{assignee}: {hours:.2f}" for assignee, hours in summary.hours_by_assignee)
    if not summary.hours_by_assignee:
        lines.append("немає")
    lines.extend(["", "Задачі найвищого пріоритету:"])
    lines.extend(
        f"- {task.name} ({task.assignee}), пріоритет {task.priority}"
        for task in summary.highest_priority_tasks
    )
    if not summary.highest_priority_tasks:
        lines.append("немає")
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Create parent paths and write the report with UTF-8 and LF newlines."""
    try:
        path.parent.mkdir(parents=True, exist_ok=True)
        with path.open("w", encoding="utf-8", newline="\n") as target:
            target.write(text)
    except OSError as error:
        raise DataError(f"Не вдалося записати звіт: {path}") from error
