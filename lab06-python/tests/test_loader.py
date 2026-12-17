"""Behavior tests for the Lab 06 CSV loader."""

from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records


def write_csv(tmp_path: Path, text: str) -> Path:
    """Create one UTF-8 CSV fixture."""
    path = tmp_path / "tasks.csv"
    path.write_text(text, encoding="utf-8", newline="")
    return path


def test_load_records_converts_and_normalizes_values(tmp_path: Path) -> None:
    path = write_csv(
        tmp_path,
        'name,assignee,hours,status,priority\n"Інтеграція, API", Олена ,8.5,IN_PROGRESS,5\n',
    )

    assert load_records(path) == [
        {
            "name": "Інтеграція, API",
            "assignee": "Олена",
            "hours": 8.5,
            "status": "in_progress",
            "priority": 5,
        }
    ]


@pytest.mark.parametrize(
    ("text", "message"),
    [
        ("name,assignee,hours,status\nA,B,1.0,done\n", "Некоректний заголовок CSV"),
        (
            "name,assignee,hours,status,priority\nA,B,wrong,done,1\n",
            "Рядок 2: поле hours має бути числом",
        ),
        (
            "name,assignee,hours,status,priority\nA,B,-1.0,done,1\n",
            "Рядок 2: поле hours має бути невід'ємним числом",
        ),
        (
            "name,assignee,hours,status,priority\nA,B,1.0,done,\n",
            "Рядок 2: поле priority порожнє",
        ),
    ],
)
def test_load_records_rejects_invalid_data(
    tmp_path: Path,
    text: str,
    message: str,
) -> None:
    with pytest.raises(DataError, match=message):
        load_records(write_csv(tmp_path, text))


def test_empty_document_and_header_only_document_are_valid(tmp_path: Path) -> None:
    empty = write_csv(tmp_path, "")
    assert load_records(empty) == []

    header_only = write_csv(tmp_path, "name,assignee,hours,status,priority\n")
    assert load_records(header_only) == []


def test_missing_file_preserves_os_error_as_cause(tmp_path: Path) -> None:
    with pytest.raises(DataError) as caught:
        load_records(tmp_path / "missing.csv")

    assert isinstance(caught.value.__cause__, OSError)
