package ua.lpnu.kzp.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/** Tests the diagnostic contract of {@link DataStorageException}. */
class DataStorageExceptionTest {
    @Test
    void storesDomainMessageWithoutACause() {
        DataStorageException exception = new DataStorageException("CSV не знайдено");

        assertEquals("CSV не знайдено", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void preservesTheOriginalCause() {
        IOException cause = new IOException("Доступ заборонено");
        DataStorageException exception = new DataStorageException("Не вдалося прочитати CSV", cause);

        assertEquals("Не вдалося прочитати CSV", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
