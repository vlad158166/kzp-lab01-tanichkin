package ua.lpnu.kzp.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import ua.lpnu.kzp.csv.CsvExporter;
import ua.lpnu.kzp.csv.CsvParser;
import ua.lpnu.kzp.model.ProjectTaskRecord;

/** Reads and writes the five-column Lab 05 persistence format for project tasks. */
public final class ProjectTaskRecordStorage {
    private ProjectTaskRecordStorage() {
    }

    /**
     * Writes all records from a typed repository to UTF-8 CSV.
     *
     * @param path destination file
     * @param repository repository whose immutable snapshot is exported
     * @throws DataStorageException if CSV export cannot be completed
     */
    public static void write(Path path, Repository<ProjectTaskRecord> repository)
            throws DataStorageException {
        Objects.requireNonNull(repository, "Сховище не може бути null");
        CsvExporter.write(path, ProjectTaskRecord.class, repository.all());
    }

    /**
     * Reads a UTF-8 CSV file into a new typed repository.
     *
     * @param path source CSV path
     * @return repository restored in the file order
     * @throws DataStorageException if reading, header validation, or record conversion fails
     */
    public static Repository<ProjectTaskRecord> read(Path path) throws DataStorageException {
        Objects.requireNonNull(path, "Шлях CSV не може бути null");
        String csv = readUtf8(path);
        List<List<String>> rows = CsvParser.parseDocument(csv);
        Repository<ProjectTaskRecord> repository = new Repository<>();
        if (rows.isEmpty()) {
            return repository;
        }
        if (!ProjectTaskRecord.csvHeader().equals(rows.get(0))) {
            throw new DataStorageException("Некоректний заголовок CSV-проєктних задач");
        }
        for (int index = 1; index < rows.size(); index++) {
            try {
                repository.add(ProjectTaskRecord.fromFields(rows.get(index)));
            } catch (DataStorageException exception) {
                throw new DataStorageException("Некоректний CSV-запис №%d".formatted(index + 1),
                        exception);
            }
        }
        return repository;
    }

    private static String readUtf8(Path path) throws DataStorageException {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new DataStorageException("Не вдалося прочитати CSV: %s".formatted(path),
                    exception);
        }
    }
}
