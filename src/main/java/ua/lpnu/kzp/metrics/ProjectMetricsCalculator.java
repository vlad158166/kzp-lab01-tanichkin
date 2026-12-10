package ua.lpnu.kzp.metrics;

import java.util.List;
import ua.lpnu.kzp.model.EstimatePriority;
import ua.lpnu.kzp.model.ProjectTask;

/** Calculates numeric metrics from already validated project-task objects. */
public final class ProjectMetricsCalculator {
    private ProjectMetricsCalculator() {
    }

    /**
     * Counts rows that were already accepted by the validation layer.
     *
     * @param tasks validated project tasks
     * @return number of valid records
     */
    public static int countValidRecords(List<ProjectTask> tasks) {
        return tasks.size();
    }

    /**
     * Aggregates estimate hours and priorities from already validated project tasks.
     *
     * @param tasks validated project tasks
     * @return immutable aggregate used for report metrics
     */
    public static EstimatePriority calculateEstimatePriority(List<ProjectTask> tasks) {
        return new EstimatePriority(
                tasks.stream().mapToDouble(ProjectTask::getEstimateHours).sum(),
                tasks.stream().mapToInt(ProjectTask::getPriority).sum());
    }

    /**
     * Calculates average priority from an aggregate and the number of valid tasks.
     *
     * @param aggregate sum of estimate-hours and priority values
     * @param validTaskCount number of valid project tasks
     * @return average priority, or {@code 0.0} when there are no valid rows
     */
    public static double averagePriority(EstimatePriority aggregate, int validTaskCount) {
        if (validTaskCount == 0) {
            return 0.0;
        }
        return (double) aggregate.totalPriority() / validTaskCount;
    }

    /**
     * Calculates the mean subtype-specific priority score through the common task contract.
     *
     * <p>This method is intentionally separate from {@link #averagePriority(EstimatePriority,
     * int)} so the established Lab 02 report continues to use the base priority metric.</p>
     *
     * @param tasks validated project tasks of any concrete subtype
     * @return mean polymorphic priority score, or {@code 0.0} when there are no tasks
     */
    public static double averagePriorityScore(List<ProjectTask> tasks) {
        return tasks.stream()
                .mapToDouble(ProjectTask::calculatePriorityScore)
                .average()
                .orElse(0.0);
    }

    /**
     * Counts completed tasks from already validated project-task objects.
     *
     * @param tasks validated project tasks
     * @return number of rows whose done value is {@code true}
     */
    public static int countDoneTasks(List<ProjectTask> tasks) {
        return Math.toIntExact(tasks.stream().filter(ProjectTask::isDone).count());
    }
}
