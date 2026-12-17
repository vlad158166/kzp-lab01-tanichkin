# Кросплатформні засоби програмування — лабораторна робота №7

## Об'єктно-орієнтована обробка даних у Python

Варіант 22 — «Проєктні задачі». Lab 07 продовжує завершену Python-реалізацію
Lab 06 в окремій теці [lab07-python](lab07-python/). Java-код попередніх
лабораторних робіт не змінюється.

## Вміст Lab 07

~~~text
lab07-python/
├── data/                 CSV і еталон незмінного зовнішнього звіту
├── src/kzp_lab07/        models, loader, analysis, reporting, errors, cli
├── tests/                pytest-тести об'єктів, протоколу, CSV і CLI
├── pyproject.toml        метадані пакета, pytest, Ruff і wheel
└── README.md             інструкція запуску саме Python-проєкту
~~~

Вхідний CSV має точний заголовок:

~~~text
name,assignee,hours,status,priority
~~~

Порожній файл з одним заголовком є коректним і дає порожній звіт. Для кожного рядка
перевіряються обов’язкові текстові поля, невід’ємні `hours`, невід’ємний цілий
`priority`; помилка містить номер рядка та назву поля.

## Об'єктна модель

`ProjectTask` є базовим класом для задачі. Поле `hours` інкапсульовано як
властивість із setter-валідацією: дозволені лише скінченні невід'ємні числа.
`DevelopmentTask` та `TestingTask` по-різному реалізують спільну операцію
`priority_score()`. Аналіз залежить від `PriorityScored` Protocol, а не від
перевірок конкретних підтипів.

`ReportSummary` — `@dataclass(frozen=True)` з незмінними знімками колекцій.
CSV-схема та зовнішній текстовий звіт Lab 06 збережені буквально. Оскільки
формат CSV не має окремої колонки типу, правило завантаження детерміноване:
`status=review` створює `TestingTask`, усі інші status — `DevelopmentTask`.

## Перевірки

Локально підтверджено `20 passed`, `ruff check .` і `ruff format --check .`.
Регресійний тест порівнює звіт для реального `data/input.csv` з еталонним
`data/lab06-reference-report.txt`. Налаштовано matrix GitHub Actions для Ubuntu,
Windows та macOS: pytest, Ruff, два CLI-сценарії й wheel artifact. Фактичні
статуси CI, PR, artifacts та tag фіксуються тільки після появи на GitHub.

## Локальний запуск

Потрібен Python 3.11 або новіший. Windows PowerShell:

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

Код завершення `0` означає успіх, а `2` — очікувану помилку вхідних даних або запису
звіту. Приклад помилкового входу: `data/invalid.csv`.

## Wheel та CI

~~~bash
cd lab07-python
python -m build --wheel
python -m venv .venv-wheel
# активуйте .venv-wheel і встановіть створений файл dist/*.whl
python -m pip install --no-deps dist/kzp_lab07_tanichkin-1.0.0-py3-none-any.whl
kzp-lab07 data/input.csv reports/installed-summary.txt
~~~

Конфігурація GitHub Actions у `.github/workflows/python-lab07.yml` запускає pytest,
Ruff, створення wheel і CLI-перевірки на Ubuntu, Windows та macOS.

Повний опис виконання: [REPORT.md](REPORT.md). Відомості про допомогу ШІ:
[ai/LAB_07_AI_USAGE.md](ai/LAB_07_AI_USAGE.md).
