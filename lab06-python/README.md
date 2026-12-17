# КЗП — лабораторна робота №6

## Обробка даних засобами Python

Варіант 22 — «Проєктні задачі». Це незалежний Python-пакет у межах того самого
курсового репозиторію. Поточний checkpoint реалізує перевірене UTF-8
завантаження CSV у типізовані словники.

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

Наступний checkpoint додасть аналіз варіанта 22, текстовий звіт і CLI.
