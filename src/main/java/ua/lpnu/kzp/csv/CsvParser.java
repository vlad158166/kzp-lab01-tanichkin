package ua.lpnu.kzp.csv;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ua.lpnu.kzp.storage.DataStorageException;

/**
 * Parses comma-separated CSV documents, including quoted multiline fields.
 *
 * <p>The parser processes the complete document rather than splitting physical lines, because a
 * line break inside a quoted field is part of the field value. A doubled quote inside a quoted
 * field represents one quote character.</p>
 */
public final class CsvParser {
    private CsvParser() {
    }

    /**
     * Parses one complete CSV record.
     *
     * @param text CSV representation of exactly one record
     * @return immutable field values in their source order
     * @throws DataStorageException if the format is invalid or contains more than one record
     * @throws NullPointerException if {@code text} is null
     */
    public static List<String> parseRecord(String text) throws DataStorageException {
        List<List<String>> records = parseDocument(text);
        if (records.size() != 1) {
            throw new DataStorageException("Очікується рівно один CSV-запис");
        }
        return records.get(0);
    }

    /**
     * Parses a complete CSV document into immutable records and field values.
     *
     * @param text CSV document encoded in a Java string
     * @return immutable records in their source order; an empty document returns an empty list
     * @throws DataStorageException if quotes or the document structure are invalid
     * @throws NullPointerException if {@code text} is null
     */
    public static List<List<String>> parseDocument(String text) throws DataStorageException {
        Objects.requireNonNull(text, "CSV-документ не може бути null");
        if (text.isEmpty()) {
            return List.of();
        }

        List<List<String>> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        boolean quoteClosed = false;
        boolean recordOpen = false;

        for (int index = 0; index < text.length(); index++) {
            char symbol = text.charAt(index);
            if (symbol == '"') {
                if (quoted && index + 1 < text.length() && text.charAt(index + 1) == '"') {
                    value.append('"');
                    index++;
                    continue;
                }
                if (quoted) {
                    quoted = false;
                    quoteClosed = true;
                    continue;
                }
                if (value.isEmpty() && !quoteClosed) {
                    quoted = true;
                    recordOpen = true;
                    continue;
                }
                throw new DataStorageException("Некоректна лапка у CSV-полі");
            }

            if (symbol == ',' && !quoted) {
                fields.add(value.toString());
                value.setLength(0);
                quoteClosed = false;
                recordOpen = true;
                continue;
            }

            if ((symbol == '\r' || symbol == '\n') && !quoted) {
                fields.add(value.toString());
                records.add(List.copyOf(fields));
                fields = new ArrayList<>();
                value.setLength(0);
                quoteClosed = false;
                recordOpen = false;
                if (symbol == '\r' && index + 1 < text.length() && text.charAt(index + 1) == '\n') {
                    index++;
                }
                continue;
            }

            if (quoteClosed) {
                throw new DataStorageException("Символ після закритих CSV-лапок");
            }
            value.append(symbol);
            recordOpen = true;
        }

        if (quoted) {
            throw new DataStorageException("Незакриті CSV-лапки");
        }
        if (recordOpen) {
            fields.add(value.toString());
            records.add(List.copyOf(fields));
        }
        return List.copyOf(records);
    }
}
