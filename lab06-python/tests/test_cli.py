"""End-to-end tests for the command-line boundary."""

from pathlib import Path

from kzp_lab06.cli import main


def write_csv(tmp_path: Path, text: str) -> Path:
    """Create a UTF-8 CSV fixture for a CLI call."""
    source = tmp_path / "tasks.csv"
    source.write_text(text, encoding="utf-8", newline="")
    return source


def test_cli_writes_report_and_returns_zero(tmp_path: Path, capsys) -> None:
    source = write_csv(
        tmp_path,
        "name,assignee,hours,status,priority\nReady,Alice,2.0,done,2\nOpen,Bob,4.5,in_progress,5\n",
    )
    output = tmp_path / "out" / "summary.txt"

    assert main([str(source), str(output)]) == 0

    assert "Звіт записано:" in capsys.readouterr().out
    text = output.read_text(encoding="utf-8")
    assert "Кількість незавершених задач: 1" in text
    assert "Сумарні години: 4.50" in text


def test_cli_returns_two_for_invalid_csv(tmp_path: Path, capsys) -> None:
    source = write_csv(
        tmp_path,
        "name,assignee,hours,status,priority\nBroken,Alice,no,in_progress,5\n",
    )
    output = tmp_path / "summary.txt"

    assert main([str(source), str(output)]) == 2

    assert "Помилка даних: Рядок 2: поле hours має бути числом" in capsys.readouterr().err
    assert not output.exists()
