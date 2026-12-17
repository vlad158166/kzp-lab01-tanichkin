"""Pure analysis over the stable PriorityScored protocol, not concrete classes."""

from __future__ import annotations

from collections.abc import Iterable

from .models import PriorityScored, ReportSummary


def unfinished_tasks(tasks: Iterable[PriorityScored]) -> list[PriorityScored]:
    """Return unfinished tasks in input order through object behavior."""
    return [task for task in tasks if task.is_unfinished()]


def unique_assignees(tasks: Iterable[PriorityScored]) -> frozenset[str]:
    """Return unique assignees without checking a concrete subtype."""
    return frozenset(task.assignee for task in tasks)


def hours_by_assignee(tasks: Iterable[PriorityScored]) -> tuple[tuple[str, float], ...]:
    """Return deterministic assignee workloads as an immutable sequence."""
    materialized = list(tasks)
    return tuple(
        (assignee, sum(task.hours for task in materialized if task.assignee == assignee))
        for assignee in sorted(unique_assignees(materialized))
    )


def total_hours(tasks: Iterable[PriorityScored]) -> float:
    """Return total workload in hours."""
    return sum(task.hours for task in tasks)


def highest_priority_tasks(tasks: Iterable[PriorityScored]) -> tuple[PriorityScored, ...]:
    """Keep the established report rule: greatest raw priority, input order."""
    materialized = list(tasks)
    if not materialized:
        return ()
    maximum = max(task.priority for task in materialized)
    return tuple(task for task in materialized if task.priority == maximum)


def ordered_by_priority_score(tasks: Iterable[PriorityScored]) -> list[PriorityScored]:
    """Use the common polymorphic operation with no subtype inspection."""
    return sorted(tasks, key=lambda task: (-task.priority_score(), task.name.casefold()))


def summarize(tasks: Iterable[PriorityScored]) -> ReportSummary:
    """Build an immutable summary while retaining the Lab 06 external metrics."""
    selected = unfinished_tasks(tasks)
    workloads = hours_by_assignee(selected)
    return ReportSummary(
        count=len(selected),
        assignees=unique_assignees(selected),
        hours_by_assignee=workloads,
        total_hours=total_hours(selected),
        highest_priority_tasks=highest_priority_tasks(selected),
        workload_by_assignee=workloads,
    )
