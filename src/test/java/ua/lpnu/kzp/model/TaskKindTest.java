package ua.lpnu.kzp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class TaskKindTest {
    @Test
    void constantsExposeStableUkrainianLabels() {
        assertEquals("розробка", TaskKind.DEVELOPMENT.getLabel());
        assertEquals("тестування", TaskKind.TESTING.getLabel());
    }

    @Test
    void enumHasExactlyTheTwoVariantTaskCategories() {
        assertEquals(2, TaskKind.values().length);
        assertSame(TaskKind.DEVELOPMENT, TaskKind.valueOf("DEVELOPMENT"));
        assertSame(TaskKind.TESTING, TaskKind.valueOf("TESTING"));
    }
}
