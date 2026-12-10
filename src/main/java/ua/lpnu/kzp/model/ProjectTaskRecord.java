package ua.lpnu.kzp.model;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import ua.lpnu.kzp.csv.CsvColumn;
import ua.lpnu.kzp.csv.CsvParser;
import ua.lpnu.kzp.storage.DataStorageException;

/**
 * Immutable flat variant-22 record used for Lab 05 CSV persistence.
 *
 * <p>The required CSV schema contains exactly five fields: name, assignee, estimated hours,
 * status, and priority. It deliberately represents completion as {@link TaskStatus}; the existing
 * polymorphic {@link ProjectTask} model and its {@link TaskKind} stay unchanged for Lab 01–04
 * processing.</p>
 */
public final class ProjectTaskRecord {
    private static final List<String> CSV_HEADER = List.of(
            "виконавець", "години", "назва", "пріоритет", "статус");

    @CsvColumn("назва")
    private final String name;

    @CsvColumn("виконавець")
    private final String assignee;

    @CsvColumn("години")
    private final double estimatedHours;

    @CsvColumn("статус")
    private final TaskStatus status;

    @CsvColumn("пріоритет")
    private final int priority;

    /**
     * Creates a validated project-task persistence record.
     *
     * @param name non-blank task name
     * @param assignee non-blank responsible person
     * @param estimatedHours non-negative finite effort estimate
     * @param status completion status
     * @param priority non-negative priority
     */
    public ProjectTaskRecord(String name, String assignee, double estimatedHours, TaskStatus status,
            int priority) {
        this.name = requireNonBlank(name, "Поле name не може бути порожнім");
        this.assignee = requireNonBlank(assignee, "Поле assignee не може бути порожнім");
        if (!Double.isFinite(estimatedHours) || estimatedHours < 0.0) {
            throw new IllegalArgumentException("Поле estimatedHours має некоректне значення");
        }
        if (priority < 0) {
            throw new IllegalArgumentException("Поле priority має некоректне значення");
        }
        this.estimatedHours = estimatedHours;
        this.status = Objects.requireNonNull(status, "Поле status не може бути null");
        this.priority = priority;
    }

    /**
     * Converts the common state of an existing project task to the Lab 05 CSV record.
     *
     * @param task existing task whose common data is exported
     * @return five-column persistence record with a status derived from {@code done}
     */
    public static ProjectTaskRecord fromTask(ProjectTask task) {
        Objects.requireNonNull(task, "Задача не може бути null");
        return new ProjectTaskRecord(task.getTitle(), task.getAssignee(), task.getEstimateHours(),
                task.isDone() ? TaskStatus.DONE : TaskStatus.IN_PROGRESS, task.getPriority());
    }

    /**
     * Creates a persistence record from one complete CSV record.
     *
     * @param csv one complete CSV record in the deterministic Lab 05 column order
     * @return validated persistence record
     * @throws DataStorageException if parsing or field conversion fails
     */
    public static ProjectTaskRecord fromCsv(String csv) throws DataStorageException {
        return fromFields(CsvParser.parseRecord(csv));
    }

    /**
     * Creates a persistence record from fields ordered as returned by {@link #csvHeader()}.
     *
     * @param fields CSV field values
     * @return validated persistence record
     * @throws DataStorageException if the count or values are invalid
     */
    public static ProjectTaskRecord fromFields(List<String> fields) throws DataStorageException {
        Objects.requireNonNull(fields, "CSV-поля не можуть бути null");
        if (fields.size() != CSV_HEADER.size()) {
            throw new DataStorageException("Очікується 5 полів CSV-проєктної задачі");
        }
        try {
            return new ProjectTaskRecord(fields.get(2), fields.get(0),
                    Double.parseDouble(fields.get(1)),
                    TaskStatus.valueOf(fields.get(4).trim().toUpperCase(Locale.ROOT)),
                    Integer.parseInt(fields.get(3)));
        } catch (IllegalArgumentException exception) {
            throw new DataStorageException("Некоректні значення CSV-проєктної задачі", exception);
        }
    }

    /** Returns the deterministic header order required by the reflective exporter. */
    public static List<String> csvHeader() {
        return CSV_HEADER;
    }

    /** Returns the task name. */
    public String getName() {
        return name;
    }

    /** Returns the responsible person. */
    public String getAssignee() {
        return assignee;
    }

    /** Returns the non-negative effort estimate. */
    public double getEstimatedHours() {
        return estimatedHours;
    }

    /** Returns the completion status. */
    public TaskStatus getStatus() {
        return status;
    }

    /** Returns the non-negative priority. */
    public int getPriority() {
        return priority;
    }

    /** {@inheritDoc} */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ProjectTaskRecord record)) {
            return false;
        }
        return Double.compare(estimatedHours, record.estimatedHours) == 0
                && priority == record.priority
                && name.equals(record.name)
                && assignee.equals(record.assignee)
                && status == record.status;
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return Objects.hash(name, assignee, estimatedHours, status, priority);
    }

    private static String requireNonBlank(String value, String message) {
        Objects.requireNonNull(value, message);
        if (value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
