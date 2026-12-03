package ua.lpnu.kzp.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Defines the immutable common state of every variant-22 project-task subtype.
 *
 * <p>The task state is immutable: common input is validated before the base constructor stores
 * it, and no mutating methods are exposed.</p>
 */
public abstract class ProjectTask {
    private final String title;
    private final String assignee;
    private final double estimateHours;
    private final int priority;
    private final boolean done;

    /**
     * Stores already validated common task state.
     *
     * <p>Validation is deliberately performed before {@code super(...)} by concrete final
     * subtypes. Therefore an exception cannot leave this abstract base object partially
     * initialized, which satisfies the SpotBugs constructor-safety check.</p>
     *
     * @param validated immutable state produced by {@link #validate(String, String, double, int,
     *                  boolean)}
     */
    protected ProjectTask(ValidatedTaskData validated) {
        this.title = validated.title;
        this.assignee = validated.assignee;
        this.estimateHours = validated.estimateHours;
        this.priority = validated.priority;
        this.done = validated.done;
    }

    /**
     * Creates a project task from one variant-22 CSV row.
     *
     * <p>A legacy row contains five semicolon-separated fields in this order: title, assignee,
     * estimate hours, priority, and completion status. It creates a {@link DevelopmentTask}.
     * A new row adds a sixth {@code taskKind} field with {@code DEVELOPMENT} or {@code TESTING}.
     * Structure and textual numeric conversion are handled here; domain invariants are enforced
     * by the concrete subtype constructor.</p>
     *
     * @param line UTF-8 CSV row represented as a Java string
     * @return immutable valid project task selected by the legacy/default or explicit category
     * @throws NullPointerException if {@code line} is {@code null}
     * @throws IllegalArgumentException if the row has an invalid structure, number, boolean, or
     *         violates a task invariant
     */
    public static ProjectTask fromCsv(String line) {
        Objects.requireNonNull(line, "CSV-рядок не може бути null");
        if (line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }
        String[] fields = line.split(";", -1);
        if (fields.length < 5) {
            throw new IllegalArgumentException("очікується 5 полів");
        }
        if (fields.length > 6) {
            throw new IllegalArgumentException("очікується 5 або 6 полів");
        }

        String title = fields[0].trim();
        String assignee = fields[1].trim();
        double estimateHours = parseEstimateHours(fields[2]);
        int priority = parsePriority(fields[3]);
        boolean done = parseDone(fields[4]);
        TaskKind kind = fields.length == 5 ? TaskKind.DEVELOPMENT : parseTaskKind(fields[5]);

        if (kind == TaskKind.DEVELOPMENT) {
            return new DevelopmentTask(title, assignee, estimateHours, priority, done);
        }
        return new TestingTask(title, assignee, estimateHours, priority, done);
    }

    /** Returns the task title. */
    public String getTitle() {
        return title;
    }

    /** Returns the person responsible for the task. */
    public String getAssignee() {
        return assignee;
    }

    /** Returns the non-negative effort estimate in hours. */
    public double getEstimateHours() {
        return estimateHours;
    }

    /** Returns the non-negative task priority. */
    public int getPriority() {
        return priority;
    }

    /** Returns whether the task is complete. */
    public boolean isDone() {
        return done;
    }

    /**
     * Returns the fixed category represented by the concrete task subtype.
     *
     * @return category of this task
     */
    public abstract TaskKind getTaskKind();

    /**
     * Calculates the subtype-specific priority score without changing the stored base priority.
     *
     * @return calculated priority score for this task subtype
     */
    public abstract double calculatePriorityScore();

    /**
     * Compares task identity by concrete subtype and every immutable domain field.
     *
     * @param other object to compare with this task
     * @return {@code true} only for a logically identical task of the same subtype
     */
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        ProjectTask task = (ProjectTask) other;
        return Double.compare(estimateHours, task.estimateHours) == 0
                && priority == task.priority
                && done == task.done
                && title.equals(task.title)
                && assignee.equals(task.assignee);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return task identity hash code including the concrete subtype
     */
    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), title, assignee, estimateHours, priority, done);
    }

    /**
     * Returns a readable representation intended for diagnostics, not CSV serialization.
     *
     * @return formatted immutable task state
     */
    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "%s; виконавець: %s; оцінка: %.2f; пріоритет: %d; виконано: %b",
                title, assignee, estimateHours, priority, done);
    }

    private static String requireNonBlank(String value, String message) {
        Objects.requireNonNull(value, message);
        if (value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /**
     * Validates the common state before it is passed to a concrete subtype constructor.
     *
     * @param title task title
     * @param assignee person responsible for the task
     * @param estimateHours non-negative finite effort estimate in hours
     * @param priority non-negative task priority
     * @param done completion status
     * @return immutable validated state for the base constructor
     * @throws NullPointerException if title or assignee is {@code null}
     * @throws IllegalArgumentException if text fields are blank or numeric values are invalid
     */
    protected static ValidatedTaskData validate(String title, String assignee, double estimateHours,
            int priority, boolean done) {
        String validTitle = requireNonBlank(title, "поле title порожнє");
        String validAssignee = requireNonBlank(assignee, "поле assignee порожнє");
        if (!Double.isFinite(estimateHours) || estimateHours < 0.0) {
            throw new IllegalArgumentException("поле estimateHours має некоректне значення");
        }
        if (priority < 0) {
            throw new IllegalArgumentException("поле priority має некоректне значення");
        }
        return new ValidatedTaskData(validTitle, validAssignee, estimateHours, priority, done);
    }

    private static double parseEstimateHours(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("поле estimateHours має некоректне значення",
                    exception);
        }
    }

    private static int parsePriority(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("поле priority має некоректне значення", exception);
        }
    }

    private static boolean parseDone(String value) {
        String normalized = value.trim();
        if ("true".equalsIgnoreCase(normalized)) {
            return true;
        }
        if ("false".equalsIgnoreCase(normalized)) {
            return false;
        }
        throw new IllegalArgumentException("поле done має містити true або false");
    }

    private static TaskKind parseTaskKind(String value) {
        try {
            return TaskKind.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "поле taskKind має містити DEVELOPMENT або TESTING", exception);
        }
    }

    /** Immutable common state that can only be created through {@link #validate}. */
    protected static final class ValidatedTaskData {
        private final String title;
        private final String assignee;
        private final double estimateHours;
        private final int priority;
        private final boolean done;

        private ValidatedTaskData(String title, String assignee, double estimateHours, int priority,
                boolean done) {
            this.title = title;
            this.assignee = assignee;
            this.estimateHours = estimateHours;
            this.priority = priority;
            this.done = done;
        }
    }
}
