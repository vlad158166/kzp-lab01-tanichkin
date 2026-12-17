"""Typed dictionary contracts used by the Lab 06 modules."""

from typing import TypedDict


class ProjectTaskRecord(TypedDict):
    """One normalized variant-22 project-task record."""

    name: str
    assignee: str
    hours: float
    status: str
    priority: int
