"""Regression tests for the established report text."""

from pathlib import Path

from kzp_lab07.analysis import summarize
from kzp_lab07.loader import load_records
from kzp_lab07.models import DevelopmentTask, TestingTask
from kzp_lab07.reporting import format_report, write_report


def test_report_text_is_compatible_with_lab06_result() -> None:
    summary = summarize(
        [
            DevelopmentTask("Інтеграція, API", "Ігор", 8.5, "in_progress", 5),
            TestingTask("Тестування", "Олена", 3, "review", 4),
            DevelopmentTask("Документація", "Марія", 0, "blocked", 2),
            DevelopmentTask("Реліз", "Ігор", 2.5, "in_progress", 5),
        ]
    )
    assert format_report(summary) == (
        "Результати обробки проєктних задач\n\n"
        "Кількість незавершених задач: 4\n"
        "Унікальні виконавці: Ігор, Марія, Олена\n"
        "Сумарні години: 14.00\n\n"
        "Години за виконавцями:\nІгор: 11.00\nМарія: 0.00\nОлена: 3.00\n\n"
        "Задачі найвищого пріоритету:\n- Інтеграція, API (Ігор), пріоритет 5\n"
        "- Реліз (Ігор), пріоритет 5\n"
    )


def test_real_csv_keeps_the_established_lab06_report_text() -> None:
    project_root = Path(__file__).parents[1]
    summary = summarize(load_records(project_root / "data" / "input.csv"))
    expected_path = project_root / "data" / "lab06-reference-report.txt"
    assert format_report(summary) == expected_path.read_text(encoding="utf-8")


def test_write_report_creates_utf8_parent(tmp_path: Path) -> None:
    target = tmp_path / "nested" / "report.txt"
    write_report(target, "Готово\n")
    assert target.read_text(encoding="utf-8") == "Готово\n"
