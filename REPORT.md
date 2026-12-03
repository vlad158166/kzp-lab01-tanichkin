# Звіт до лабораторної роботи №3

## 1. Тема, мета й варіант

Я виконав лабораторну роботу №3 з дисципліни «Кросплатформні засоби програмування» на тему
«СПАДКУВАННЯ, ІНТЕРФЕЙСИ Й ПОЛІМОРФІЗМ У JAVA-ПРОЄКТІ». Мій варіант — 22, предметна область —
«Проєктні задачі». Роботу виконав Танічкін В. О., група КІ-304; викладач — Грицько Т. Л.

Метою було розширити класову модель Lab 02: винести спільний immutable стан до abstract
базового типу, створити concrete підтипи з різною поведінкою, додати enum, використати
поліморфну колекцію, реалізувати `equals`/`hashCode` і не порушити зовнішній контракт
попередньої програми.

## 2. Рішення предметної моделі

Я обрав abstract class, а не interface, тому що обидва різновиди задач мають однакові поля,
валідацію і готові getters. `ProjectTask` містить `title`, `assignee`, `estimateHours`,
`priority`, `done`. Спільна static validation виконується до `super(...)`, а protected
constructor лише записує вже перевірений immutable стан. Це усуває частково ініціалізований
base object, не дублюючи інваріанти між subtype.

```text
ProjectTask (abstract)
 ├─ DevelopmentTask
 └─ TestingTask

TaskKind: DEVELOPMENT, TESTING
```

`DevelopmentTask` і `TestingTask` є різновидами однієї предметної сутності, тому їх можна
зберігати в `List<ProjectTask>`. Вони реалізують спільні abstract методи `getTaskKind()` і
`calculatePriorityScore()` через `@Override`.

| Підтип | Категорія | Оцінка пріоритету |
|---|---|---|
| `DevelopmentTask` | `DEVELOPMENT` | `priority + estimateHours / 8.0` |
| `TestingTask` | `TESTING` | `priority + 1.0`, тільки якщо `done == false` |

Я залишив `getPriority()` незмінним. Встановлений текстовий звіт обчислює середній саме
базовий пріоритет, а новий score існує для демонстрації поліморфізму й не змінює чотири
показники Lab 02.

## 3. CSV і сумісність

Для збереження сумісності я підтримав два формати:

```text
title;assignee;estimateHours;priority;done
title;assignee;estimateHours;priority;done;taskKind
```

П'ятипольовий legacy-рядок однозначно створює `DevelopmentTask`. Шестипольовий рядок
має явний `taskKind`: `DEVELOPMENT` або `TESTING`, без урахування регістру після `trim()`.
Невідомий category або неправильна кількість полів дає зрозумілу row-level помилку; valid
рядки продовжують оброблятися.

Перетворення CSV виконує тільки `ProjectTask.fromCsv`. У ньому умовний вибір допустимий,
бо це factory, що створює subtype за явним значенням input. Metrics і formatter не мають
перевірок конкретного класу та працюють через спільний тип.

## 4. Поліморфізм і обробка

Потік програми має вигляд:

```text
CSV → ProjectTask.fromCsv → List<ProjectTask>
    → ProjectMetricsCalculator → ProjectReportFormatter → console / UTF-8 file
```

`ProjectMetricsCalculator.averagePriorityScore(List<ProjectTask>)` викликає
`task.calculatePriorityScore()` у циклі. Java автоматично обирає override фактичного
підтипу. У коді calculator і formatter немає `instanceof` або `switch` за підтипами.

`ProjectFileReader` залишається відповідальним тільки за UTF-8 I/O і row-level errors,
`ProjectReportFormatter` — тільки за стабільний текст звіту, `ProjectReportWriter` — тільки
за збереження готового рядка у файл.

## 5. Рівність і HashSet

Я визначив логічну рівність за concrete subtype та всіма immutable доменними полями. В
`equals` використано `getClass()`, тому `DevelopmentTask` і `TestingTask` не стають рівними
лише через однакові спільні поля. `hashCode` містить ті самі складові. Методи зроблено
`final`, оскільки поточні підтипи не додають власного стану до identity.

