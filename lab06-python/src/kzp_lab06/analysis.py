"""Pure variant-22 computations over normalized project-task dictionaries."""

from __future__ import annotations

from collections.abc import Iterable

from .types import ProjectTaskRecord

NUMERIC_METRICS = {"hours", "priority"}


def unfinished_tasks(records: Iterable[ProjectTaskRecord]) -> list[ProjectTaskRecord]:
    """Return tasks whose normalized status differs from done in input order."""
    return [record for record in records if record["status"].casefold() != "done"]


def unique_assignees(records: Iterable[ProjectTaskRecord]) -> set[str]:
    """Return the unique assignee names without imposing a display order."""
    return {record["assignee"] for record in records}


def hours_by_assignee(records: Iterable[ProjectTaskRecord]) -> dict[str, float]:
    """Aggregate hours by assignee with deterministic alphabetically sorted keys."""
    materialized = list(records)
    assignees = sorted(unique_assignees(materialized))
    return {
        assignee: sum(record["hours"] for record in materialized if record["assignee"] == assignee)
        for assignee in assignees
    }


def total_hours(records: Iterable[ProjectTaskRecord]) -> float:
    """Return the total estimate in hours."""
    return sum(record["hours"] for record in records)


def highest_priority_tasks(records: Iterable[ProjectTaskRecord]) -> list[ProjectTaskRecord]:
    """Return every task with the greatest priority, preserving input order."""
    materialized = list(records)
    if not materialized:
        return []
    highest_priority = max(record["priority"] for record in materialized)
    return [record for record in materialized if record["priority"] == highest_priority]


def summarize(
    records: Iterable[ProjectTaskRecord],
    *metrics: str,
    excluded_status: str = "done",
    **labels: str,
) -> dict[str, object]:
    """Build the deterministic variant-22 summary for selected tasks.

    Args:
        records: Normalized project-task records.
        *metrics: Numeric field names to sum; allowed values are hours and priority.
        excluded_status: Status excluded from selection; defaults to done.
        **labels: Optional output names for the requested metrics.

    Raises:
        ValueError: If one requested metric is not supported.
    """
    unknown_metrics = set(metrics) - NUMERIC_METRICS
    if unknown_metrics:
        raise ValueError(f"Невідома метрика: {sorted(unknown_metrics)[0]}")

    selected = [
        record for record in records if record["status"].casefold() != excluded_status.casefold()
    ]
    result: dict[str, object] = {
        "count": len(selected),
        "assignees": unique_assignees(selected),
        "hours_by_assignee": hours_by_assignee(selected),
        "total_hours": total_hours(selected),
        "highest_priority_tasks": highest_priority_tasks(selected),
    }
    for metric in metrics:
        result[labels.get(metric, metric)] = sum(float(record[metric]) for record in selected)
    return result
