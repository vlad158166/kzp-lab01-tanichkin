"""Focused behavior tests for variant-22 analysis functions."""

from copy import deepcopy

import pytest

from kzp_lab06.analysis import (
    highest_priority_tasks,
    hours_by_assignee,
    summarize,
    total_hours,
    unfinished_tasks,
    unique_assignees,
)
from kzp_lab06.types import ProjectTaskRecord


@pytest.fixture
def records() -> list[ProjectTaskRecord]:
    """Provide six records with duplicate assignees and tied maximum priority."""
    return [
        {
            "name": "Planning",
            "assignee": "Alice",
            "hours": 4.0,
            "status": "done",
            "priority": 3,
        },
        {
            "name": "Integration, API",
            "assignee": "Bob",
            "hours": 8.5,
            "status": "in_progress",
            "priority": 5,
        },
        {
            "name": "Testing",
            "assignee": "Alice",
            "hours": 3.0,
            "status": "review",
            "priority": 4,
        },
        {
            "name": "Documentation",
            "assignee": "Cara",
            "hours": 0.0,
            "status": "blocked",
            "priority": 2,
        },
        {
            "name": "Release",
            "assignee": "Bob",
            "hours": 2.5,
            "status": "IN_PROGRESS",
            "priority": 5,
        },
        {
            "name": "Retrospective",
            "assignee": "Danylo",
            "hours": 1.0,
            "status": "done",
            "priority": 1,
        },
    ]


def test_variant_selection_and_aggregate_collections(records: list[ProjectTaskRecord]) -> None:
    selected = unfinished_tasks(records)

    assert [record["name"] for record in selected] == [
        "Integration, API",
        "Testing",
        "Documentation",
        "Release",
    ]
    assert unique_assignees(selected) == {"Alice", "Bob", "Cara"}
    assert hours_by_assignee(selected) == {"Alice": 3.0, "Bob": 11.0, "Cara": 0.0}
    assert total_hours(selected) == 14.0


def test_highest_priority_tasks_keep_input_order(records: list[ProjectTaskRecord]) -> None:
    assert [record["name"] for record in highest_priority_tasks(unfinished_tasks(records))] == [
        "Integration, API",
        "Release",
    ]


def test_summary_accepts_default_args_and_keyword_labels(
    records: list[ProjectTaskRecord],
) -> None:
    summary = summarize(
        records,
        "hours",
        "priority",
        hours="Години",
        priority="Сума пріоритетів",
    )

    assert summary["count"] == 4
    assert summary["Години"] == 14.0
    assert summary["Сума пріоритетів"] == 16.0
    assert summary["hours_by_assignee"] == {"Alice": 3.0, "Bob": 11.0, "Cara": 0.0}


def test_empty_selection_has_defined_zero_metrics(records: list[ProjectTaskRecord]) -> None:
    summary = summarize(records, "hours", excluded_status="in_progress")

    assert summary["count"] == 4
    assert summary["hours"] == 8.0

    empty_summary = summarize(
        [{**record, "status": "done"} for record in records],
        "hours",
        "priority",
    )
    assert empty_summary["count"] == 0
    assert empty_summary["hours"] == 0.0
    assert empty_summary["priority"] == 0.0
    assert empty_summary["hours_by_assignee"] == {}
    assert empty_summary["highest_priority_tasks"] == []


def test_unknown_metric_is_rejected(records: list[ProjectTaskRecord]) -> None:
    with pytest.raises(ValueError, match="Невідома метрика: cost"):
        summarize(records, "cost")


def test_analysis_does_not_mutate_input(records: list[ProjectTaskRecord]) -> None:
    original = deepcopy(records)

    summarize(records, "hours")

    assert records == original
