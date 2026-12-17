# КЗП — лабораторна робота №6

## Обробка даних засобами Python

Варіант 22 — «Проєктні задачі». Це незалежний Python-пакет у межах того самого
курсового репозиторію. Поточні checkpoints реалізують перевірене UTF-8
завантаження CSV у типізовані словники та чистий аналіз незавершених задач.

CSV має точний заголовок:

~~~text
name,assignee,hours,status,priority
~~~

Порожній файл або файл тільки з цим заголовком повертає порожній список.
Некоректний заголовок, порожнє обов'язкове поле, неправильне число чи від'ємне
`hours`/`priority` спричиняють `DataError` із номером рядка, коли він відомий.

## Локальна перевірка

~~~bash
python -m venv .venv
# Windows: .venv\Scripts\python -m pip install -e ".[dev]"
# macOS / Ubuntu:
.venv/bin/python -m pip install -e ".[dev]"
.venv/bin/python -m pytest
.venv/bin/ruff check .
.venv/bin/ruff format --check .
~~~

## Аналіз варіанта 22

analysis.py працює лише з already normalized records і не відкриває файлів.
Він повертає:

* задачі зі status, відмінним від done;
* множину унікальних виконавців;
* детермінований словник годин за виконавцем;
* сумарні години;
* усі задачі з найбільшим пріоритетом у порядку входу.

Функція summarize має типовий параметр excluded_status="done", довільні
позиційні metrics та keyword labels для назв метрик у результаті. Невідома
метрика відхиляється через ValueError, а порожній відбір має визначені нульові
суми.

## Звіт і CLI

reporting.py формує детермінований український звіт: перелік виконавців і
словник годин мають стабільний alphabetic order, числа годин форматуються з
двома знаками після коми, а порожній результат описується словом «немає».
write_report створює батьківський каталог і записує UTF-8 файл через Path.open
та with.

CLI приймає шлях до CSV і шлях до звіту:

~~~bash
.venv/bin/python -m kzp_lab06.cli data/input.csv reports/summary.txt
~~~

Успішний запуск повертає код 0. Помилка даних або файла повертає код 2 та
пише зрозуміле повідомлення у stderr без приховування першопричини.

Checkpoint пакетування завершено; нижче наведені відтворювані команди.

## Wheel у чистому середовищі

Wheel створюється без додавання build або dist до Git:

~~~bash
.venv/bin/python -m build --wheel --outdir /tmp/lab06-wheel
python -m venv .venv-wheel
.venv-wheel/bin/python -m pip install --no-deps /tmp/lab06-wheel/kzp_lab06_tanichkin-1.0.0-py3-none-any.whl
.venv-wheel/bin/python -m kzp_lab06.cli data/input.csv /tmp/lab06-wheel/summary.txt
.venv-wheel/bin/kzp-lab06 data/input.csv /tmp/lab06-wheel/console-summary.txt
~~~

Реально перевірено wheel 1.0.0: обидва способи запуску формують однаковий
звіт; invalid.csv завершується кодом 2. GitHub Actions configuration запускає
ці перевірки на Ubuntu, Windows і macOS; її фактичні результати фіксуються лише
після запуску workflow.

Повний опис лабораторної: [../REPORT.md](../REPORT.md).
