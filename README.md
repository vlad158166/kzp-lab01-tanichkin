# Кросплатформні засоби програмування — лабораторна робота №4

## «ПОТОКОВА ОБРОБКА ДАНИХ У JAVA-ПРОЄКТІ»

Варіант 22 — «Проєктні задачі». Lab 04 продовжує той самий Java 21 Maven-проєкт і
публічний репозиторій після Lab 03. Предметна модель, CSV і встановлений зовнішній звіт
не змінюються; циклові числові обчислення замінено декларативними Stream API-запитами.

## Модель і сумісність

`ProjectTask` є abstract immutable базовим класом, а `DevelopmentTask` і `TestingTask`
— concrete subtype. `TaskKind` задає фіксовану категорію. CSV підтримує legacy five-field
format і six-field format з explicit `taskKind`:

```text
title;assignee;estimateHours;priority;done
title;assignee;estimateHours;priority;done;taskKind
```

Для контрольного `data/input.csv` зовнішній звіт і надалі має 5 коректних записів,
27.50 годин, середній базовий пріоритет 3.00 та 3 виконані задачі.

## Stream API-запити Lab 04

`ProjectTaskStreamQueries` містить чисті запити до `List<ProjectTask>`; вони не форматують
консольний текст і не змінюють вхідну колекцію.

| Метод | Stream API | Результат |
|---|---|---|
| `unfinishedTasks` | `filter` | невиконані задачі |
| `taskTitles` | `map` | назви задач у порядку входу |
| `estimateHoursByAssignee` | `groupingBy` + `summingDouble` | години за виконавцем |
| `estimateHoursStatistics` | `summarizingDouble` | count, sum, min, max, average годин |
| `topTasksByPriorityAndEstimate` | `sorted` + `limit` | top-N: пріоритет ↓, години ↑ за рівного пріоритету |
| `findFirstByTitle` | `filter` + `findFirst` | `Optional<ProjectTask>` |

Від'ємний `limit` відхиляється, `limit(0)` повертає порожній список, а завеликий limit
повертає всі доступні задачі. Якщо назву не знайдено, пошук повертає `Optional.empty()`.

## Потік даних

```text
UTF-8 CSV → ProjectTask.fromCsv → List<ProjectTask>
        → Stream API query / standard metrics → formatter → console + UTF-8 file
```

`ProjectFileReader` відповідає за I/O і row-level errors, `ProjectTask.fromCsv` — за
CSV-to-model, `ProjectTaskStreamQueries` та `ProjectMetricsCalculator` — за чисті
обчислення, а `ProjectReportFormatter` — за established external report.

## Збірка і запуск

Потрібна Java 21. Maven Wrapper завантажує потрібний Maven автоматично.

Windows PowerShell:

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
.\mvnw.cmd package
java -jar .\target\kzp-lab01-tanichkin-1.0.0.jar
```

macOS / Ubuntu:

```bash
./mvnw test
./mvnw verify
./mvnw package
java -jar target/kzp-lab01-tanichkin-1.0.0.jar
```

## Перевірки

JUnit покриває п'ять Stream API-запитів, Optional-пошук, порожній вхід, duplicate title,
граничні значення limit, second comparator criterion і відсутність мутації source list.
Попередні Lab 01–03 regression tests залишаються в наборі. `verify` запускає SpotBugs,
а `package` створює executable shaded JAR.

Фактичні локальні та GitHub Actions результати додаються до документації тільки після
реальних запусків. AI usage disclosure збережено у `ai/LAB_04_AI_USAGE.md`.
