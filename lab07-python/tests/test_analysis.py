"""Tests that analysis uses shared object behavior."""

from kzp_lab07.analysis import ordered_by_priority_score, summarize, unfinished_tasks
from kzp_lab07.models import DevelopmentTask, TestingTask


def test_summary_preserves_established_metrics() -> None:
    tasks = [
        DevelopmentTask("Done", "Alice", 4, "done", 3),
        DevelopmentTask("Build", "Bob", 8.5, "in_progress", 5),
        TestingTask("Test", "Alice", 3, "review", 4),
        DevelopmentTask("Docs", "Cara", 0, "blocked", 2),
        DevelopmentTask("Release", "Bob", 2.5, "in_progress", 5),
    ]
    summary = summarize(tasks)
    assert summary.count == 4
    assert summary.total_hours == 14.0
    assert summary.hours_by_assignee == (("Alice", 3.0), ("Bob", 11.0), ("Cara", 0.0))
    assert [task.name for task in summary.highest_priority_tasks] == ["Build", "Release"]


def test_duck_typed_analysis_does_not_require_project_task() -> None:
    class ForeignTask:
        name = "Foreign"
        assignee = "Dana"
        hours = 1.0
        status = "review"
        priority = 9

        def is_unfinished(self) -> bool:
            return True

        def priority_score(self) -> float:
            return 99.0

    assert unfinished_tasks([ForeignTask()])[0].name == "Foreign"
    assert ordered_by_priority_score([ForeignTask()])[0].priority_score() == 99.0


def test_priority_score_order_is_polymorphic() -> None:
    tasks = [
        DevelopmentTask("Build", "Alice", 16, "in_progress", 3),
        TestingTask("Test", "Bob", 1, "review", 4),
    ]
    assert [task.name for task in ordered_by_priority_score(tasks)] == ["Build", "Test"]
