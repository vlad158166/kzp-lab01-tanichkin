"""Behavior tests for the Lab 07 object model."""

import dataclasses
import math

import pytest

from kzp_lab07.models import DevelopmentTask, ReportSummary, TestingTask


def test_hours_property_accepts_zero_and_updates_value() -> None:
    task = DevelopmentTask("Plan", "Alice", 0, "done", 1)
    task.hours = 2.5
    assert task.hours == 2.5


@pytest.mark.parametrize("value", [-1, True, "2", math.nan])
def test_hours_property_rejects_invalid_values(value: object) -> None:
    task = DevelopmentTask("Plan", "Alice", 1, "done", 1)
    with pytest.raises(ValueError, match="hours"):
        task.hours = value  # type: ignore[assignment]


def test_special_methods_compare_same_subtype_only() -> None:
    first = DevelopmentTask("Plan", "Alice", 1, "done", 2)
    assert first == DevelopmentTask("Plan", "Alice", 1, "done", 2)
    assert first != TestingTask("Plan", "Alice", 1, "done", 2)
    assert str(first) == "Plan (Alice), пріоритет 2"
    assert "DevelopmentTask" in repr(first)


def test_subtypes_have_distinct_priority_scores() -> None:
    development = DevelopmentTask("Build", "Alice", 8, "in_progress", 4)
    testing = TestingTask("Review", "Alice", 8, "review", 4)
    assert development.priority_score() == 5.0
    assert testing.priority_score() == 5.0
    testing.hours = 16
    assert testing.priority_score() == 5.0


def test_frozen_summary_cannot_be_changed() -> None:
    summary = ReportSummary(0, frozenset(), (), 0.0, (), ())
    assert summary == ReportSummary(0, frozenset(), (), 0.0, (), ())
    with pytest.raises(dataclasses.FrozenInstanceError):
        summary.count = 1  # type: ignore[misc]
