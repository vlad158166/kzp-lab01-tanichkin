"""End-to-end CLI behavior tests."""

from pathlib import Path

from kzp_lab07.cli import main


def test_cli_success_and_data_error(tmp_path: Path, capsys) -> None:
    good = tmp_path / "good.csv"
    good.write_text(
        "name,assignee,hours,status,priority\nOpen,Alice,2,review,3\n", encoding="utf-8"
    )
    output = tmp_path / "out" / "report.txt"
    assert main([str(good), str(output)]) == 0
    assert output.exists()
    bad = tmp_path / "bad.csv"
    bad.write_text("name,assignee,hours,status,priority\nBad,Alice,no,review,3\n", encoding="utf-8")
    assert main([str(bad), str(tmp_path / "bad.txt")]) == 2
    assert "Помилка даних" in capsys.readouterr().err
