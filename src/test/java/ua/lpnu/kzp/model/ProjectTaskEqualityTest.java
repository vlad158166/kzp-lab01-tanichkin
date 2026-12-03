package ua.lpnu.kzp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests the equality and hash-code contract of immutable project-task subtypes. */
class ProjectTaskEqualityTest {
    @Test
    void equalDevelopmentTasksHaveSameHashCodeAndOneHashSetEntry() {
        ProjectTask first = new DevelopmentTask("Реалізувати API", "Ірина", 8.0, 3, false);
        ProjectTask second = new DevelopmentTask("Реалізувати API", "Ірина", 8.0, 3, false);

        Set<ProjectTask> tasks = new HashSet<>();
        tasks.add(first);
        tasks.add(second);

        assertTrue(first.equals(second));
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(1, tasks.size());
    }

    @Test
    void differentSubtypesAreNotEqualEvenWhenSharedFieldsMatch() {
        ProjectTask development = new DevelopmentTask("Перевірити API", "Олег", 2.0, 3, false);
        ProjectTask testing = new TestingTask("Перевірити API", "Олег", 2.0, 3, false);

        assertFalse(development.equals(testing));
    }

    @Test
    void aChangedImmutableFieldMakesTasksUnequal() {
        ProjectTask first = new TestingTask("Перевірити API", "Олег", 2.0, 3, false);
        ProjectTask second = new TestingTask("Перевірити API", "Олег", 2.0, 4, false);

        assertFalse(first.equals(second));
    }
}
