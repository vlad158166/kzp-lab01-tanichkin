"""Behavior tests for text report formatting and writing."""

from pathlib import Path

from kzp_lab06.reporting import format_report, write_report


def test_format_report_sorts_assignees_and_formats_numbers() -> None:
    summary = {
        "count": 2,
        "assignees": {"Bob", "Alice"},
        "hours_by_assignee": {"Bob": 11.0, "Alice": 3.0},
        "total_hours": 14.0,
        "highest_priority_tasks": [
            {
                "name": "Integration, API",
                "assignee": "Bob",
                "hours": 8.5,
                "status": "in_progress",
                "priority": 5,
            }
        ],
    }

    assert format_report(summary) == (
        "Результати обробки проєктних задач\n"
        "\n"
        "Кількість незавершених задач: 2\n"
        "Унікальні виконавці: Alice, Bob\n"
        "Сумарні години: 14.00\n"
        "\n"
        "Години за виконавцями:\n"
        "Alice: 3.00\n"
        "Bob: 11.00\n"
        "\n"
        "Задачі найвищого пріоритету:\n"
        "- Integration, API (Bob), пріоритет 5\n"
    )


def test_format_report_defines_empty_result() -> None:
    assert "Унікальні виконавці: немає" in format_report(
        {
            "count": 0,
            "assignees": set(),
            "hours_by_assignee": {},
            "total_hours": 0.0,
            "highest_priority_tasks": [],
        }
    )


def test_write_report_creates_parent_and_preserves_utf8(tmp_path: Path) -> None:
    output = tmp_path / "nested" / "summary.txt"

    write_report(output, "Готово\n")

    assert output.read_text(encoding="utf-8") == "Готово\n"
