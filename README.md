# Кросплатформні засоби програмування — лабораторна робота №3

## «СПАДКУВАННЯ, ІНТЕРФЕЙСИ Й ПОЛІМОРФІЗМ У JAVA-ПРОЄКТІ»

Варіант 22 — «Проєктні задачі». Проєкт продовжує Lab 02: зберігає Java 21, Maven Wrapper,
UTF-8 CSV, чотири зовнішні показники, executable JAR та кросплатформну інфраструктуру.
Внутрішня модель змінена з одного concrete класу на ієрархію.

```text
abstract ProjectTask
  ├── DevelopmentTask
  └── TestingTask

TaskKind: DEVELOPMENT | TESTING
```

## Модель і поліморфізм

`ProjectTask` зберігає спільний immutable стан: `title`, `assignee`, `estimateHours`,
`priority`, `done`. Спільна static validation виконується до `super(...)`, а protected
constructor лише записує вже перевірений immutable стан. Підтипи не дублюють поля або
validation; такий порядок також проходить перевірку SpotBugs constructor safety.

| Підтип | `TaskKind` | `calculatePriorityScore()` |
|---|---|---|
| `DevelopmentTask` | `DEVELOPMENT` | `priority + estimateHours / 8.0` |
| `TestingTask` | `TESTING` | `priority + 1.0`, лише коли задача не виконана |

`calculatePriorityScore()` є окремою поліморфною операцією. Звіт Lab 02 і надалі
розраховує середній базовий `priority`, тому його встановлені чотири показники не змінюються.
`ProjectMetricsCalculator.averagePriorityScore(...)` демонструє обробку різних підтипів через
`List<ProjectTask>` без `instanceof` або `switch` у metrics/reporting layer.

Логічна рівність визначається concrete subtype і всіма immutable доменними полями. Тому два
ідентичні `DevelopmentTask` мають однакові `equals`/`hashCode` та не дублюються в `HashSet`,
а `DevelopmentTask` і `TestingTask` з однаковими спільними полями не є рівними.

## CSV

Збережено legacy-формат Lab 02:

```text
title;assignee;estimateHours;priority;done
```

Такий рядок сумісно створює `DevelopmentTask`.

Новий явний формат містить шосте поле:

```text
title;assignee;estimateHours;priority;done;taskKind
```

`taskKind` приймає тільки `DEVELOPMENT` або `TESTING` після `trim()` без урахування регістру.
Неправильний рядок не створює частковий об'єкт: reader додає номер рядка та причину до errors,
а коректні записи продовжують оброблятися.

| Поле | Правило |
|---|---|
| `title`, `assignee` | непорожні після `trim()` |
| `estimateHours` | finite `double`, не менше за 0 |
| `priority` | `int`, не менше за 0 |
| `done` | тільки `true`/`false`, без урахування регістру |
| `taskKind` | для 6 полів: `DEVELOPMENT`/`TESTING`, без урахування регістру |

`data/input.csv` — незмінний контрольний набір Lab 02: 5 правильних і 6 неправильних рядків.
Для демонстрації двох підтипів призначено `data/lab03-demo.csv`: три валідні записи, один
неправильний `taskKind` і одне некоректне числове значення.

## Потік даних

```text
UTF-8 CSV
→ ProjectTask.fromCsv
→ DevelopmentTask / TestingTask
→ List<ProjectTask>
→ ProjectMetricsCalculator
→ ProjectReportFormatter
→ console + UTF-8 report file
```

`ProjectFileReader` відповідає лише за I/O і row-level errors; factory — за CSV-to-model;
metrics — за числа; formatter — за текст; writer — за файл. Відмінна поведінка підтипів
знаходиться в їхніх override-методах, а не в центральному розгалуженні processing/reporting.

## Збірка, тестування і запуск

Потрібна Java 21. Maven Wrapper усуває потребу в системному Maven.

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

Демонстрація Lab 03 після package:

```text
java -jar target/kzp-lab01-tanichkin-1.0.0.jar \
  --input data/lab03-demo.csv --output out/lab03-demo-report.txt
```

Команда формує для demo CSV 3 коректні записи, 14.00 годин, середній базовий пріоритет 2.67,
1 виконану задачу і 2 row-level errors. Default input зберігає reference values Lab 02:
`5`, `27.50`, `3.00`, `3`.

## Тести та quality checks

JUnit тести покривають validation, legacy та six-field parsing, обидва subtype, enum,
поліморфний score, empty list, row-level continuation, equality/hashCode та `HashSet`.
`mvnw verify` також запускає SpotBugs; `package` створює executable JAR через Maven Shade.

У Codex Cloud поточна Maven/JUnit перевірка не завершилася, оскільки DNS не резолвив
`repo.maven.apache.org`. Це не видається за PASS. Реально виконані supplementary checks
зафіксовані в `../../EXECUTION_EVIDENCE.md`: direct compilation production sources з
`-Xlint:all -Werror`, запуск default reference pipeline і запуск Lab 03 demo pipeline.

## Git/GitHub і AI

Lab 03 продовжує той самий public repository `vlad158166/kzp-lab01-tanichkin`. Реальні
Issues, PR, three-OS GitHub Actions, artifacts і tag створюються тільки на фінальному
workflow етапі; жодні номери або результати тут не вигадані.

AI був використаний як консультант і помічник з проєктування, малих implementation
checkpoints, тестів, документації та валідації. Прийняті рішення, межі та фактичні результати
наведено в `../../AI_USAGE_LOG.md`. Студент повинен уміти пояснити кожен рядок коду.
