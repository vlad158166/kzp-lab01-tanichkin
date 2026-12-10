package ua.lpnu.kzp.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

/** Tests the generic, immutable-snapshot contract of {@link Repository}. */
class RepositoryTest {
    @Test
    void storesValuesInInsertionOrderAndReturnsAnImmutableSnapshot() {
        Repository<String> repository = new Repository<>();
        repository.add("перша");
        repository.add("друга");

        List<String> snapshot = repository.all();

        assertEquals(List.of("перша", "друга"), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("третя"));
    }

    @Test
    void snapshotDoesNotChangeAfterLaterRepositoryMutation() {
        Repository<Integer> repository = new Repository<>();
        repository.add(1);
        List<Integer> snapshot = repository.all();

        repository.add(2);

        assertEquals(List.of(1), snapshot);
        assertEquals(List.of(1, 2), repository.all());
    }

    @Test
    void findsMatchingValuesWithAPredicateOfASupertype() {
        Repository<String> repository = new Repository<>();
        repository.add("CI");
        repository.add("API");
        repository.add("UI");
        Predicate<Object> hasLetterI = value -> value.toString().contains("I");

        List<String> found = repository.find(hasLetterI);

        assertEquals(List.of("CI", "API", "UI"), found);
        assertThrows(UnsupportedOperationException.class, () -> found.add("DB"));
    }

    @Test
    void rejectsNullValueAndNullConditionAndHandlesAnEmptyRepository() {
        Repository<String> repository = new Repository<>();

        assertTrue(repository.all().isEmpty());
        assertThrows(NullPointerException.class, () -> repository.add(null));
        assertThrows(NullPointerException.class, () -> repository.find(null));
    }
}
