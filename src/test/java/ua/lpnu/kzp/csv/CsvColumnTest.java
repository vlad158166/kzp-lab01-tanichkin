package ua.lpnu.kzp.csv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

/** Tests that {@link CsvColumn} metadata remains available to reflection. */
class CsvColumnTest {
    private static final class AnnotatedRecord {
        @CsvColumn("назва")
        private final String title = "Задача";
    }

    @Test
    void exposesTheDeclaredHeaderAtRuntime() throws NoSuchFieldException {
        Field field = AnnotatedRecord.class.getDeclaredField("title");
        CsvColumn column = field.getAnnotation(CsvColumn.class);

        assertNotNull(column);
        assertEquals("назва", column.value());
    }
}
