# Кросплатформні засоби програмування — лабораторна робота №6

## Обробка даних засобами Python

Варіант 22 — «Проєктні задачі». Реалізація Lab 06 є окремим Python-проєктом у теці
[lab06-python](lab06-python/). Java-код попередніх лабораторних не змінюється.

## Вміст Lab 06

~~~text
lab06-python/
├── data/                 демонстраційні та помилкові CSV-файли
├── src/kzp_lab06/        loader, analysis, reporting, errors, cli, types
├── tests/                pytest-тести
├── pyproject.toml        метадані пакета та інструменти розробки
└── README.md             інструкція запуску саме Python-проєкту
~~~

Вхідний CSV має точний заголовок:

~~~text
name,assignee,hours,status,priority
~~~

Порожній файл з одним заголовком є коректним і дає порожній звіт. Для кожного рядка
перевіряються обов’язкові текстові поля, невід’ємні `hours`, невід’ємний цілий
`priority`; помилка містить номер рядка та назву поля.

## Обробка даних

Для варіанта 22 обираються незавершені задачі (`status != "done"`). Програма:

- зберігає CSV-записи як `TypedDict`;
- використовує список задач, множину виконавців і словник годин за виконавцями;
- рахує сумарні години та виводить усі задачі з максимальним пріоритетом;
- формує UTF-8 текстовий звіт.

У модулі `analysis.py` застосовано функцію з параметром за замовчуванням,
`*metrics` і `**labels`; дві операції побудови виконані через comprehensions.

## Локальний запуск

Потрібен Python 3.11 або новіший. Windows PowerShell:

~~~powershell
cd lab06-python
py -3.11 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
python -m pip install -e ".[dev]"
pytest
ruff check .
ruff format --check .
python -m kzp_lab06.cli data\input.csv reports\summary.txt
~~~

macOS / Ubuntu:

~~~bash
cd lab06-python
python3 -m venv .venv
source .venv/bin/activate
python -m pip install --upgrade pip
python -m pip install -e ".[dev]"
pytest
ruff check .
ruff format --check .
python -m kzp_lab06.cli data/input.csv reports/summary.txt
~~~

Код завершення `0` означає успіх, а `2` — очікувану помилку вхідних даних або запису
звіту. Приклад помилкового входу: `data/invalid.csv`.

## Wheel

~~~bash
cd lab06-python
python -m build --wheel
python -m venv .venv-wheel
# активуйте .venv-wheel і встановіть створений файл dist/*.whl
python -m pip install --no-deps dist/kzp_lab06_tanichkin-1.0.0-py3-none-any.whl
kzp-lab06 data/input.csv reports/installed-summary.txt
~~~

Конфігурація GitHub Actions у `.github/workflows/python-lab06.yml` запускає pytest,
Ruff, створення wheel і CLI-перевірку на Ubuntu, Windows та macOS. Фактичні результати
CI фіксуються лише після реального запуску workflow.

Повний опис виконання: [REPORT.md](REPORT.md). Відомості про допомогу ШІ:
[ai/LAB_06_AI_USAGE.md](ai/LAB_06_AI_USAGE.md).
