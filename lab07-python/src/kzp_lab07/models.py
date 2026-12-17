"""Object model and shared protocol for variant-22 project tasks."""

from __future__ import annotations

from dataclasses import dataclass
import math
from typing import Protocol


class PriorityScored(Protocol):
    """The stable behavior required by object-oriented analysis."""

    name: str
    assignee: str
    hours: float
    status: str
    priority: int

    def is_unfinished(self) -> bool:
        """Return whether the task belongs to the unfinished selection."""

    def priority_score(self) -> float:
        """Return a subtype-specific priority score."""


class ProjectTask:
    """Base task with validated state and a mutable hours property."""

    def __init__(self, name: str, assignee: str, hours: float, status: str, priority: int) -> None:
        self.name = self._text(name, "name")
        self.assignee = self._text(assignee, "assignee")
        self.status = self._text(status, "status").casefold()
        self.priority = self._priority(priority)
        self.hours = hours

    @property
    def hours(self) -> float:
        """Return the non-negative estimated workload in hours."""
        return self._hours

    @hours.setter
    def hours(self, value: float) -> None:
        """Set a finite non-negative workload without recursive assignment."""
        if (
            not isinstance(value, int | float)
            or isinstance(value, bool)
            or not math.isfinite(value)
            or value < 0
        ):
            raise ValueError("hours має бути невід'ємним числом")
        self._hours = float(value)

    @staticmethod
    def _text(value: str, field: str) -> str:
        if not isinstance(value, str) or not value.strip():
            raise ValueError(f"поле {field} порожнє")
        return value.strip()

    @staticmethod
    def _priority(value: int) -> int:
        if not isinstance(value, int) or isinstance(value, bool) or value < 0:
            raise ValueError("priority має бути невід'ємним цілим числом")
        return value

    def is_unfinished(self) -> bool:
        """Return whether status differs from the established done value."""
        return self.status != "done"

    def priority_score(self) -> float:
        """Declare the operation implemented by concrete task categories."""
        raise NotImplementedError

    def sort_key(self) -> tuple[float, str, str]:
        """Return a deterministic descending-score key for optional ordering."""
        return (-self.priority_score(), self.name.casefold(), self.assignee.casefold())

    def __str__(self) -> str:
        return f"{self.name} ({self.assignee}), пріоритет {self.priority}"

    def __repr__(self) -> str:
        return (
            f"{type(self).__name__}(name={self.name!r}, assignee={self.assignee!r}, "
            f"hours={self.hours!r}, status={self.status!r}, priority={self.priority!r})"
        )

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, ProjectTask):
            return NotImplemented
        return type(self) is type(other) and self._identity() == other._identity()

    def _identity(self) -> tuple[str, str, float, str, int]:
        return (self.name, self.assignee, self.hours, self.status, self.priority)


class DevelopmentTask(ProjectTask):
    """A development task whose score includes estimated implementation effort."""

    def priority_score(self) -> float:
        return float(self.priority) + self.hours / 8.0


class TestingTask(ProjectTask):
    """A testing task with a bonus while it is still awaiting completion."""

    __test__ = False

    def priority_score(self) -> float:
        return float(self.priority) + (1.0 if self.is_unfinished() else 0.0)


@dataclass(frozen=True)
class ReportSummary:
    """Immutable deterministic value returned by analysis and passed to reporting."""

    count: int
    assignees: frozenset[str]
    hours_by_assignee: tuple[tuple[str, float], ...]
    total_hours: float
    highest_priority_tasks: tuple[PriorityScored, ...]
    workload_by_assignee: tuple[tuple[str, float], ...]