JUnit-тест створює два однакові `DevelopmentTask`, додає їх до `HashSet` і перевіряє, що
множина містить один елемент. Окремо перевірено нерівність різних subtype та об'єктів із
відмінним immutable полем.

## 6. Регресійна сумісність Lab 02

Я не змінював `data/input.csv`. Direct execution після повної компіляції показало для нього:

```text
Кількість коректних записів: 5
Сумарна оцінка годин: 27.50
Середній пріоритет: 3.00
Кількість виконаних задач: 3
Кількість помилкових записів: 6
```

Для legacy рядка з менш ніж п'ятьма полями я зберіг попередню причину «очікується 5 полів».
Для рядка з більш ніж шістьма полями використовується нова причина «очікується 5 або 6 полів».
Отже, контрольний зовнішній звіт Lab 02, чотири метрики, UTF-8, continuation behavior та
default paths збережені, а новий six-field формат не змінює legacy regression output.

Я також додав `data/lab03-demo.csv` з `DEVELOPMENT`, `TESTING`, legacy рядком і двома
помилками. Його реальний direct run дав 3 коректні записи, 14.00 годин, середній базовий
пріоритет 2.67, одну виконану задачу й дві помилки.

## 7. Тести та валідація

Нові JUnit tests покривають:

1. enum та його labels;
2. abstract base validation через concrete subtype;
3. обидві формули `calculatePriorityScore()`;
4. dispatch у `List<ProjectTask>`;
5. legacy 5-field CSV і explicit 6-field CSV;
6. blank/invalid `taskKind`, сім полів і row-level continuation;
7. average polymorphic score та empty list;
8. equals/hashCode і `HashSet`.

У Codex Cloud Maven Central раніше не резолвився, але на реальному Windows ПК виконано
`mvnw.cmd clean test`: 64 tests, 0 failures, 0 errors. Також `mvnw.cmd package` створив
executable JAR, а реальний demo run підтвердив 3 valid та 2 row-level errors. Перший
`verify` спочатку знайшов один справжній SpotBugs `CT_CONSTRUCTOR_THROW`; після source
refactor повторний Windows `verify` завершився `BUILD SUCCESS` із `BugInstance size is 0` та
`Error size is 0`. Деталі й оригінальні S01/S02 наведено в `EXECUTION_EVIDENCE.md`.

## 8. Інфраструктура та наступний GitHub workflow

Проєкт успадковує Java 21, Maven Wrapper, JUnit 5, SpotBugs, Maven Shade і GitHub Actions
matrix для Ubuntu, Windows і macOS. Очікувані команди:

```text
mvnw.cmd test / ./mvnw test
mvnw.cmd verify / ./mvnw verify
mvnw.cmd package / ./mvnw package
java -jar target/kzp-lab01-tanichkin-1.0.0.jar
```

До фінального етапу ще не створені реальні Lab 03 Issues, Pull Request, CI run, artifacts
і tag. Їх не можна вигадувати: після перенесення в public repository вони мають бути
зафіксовані лише за фактичними URLs і результатами.

## 9. Використання AI

Я використав Codex як консультанта, розробника малих checkpoint-ів, валідатора та
документатора. Перед реалізацією узгодив ієрархію, legacy mapping і поліморфні правила.
AI не підміняє відповідальність студента: я маю пояснити вибір abstract class, `super(...)`,
`@Override`, enum, immutable поля, factory, `equals`/`hashCode` і кожен тест.

## 10. Висновок

Я розширив Lab 02 до ієрархії `ProjectTask` / `DevelopmentTask` / `TestingTask`, додав
`TaskKind`, поліморфну оцінку, explicit CSV category, логічну рівність і `HashSet`-перевірку.
Спільний стан і validation не дублюються, а обробка через `List<ProjectTask>` не залежить
від конкретного subtype. Водночас базові показники і зовнішній формат попереднього звіту
збережені. Для повного завершення залишаються реальні Maven/CI/GitHub докази та screenshots.
