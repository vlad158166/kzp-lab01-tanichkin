"""Tests for object creation at the CSV boundary."""

from pathlib import Path

import pytest

from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_records
from kzp_lab07.models import DevelopmentTask, TestingTask


def write_csv(tmp_path: Path, text: str) -> Path:
    path = tmp_path / "tasks.csv"
    path.write_text(text, encoding="utf-8", newline="")
    return path


def test_loader_creates_documented_subtypes(tmp_path: Path) -> None:
    source = write_csv(
        tmp_path,
        "name,assignee,hours,status,priority\nBuild,Alice,2,in_progress,3\nReview,Bob,0,review,4\n",
    )
    tasks = load_records(source)
    assert isinstance(tasks[0], DevelopmentTask)
    assert isinstance(tasks[1], TestingTask)
    assert tasks[1].hours == 0.0


def test_empty_inputs_remain_valid(tmp_path: Path) -> None:
    assert load_records(write_csv(tmp_path, "")) == []
    assert load_records(write_csv(tmp_path, "name,assignee,hours,status,priority\n")) == []


@pytest.mark.parametrize(
    "text",
    [
        "name,assignee,hours,status\nA,B,1,done\n",
        "name,assignee,hours,status,priority\nA,B,no,done,1\n",
        "name,assignee,hours,status,priority\nA,B,-1,done,1\n",
    ],
)
def test_loader_reports_invalid_rows(tmp_path: Path, text: str) -> None:
    with pytest.raises(DataError):
        load_records(write_csv(tmp_path, text))
