package ua.lpnu.kzp.csv;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import ua.lpnu.kzp.storage.DataStorageException;

/**
 * Writes annotated fields of flat objects to a UTF-8 CSV document.
 *
 * <p>The exporter has no dependency on a particular domain class. It discovers fields annotated
 * with {@link CsvColumn} through reflection, orders them by their Java names, and uses the same
 * order for the header and every record.</p>
 */
public final class CsvExporter {
    private CsvExporter() {
    }

    /**
     * Writes the annotated fields of records to a CSV file using UTF-8.
     *
     * @param path destination CSV path
     * @param type declared class of all records, required even for an empty list
     * @param records records to export
     * @param <T> declared record type
     * @throws DataStorageException if fields cannot be read or the file cannot be written
     * @throws NullPointerException if {@code path}, {@code type}, or {@code records} is null
     */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records)
            throws DataStorageException {
        Objects.requireNonNull(path, "Шлях CSV не може бути null");
        Objects.requireNonNull(type, "Тип CSV-запису не може бути null");
        Objects.requireNonNull(records, "Список CSV-записів не може бути null");

        List<Field> fields = annotatedFields(type);
        String header = fields.stream()
                .map(field -> escape(field.getAnnotation(CsvColumn.class).value()))
                .collect(Collectors.joining(","));
        StringBuilder csv = new StringBuilder(header).append(System.lineSeparator());

        for (T record : records) {
            List<String> values = new ArrayList<>();
            for (Field field : fields) {
                values.add(readEscapedValue(field, record));
            }
            csv.append(String.join(",", values)).append(System.lineSeparator());
        }

        writeUtf8(path, csv.toString());
    }

    private static List<Field> annotatedFields(Class<?> type) throws DataStorageException {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isAnnotationPresent(CsvColumn.class)) {
                    makeAccessible(field);
                    fields.add(field);
                }
            }
        }
        fields.sort(Comparator.comparing(Field::getName));
        if (fields.isEmpty()) {
            throw new DataStorageException("Клас не має полів з анотацією CsvColumn");
        }
        return List.copyOf(fields);
    }

    private static void makeAccessible(Field field) throws DataStorageException {
        try {
            if (!field.trySetAccessible()) {
                throw new DataStorageException(
                        "Немає доступу до CSV-поля %s".formatted(field.getName()));
            }
        } catch (SecurityException exception) {
            throw new DataStorageException(
                    "Не вдалося отримати доступ до CSV-поля %s".formatted(field.getName()),
                    exception);
        }
    }

    private static String readEscapedValue(Field field, Object record) throws DataStorageException {
        try {
            return escape(field.get(record));
        } catch (IllegalAccessException exception) {
            throw new DataStorageException(
                    "Не вдалося прочитати CSV-поле %s".formatted(field.getName()), exception);
        }
    }

    private static void writeUtf8(Path path, String csv) throws DataStorageException {
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, csv, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new DataStorageException("Не вдалося записати CSV: %s".formatted(path),
                    exception);
        }
    }

    private static String escape(Object value) {
        String text = Objects.toString(value, "");
        boolean needsQuotes = text.contains(",") || text.contains("\"") || text.contains("\r")
                || text.contains("\n");
        return needsQuotes ? "\"%s\"".formatted(text.replace("\"", "\"\"")) : text;
    }
}
