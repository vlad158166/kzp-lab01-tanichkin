package ua.lpnu.kzp.csv;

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
import ua.lpnu.kzp.storage.DataStorageException;

/** Tests universal reflection-based CSV export. */
class CsvExporterTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void writesDeterministicHeadersAndReadsAnnotatedSuperclassFields() throws Exception {
        Path output = temporaryDirectory.resolve("nested").resolve("records.csv");
        ExportRecord first = new ExportRecord("A-01", "Перший", 2);
        ExportRecord second = new ExportRecord("A-02", "Другий", 4);

        CsvExporter.write(output, ExportRecord.class, List.of(first, second));

        String separator = System.lineSeparator();
        assertEquals("код,кількість,назва" + separator
                        + "A-01,2,Перший" + separator
                        + "A-02,4,Другий" + separator,
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void escapesCommaQuotesAndLineBreaks() throws Exception {
        Path output = temporaryDirectory.resolve("escaped.csv");
        ExportRecord record = new ExportRecord("A-03", "Кома, \"лапки\"\nновий рядок", 1);

        CsvExporter.write(output, ExportRecord.class, List.of(record));

        assertEquals("код,кількість,назва" + System.lineSeparator()
                        + "A-03,1,\"Кома, \"\"лапки\"\"\nновий рядок\""
                        + System.lineSeparator(),
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void writesHeaderForAnEmptyList() throws Exception {
        Path output = temporaryDirectory.resolve("empty.csv");

        CsvExporter.write(output, ExportRecord.class, List.of());

        assertEquals("код,кількість,назва" + System.lineSeparator(),
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void rejectsAClassWithoutAnnotatedFields() {
        DataStorageException exception = assertThrows(DataStorageException.class,
                () -> CsvExporter.write(temporaryDirectory.resolve("none.csv"), NoColumns.class,
                        List.of(new NoColumns())));

        assertEquals("Клас не має полів з анотацією CsvColumn", exception.getMessage());
    }

    @Test
    void preservesFileCauseWhenDestinationCannotBeCreated() throws IOException {
        Path fileInsteadOfDirectory = temporaryDirectory.resolve("regular-file");
        Files.writeString(fileInsteadOfDirectory, "x", StandardCharsets.UTF_8);

        DataStorageException exception = assertThrows(DataStorageException.class,
                () -> CsvExporter.write(fileInsteadOfDirectory.resolve("records.csv"),
                        ExportRecord.class, List.of()));

        assertTrue(exception.getCause() instanceof IOException);
    }

    private static class ParentRecord {
        @CsvColumn("код")
        private final String code;

        private ParentRecord(String code) {
            this.code = code;
        }
    }

    private static final class ExportRecord extends ParentRecord {
        @CsvColumn("назва")
        private final String title;

        @CsvColumn("кількість")
        private final int quantity;

        private ExportRecord(String code, String title, int quantity) {
            super(code);
            this.title = title;
            this.quantity = quantity;
        }
    }

    private static final class NoColumns {
        private final String value = "не експортується";
    }
}
