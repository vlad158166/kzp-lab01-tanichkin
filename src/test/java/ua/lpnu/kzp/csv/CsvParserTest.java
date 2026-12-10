package ua.lpnu.kzp.csv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import ua.lpnu.kzp.storage.DataStorageException;

/** Tests document-level CSV parsing for Lab 05. */
class CsvParserTest {
    @Test
    void parsesOrdinaryRecordsWithWindowsAndUnixLineSeparators() throws Exception {
        List<List<String>> records = CsvParser.parseDocument("A-01,2,Перша\r\nA-02,4,Друга\n");

        assertEquals(List.of(List.of("A-01", "2", "Перша"),
                List.of("A-02", "4", "Друга")), records);
    }

    @Test
    void parsesCommaDoubledQuoteAndLineBreakInsideQuotedField() throws Exception {
        List<List<String>> records = CsvParser.parseDocument(
                "A-03,\"Кома, \"\"лапка\"\"\nновий рядок\",1");

        assertEquals(List.of(List.of("A-03", "Кома, \"лапка\"\nновий рядок", "1")), records);
    }

    @Test
    void parsesExactlyOneRecordEvenWhenItContainsALineBreak() throws Exception {
        List<String> fields = CsvParser.parseRecord("A-04,\"перший\nдругий\"");

        assertEquals(List.of("A-04", "перший\nдругий"), fields);
    }

    @Test
    void preservesAnEmptyTrailingField() throws Exception {
        assertEquals(List.of("A-05", ""), CsvParser.parseRecord("A-05,"));
    }

    @Test
    void returnsNoRecordsForAnEmptyDocument() throws Exception {
        assertEquals(List.of(), CsvParser.parseDocument(""));
    }

    @Test
    void rejectsUnclosedQuotesAndCharactersAfterAClosingQuote() {
        DataStorageException unclosed = assertThrows(DataStorageException.class,
                () -> CsvParser.parseDocument("A-06,\"незакрито"));
        DataStorageException trailing = assertThrows(DataStorageException.class,
                () -> CsvParser.parseDocument("A-07,\"закрито\"x"));

        assertEquals("Незакриті CSV-лапки", unclosed.getMessage());
        assertEquals("Символ після закритих CSV-лапок", trailing.getMessage());
    }

    @Test
    void rejectsSeveralRecordsForTheSingleRecordMethod() {
        DataStorageException exception = assertThrows(DataStorageException.class,
                () -> CsvParser.parseRecord("A-08,1\nA-09,2"));

        assertEquals("Очікується рівно один CSV-запис", exception.getMessage());
    }
}
