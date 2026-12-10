# Звіт до лабораторної роботи №5

## 1. Тема, мета й варіант Lab 05

Я виконую лабораторну роботу №5 на тему «ПАРАМЕТРИЗОВАНЕ СХОВИЩЕ, ВИНЯТКИ Й
CSV-ЕКСПОРТ У JAVA-ПРОЄКТІ», варіант 22 — «Проєктні задачі». Мета — додати
типобезпечне сховище, checked exception, runtime-анотацію, рефлексивний UTF-8
CSV export/import та round-trip, зберігши результати попередніх лабораторних.

## 2. Реалізація Lab 05

`Repository<T>` повертає незмінний `List.copyOf` і підтримує
`find(Predicate<? super T>)`. `DataStorageException` містить зрозуміле
повідомлення і зберігає технічний `cause`. `@CsvColumn` доступна reflection
завдяки `RUNTIME` та застосовується лише до `FIELD`.

`CsvExporter` не знає доменного класу: він збирає анотовані поля, сортує Java-
імена, екранує кому, лапку й перенос рядка та записує через `Files` у UTF-8.
`CsvParser` читає весь документ машиною станів, тому multiline поле не ділить
запис на два.

`ProjectTaskRecord` має точний п'ятиколонковий контракт методики. `done`
відображається у `TaskStatus.DONE`/`IN_PROGRESS`. `taskKind` не має стовпця у
цьому форматі, тому round-trip перевіряє рівність `ProjectTaskRecord`, а не
неправдиво відновлений поліморфний підтип.

Параметр `--export-csv <файл>` експортує валідні задачі та одразу зчитує їх
назад. Без параметра established текстовий звіт Lab 01–04 не змінюється.

## 3. Тести Lab 05

Тести покривають generics, `cause`, runtime-анотацію, reflection export,
порожній список, CSV-заголовок, multiline, invalid field count/number/enum,
file failure і round-trip із п'ятьма записами. Реальні CI результати додаються
лише після фактичного GitHub Actions run.

## 4. Успадкований контекст Lab 04

Я виконую лабораторну роботу №4 з дисципліни «Кросплатформні засоби програмування» на
тему «ПОТОКОВА ОБРОБКА ДАНИХ У JAVA-ПРОЄКТІ». Варіант 22 — «Проєктні задачі».
Мета — подати основні обчислення над `List<ProjectTask>` як декларативні Stream API
конвеєри, не змінюючи предметну модель, CSV і попередній зовнішній звіт.

## 2. Стан до і після

У Lab 03 числові агрегати обчислювалися ручними циклами. У Lab 04
`ProjectMetricsCalculator` використовує `mapToDouble`, `mapToInt`, `average` і `filter`.
Новий `ProjectTaskStreamQueries` ізолює шість named Stream API-запитів від I/O та
форматування.

| Цикл / потреба | Stream API | Результат |
|---|---|---|
| перевірка `done` | `filter` | невиконані задачі |
| отримання полів | `map` | список назв |
| ручна карта сум | `groupingBy` + `summingDouble` | години за виконавцем |
| накопичення чисел | `summarizingDouble` | статистика годин |
| ручний top-N | `Comparator`, `sorted`, `limit` | задачі за пріоритетом і годинами |
| пошук із `null` | `findFirst` | `Optional<ProjectTask>` |

## 3. П'ять запитів і Optional

Фільтр залишає `!task.isDone()`. Перетворення повертає `task.getTitle()`. Групування
підсумовує `estimateHours` за `getAssignee()` і зберігає encounter order ключів через
`LinkedHashMap`. `DoubleSummaryStatistics` містить count, sum, min, max і average годин;
для порожнього списку count і sum дорівнюють нулю, а цей випадок тестується явно.

Top-N має правило: `priority` за спаданням, `estimateHours` за зростанням у разі рівного
пріоритету. Спочатку застосовується `sorted`, а лише потім `limit`, тому обираються
найкращі задачі з усього списку. Від'ємний limit спричиняє `IllegalArgumentException`;
нульовий повертає порожній список. Пошук за назвою повертає перший збіг у порядку входу
або `Optional.empty()`.

## 4. Еквівалентність і тести

Вхідна `List<ProjectTask>` не мутується. Regression tests попередніх лабораторних
перевіряють established report: 5 valid, 27.50 total estimate, 3.00 average priority,
3 done і 6 row-level errors. Нові focused tests охоплюють усі шість запитів, порожній
вхід, duplicate title, межі limit, second comparator criterion і незмінність source list.

## 5. Інфраструктура й академічна доброчесність

Проєкт використовує Java 21, Maven Wrapper, JUnit 5, SpotBugs, Maven Shade і CI matrix на
Ubuntu, Windows та macOS. Команди: `test`, `verify`, `package` і запуск shaded JAR.
Реальні результати, Issues, PR, CI artifacts і Git tag додаються після фактичного виконання.

Codex використовувався як консультант і помічник з реалізації, тестів, документації та
валідації. Студент відповідає за розуміння кожної stream-операції, порядку конвеєра,
collector-ів, `Optional` і результатів тестування.
