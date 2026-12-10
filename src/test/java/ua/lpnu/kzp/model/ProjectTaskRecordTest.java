package ua.lpnu.kzp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import ua.lpnu.kzp.storage.DataStorageException;

/** Tests the five-column variant-22 persistence record. */
class ProjectTaskRecordTest {
    @Test
    void mapsCompletionStateFromTheExistingProjectTaskWithoutChangingItsKind() {
        ProjectTask development = new DevelopmentTask("API", "Ірина", 4.5, 3, false);
        ProjectTask testing = new TestingTask("Тести", "Олег", 2.0, 1, true);

        ProjectTaskRecord first = ProjectTaskRecord.fromTask(development);
        ProjectTaskRecord second = ProjectTaskRecord.fromTask(testing);

        assertEquals(TaskStatus.IN_PROGRESS, first.getStatus());
        assertEquals(TaskStatus.DONE, second.getStatus());
        assertSame(TaskKind.DEVELOPMENT, development.getTaskKind());
        assertSame(TaskKind.TESTING, testing.getTaskKind());
    }

    @Test
    void restoresFieldsInTheDeterministicExporterOrder() throws Exception {
        ProjectTaskRecord restored = ProjectTaskRecord.fromFields(
                List.of("Марія", "7.5", "Документація", "4", "IN_PROGRESS"));

        assertEquals(new ProjectTaskRecord("Документація", "Марія", 7.5,
                TaskStatus.IN_PROGRESS, 4), restored);
        assertEquals(List.of("виконавець", "години", "назва", "пріоритет", "статус"),
                ProjectTaskRecord.csvHeader());
    }

    @Test
    void reportsFormatAndValueFailuresWithContext() {
        DataStorageException count = assertThrows(DataStorageException.class,
                () -> ProjectTaskRecord.fromFields(List.of("Ірина", "2.0")));
        DataStorageException number = assertThrows(DataStorageException.class,
                () -> ProjectTaskRecord.fromFields(
                        List.of("Ірина", "two", "Задача", "3", "DONE")));
        DataStorageException status = assertThrows(DataStorageException.class,
                () -> ProjectTaskRecord.fromFields(
                        List.of("Ірина", "2.0", "Задача", "3", "UNKNOWN")));

        assertEquals("Очікується 5 полів CSV-проєктної задачі", count.getMessage());
        assertEquals("Некоректні значення CSV-проєктної задачі", number.getMessage());
        assertEquals(NumberFormatException.class, number.getCause().getClass());
        assertEquals(IllegalArgumentException.class, status.getCause().getClass());
    }

    @Test
    void createsEqualObjectsFromQuotedCsvText() throws Exception {
        ProjectTaskRecord record = ProjectTaskRecord.fromCsv(
                "Олег,3.0,\"Звіт, \"\"фінальний\"\"\",5,DONE");

        assertEquals(new ProjectTaskRecord("Звіт, \"фінальний\"", "Олег", 3.0,
                TaskStatus.DONE, 5), record);
    }
}
