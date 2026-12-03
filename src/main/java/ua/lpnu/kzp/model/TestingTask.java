package ua.lpnu.kzp.model;

/**
 * A project task whose result is verification or testing.
 *
 * <p>An unfinished testing task receives one additional priority point because it can block
 * confirmation of the release quality. The stored base priority remains unchanged.</p>
 */
public final class TestingTask extends ProjectTask {
    /**
     * Creates a testing task using the common project-task invariants.
     *
     * @param title task title
     * @param assignee person responsible for the task
     * @param estimateHours non-negative finite effort estimate in hours
     * @param priority non-negative task priority
     * @param done completion status
     */
    public TestingTask(String title, String assignee, double estimateHours, int priority,
            boolean done) {
        this(validate(title, assignee, estimateHours, priority, done));
    }

    private TestingTask(ValidatedTaskData validated) {
        super(validated);
    }

    /** {@inheritDoc} */
    @Override
    public TaskKind getTaskKind() {
        return TaskKind.TESTING;
    }

    /**
     * Adds one point only while the testing task remains unfinished.
     *
     * @return testing-task priority score
     */
    @Override
    public double calculatePriorityScore() {
        return getPriority() + (isDone() ? 0.0 : 1.0);
    }
}
