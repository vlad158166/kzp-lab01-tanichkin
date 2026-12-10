package ua.lpnu.kzp.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Provides a type-safe in-memory repository with immutable read snapshots.
 *
 * @param <T> type of values stored in this repository
 */
public final class Repository<T> {
    private final List<T> items = new ArrayList<>();

    /**
     * Adds one non-null value to this repository.
     *
     * @param item value to store
     * @throws NullPointerException if {@code item} is {@code null}
     */
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "Запис сховища не може бути null"));
    }

    /**
     * Returns an immutable snapshot of all values in insertion order.
     *
     * @return immutable snapshot of repository contents
     */
    public List<T> all() {
        return List.copyOf(items);
    }

    /**
     * Finds all values that satisfy the supplied condition without modifying the repository.
     *
     * @param condition condition that accepts {@code T} or one of its supertypes
     * @return immutable list of matching values in insertion order
     * @throws NullPointerException if {@code condition} is {@code null}
     */
    public List<T> find(Predicate<? super T> condition) {
        return items.stream().filter(Objects.requireNonNull(condition, "Умова не може бути null"))
                .toList();
    }
}
