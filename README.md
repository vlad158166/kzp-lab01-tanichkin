# Кросплатформні засоби програмування — лабораторна робота №5

## «ПАРАМЕТРИЗОВАНЕ СХОВИЩЕ, ВИНЯТКИ Й CSV-ЕКСПОРТ У JAVA-ПРОЄКТІ»

Варіант 22 — «Проєктні задачі». Lab 05 продовжує Java 21 Maven-проєкт після Lab 04.
Попередня поліморфна модель, Stream API-запити і текстовий report сумісні; нова частина
додає типобезпечне сховище, runtime-анотації, UTF-8 CSV export/import та round-trip.

## Lab 05: persistence CSV

| Компонент | Відповідальність |
|---|---|
| `Repository<T>` | `add`, незмінний знімок `all`, пошук `find(Predicate<? super T>)` |
| `DataStorageException` | checked помилка з повідомленням і `cause` |
| `@CsvColumn` | runtime-метадані CSV-заголовка |
| `CsvExporter` / `CsvParser` | універсальний reflection export та multiline import |
| `ProjectTaskRecordStorage` | предметні UTF-8 import, header validation і round-trip |

Методичний `ProjectTaskRecord` має рівно п'ять полів: `name`, `assignee`,
`estimatedHours`, `status`, `priority`. Через детерміноване сортування Java-імен
фактичний заголовок є таким:

```text
виконавець,години,назва,пріоритет,статус
```

`status` зберігає `DONE` або `IN_PROGRESS` і відображає попереднє поле `done`.
`taskKind` не серіалізується, бо в обов'язковому п'ятиколонковому форматі для нього
немає стовпця; попередня поліморфна модель зберігається для Lab 04 Stream API.

Використайте `--export-csv <файл>`, щоб експортувати валідні задачі, імпортувати їх
назад і побачити `Round-trip: true`. Без цього параметра зовнішній звіт Lab 01–04 не
змінюється. Дані для демонстрації: `data/lab05-demo.csv`, `lab05-invalid.csv`,
`lab05-empty.csv`.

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

Експорт Lab 05 у PowerShell:

```powershell
java -jar .\target\kzp-lab01-tanichkin-1.0.0.jar `
  --input .\data\input.csv `
  --output .\out\report.txt `
  --export-csv .\out\lab05-project-tasks.csv
```

macOS / Ubuntu:

```bash
./mvnw test
./mvnw verify
./mvnw package
java -jar target/kzp-lab01-tanichkin-1.0.0.jar
```

AI usage disclosure для Lab 05: `ai/LAB_05_AI_USAGE.md`.

## Перевірки

JUnit покриває п'ять Stream API-запитів, Optional-пошук, порожній вхід, duplicate title,
граничні значення limit, second comparator criterion і відсутність мутації source list.
Попередні Lab 01–03 regression tests залишаються в наборі. `verify` запускає SpotBugs,
а `package` створює executable shaded JAR.

Фактичні локальні та GitHub Actions результати додаються до документації тільки після
реальних запусків. AI usage disclosure збережено у `ai/LAB_04_AI_USAGE.md`.
