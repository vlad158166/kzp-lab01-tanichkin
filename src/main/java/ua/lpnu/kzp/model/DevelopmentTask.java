package ua.lpnu.kzp.model;

/**
 * A project task whose result is a development change.
 *
 * <p>This subtype currently represents the compatible five-field CSV format inherited from
 * Lab 02. It owns no additional state yet; its role is to establish the concrete branch of the
 * Lab 03 hierarchy while the common immutable state remains in {@link ProjectTask}.</p>
 */
public final class DevelopmentTask extends ProjectTask {
    private static final double WORKDAY_HOURS = 8.0;

    /**
     * Creates a development task using the common project-task invariants.
     *
     * @param title task title
     * @param assignee person responsible for the task
     * @param estimateHours non-negative finite effort estimate in hours
     * @param priority non-negative task priority
     * @param done completion status
     */
    public DevelopmentTask(String title, String assignee, double estimateHours, int priority,
            boolean done) {
        this(validate(title, assignee, estimateHours, priority, done));
    }

    private DevelopmentTask(ValidatedTaskData validated) {
        super(validated);
    }

    /** {@inheritDoc} */
    @Override
    public TaskKind getTaskKind() {
        return TaskKind.DEVELOPMENT;
    }

    /**
     * Returns the base priority plus the estimate expressed in eight-hour workdays.
     *
     * @return development-task priority score
     */
    @Override
    public double calculatePriorityScore() {
        return getPriority() + getEstimateHours() / WORKDAY_HOURS;
    }
}
