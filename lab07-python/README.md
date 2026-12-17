# КЗП — лабораторна робота №7

## Об’єктно-орієнтована обробка даних у Python

Варіант 22 — «Проєктні задачі». Lab 07 продовжує Python-етап Lab 06, але
зберігає незмінними CSV-схему та зовнішній текстовий звіт.

## Модель

- `ProjectTask` — базова сутність із валідацією та властивістю `hours`;
- `DevelopmentTask` і `TestingTask` — підтипи з різною `priority_score()`;
- `ReportSummary` — незмінний `@dataclass(frozen=True)`;
- `PriorityScored` — Protocol для аналізу без `isinstance`.

CSV як і раніше має точний заголовок:

~~~text
name,assignee,hours,status,priority
~~~

Щоб не змінювати схему, правило створення підтипів є детермінованим:
`status=review` створює `TestingTask`; решта status створюють `DevelopmentTask`.

Файл `data/lab06-reference-report.txt` є контрольним еталоном незмінного
зовнішнього звіту для `data/input.csv`. Регресійний тест порівнює з ним результат
нової об'єктної реалізації буквально, включно з українським текстом і порядком рядків.

## Запуск

Windows PowerShell:

~~~powershell
cd lab07-python
py -3.11 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -e ".[dev]"
python -m pytest
ruff check .
ruff format --check .
python -m kzp_lab07.cli data\input.csv reports\summary.txt
~~~

macOS / Ubuntu:

~~~bash
cd lab07-python
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -e ".[dev]"
python -m pytest
ruff check .
ruff format --check .
python -m kzp_lab07.cli data/input.csv reports/summary.txt
~~~

Успіх має код завершення `0`; очікувана помилка CSV або файлу — `2`.
