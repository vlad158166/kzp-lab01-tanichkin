package ua.lpnu.kzp.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.lpnu.kzp.model.ProjectTaskRecord;
import ua.lpnu.kzp.model.TaskStatus;

/** Tests UTF-8 persistence and round-trip restoration of project-task records. */
class ProjectTaskRecordStorageTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void preservesFiveRecordsAndEscapedTextThroughRoundTrip() throws Exception {
        Repository<ProjectTaskRecord> original = repositoryOf(
                new ProjectTaskRecord("Авторизація", "Іван", 8.5, TaskStatus.DONE, 3),
                new ProjectTaskRecord("Документація", "Олена", 4.0, TaskStatus.IN_PROGRESS, 2),
                new ProjectTaskRecord("API", "Андрій", 6.5, TaskStatus.DONE, 1),
                new ProjectTaskRecord("CI", "Марія", 3.0, TaskStatus.DONE, 4),
                new ProjectTaskRecord("Звіт, \"фінальний\"\nверсія", "Софія", 5.5,
                        TaskStatus.IN_PROGRESS, 5));
        Path output = temporaryDirectory.resolve("records.csv");

        ProjectTaskRecordStorage.write(output, original);
        Repository<ProjectTaskRecord> restored = ProjectTaskRecordStorage.read(output);

        assertEquals(original.all(), restored.all());
        assertTrue(Files.readString(output, StandardCharsets.UTF_8)
                .contains("\"Звіт, \"\"фінальний\"\"\nверсія\""));
    }

    @Test
    void writesHeaderAndRestoresAnEmptyRepository() throws Exception {
        Repository<ProjectTaskRecord> empty = new Repository<>();
        Path output = temporaryDirectory.resolve("empty.csv");

        ProjectTaskRecordStorage.write(output, empty);

        assertEquals("виконавець,години,назва,пріоритет,статус" + System.lineSeparator(),
                Files.readString(output, StandardCharsets.UTF_8));
        assertTrue(ProjectTaskRecordStorage.read(output).all().isEmpty());
    }

    @Test
    void acceptsAnEmptyCsvDocumentAsAnEmptyRepository() throws Exception {
        Path input = temporaryDirectory.resolve("blank.csv");
        Files.writeString(input, "", StandardCharsets.UTF_8);

        assertTrue(ProjectTaskRecordStorage.read(input).all().isEmpty());
    }

    @Test
    void reportsHeaderFieldAndFileFailuresWithCause() throws IOException {
        Path wrongHeader = temporaryDirectory.resolve("wrong-header.csv");
        Path wrongCount = temporaryDirectory.resolve("wrong-count.csv");
        Path wrongStatus = temporaryDirectory.resolve("wrong-status.csv");
        Files.writeString(wrongHeader, "name,assignee\n", StandardCharsets.UTF_8);
        Files.writeString(wrongCount, "виконавець,години,назва,пріоритет,статус\nІрина,2.0\n",
                StandardCharsets.UTF_8);
        Files.writeString(wrongStatus,
                "виконавець,години,назва,пріоритет,статус\nІрина,2.0,Задача,1,UNKNOWN\n",
                StandardCharsets.UTF_8);

        DataStorageException header = assertThrows(DataStorageException.class,
                () -> ProjectTaskRecordStorage.read(wrongHeader));
        DataStorageException count = assertThrows(DataStorageException.class,
                () -> ProjectTaskRecordStorage.read(wrongCount));
        DataStorageException status = assertThrows(DataStorageException.class,
                () -> ProjectTaskRecordStorage.read(wrongStatus));
        DataStorageException missing = assertThrows(DataStorageException.class,
                () -> ProjectTaskRecordStorage.read(temporaryDirectory.resolve("missing.csv")));

        assertEquals("Некоректний заголовок CSV-проєктних задач", header.getMessage());
        assertEquals("Некоректний CSV-запис №2", count.getMessage());
        assertEquals("Некоректний CSV-запис №2", status.getMessage());
        assertTrue(missing.getCause() instanceof IOException);
    }

    private static Repository<ProjectTaskRecord> repositoryOf(ProjectTaskRecord... records) {
        Repository<ProjectTaskRecord> repository = new Repository<>();
        for (ProjectTaskRecord record : records) {
            repository.add(record);
        }
        return repository;
    }
}
