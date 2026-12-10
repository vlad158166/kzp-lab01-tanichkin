package ua.lpnu.kzp.streams;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import ua.lpnu.kzp.model.ProjectTask;

/**
 * Provides pure Stream API queries over immutable variant-22 project tasks.
 *
 * <p>Each method creates a new sequential stream, leaves the input collection unchanged, and
 * keeps formatting outside of the query layer.</p>
 */
public final class ProjectTaskStreamQueries {
    private static final Comparator<ProjectTask> TOP_TASK_ORDER = Comparator
            .comparingInt(ProjectTask::getPriority)
            .reversed()
            .thenComparingDouble(ProjectTask::getEstimateHours);

    private ProjectTaskStreamQueries() {
    }

    /**
     * Returns unfinished tasks in their encounter order.
     *
     * @param tasks immutable or mutable source collection of project tasks
     * @return new unmodifiable list containing only tasks whose {@code done} value is false
     */
    public static List<ProjectTask> unfinishedTasks(List<ProjectTask> tasks) {
        return streamOf(tasks).filter(task -> !task.isDone()).toList();
    }

    /**
     * Returns task titles in their encounter order.
     *
     * @param tasks source collection of project tasks
     * @return new unmodifiable list of titles
     */
    public static List<String> taskTitles(List<ProjectTask> tasks) {
        return streamOf(tasks).map(ProjectTask::getTitle).toList();
    }

    /**
     * Groups the sum of estimate hours by assignee in first-encounter key order.
     *
     * @param tasks source collection of project tasks
     * @return assignee-to-total-estimate map
     */
    public static Map<String, Double> estimateHoursByAssignee(List<ProjectTask> tasks) {
        return streamOf(tasks).collect(Collectors.groupingBy(
                ProjectTask::getAssignee,
                LinkedHashMap::new,
                Collectors.summingDouble(ProjectTask::getEstimateHours)));
    }

    /**
     * Calculates count, sum, minimum, maximum, and average estimate hours.
     *
     * @param tasks source collection of project tasks
     * @return statistics for estimate hours; an empty source has count and sum equal to zero
     */
    public static DoubleSummaryStatistics estimateHoursStatistics(List<ProjectTask> tasks) {
        return streamOf(tasks).collect(Collectors.summarizingDouble(ProjectTask::getEstimateHours));
    }

    /**
     * Returns at most {@code limit} tasks ordered by priority descending and estimate hours
     * ascending for equal priorities.
     *
     * @param tasks source collection of project tasks
     * @param limit maximum result size
     * @return new unmodifiable top-task list
     * @throws IllegalArgumentException if {@code limit} is negative
     */
    public static List<ProjectTask> topTasksByPriorityAndEstimate(List<ProjectTask> tasks,
            int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт не може бути від'ємним");
        }
        return streamOf(tasks).sorted(TOP_TASK_ORDER).limit(limit).toList();
    }

    /**
     * Returns the first task with the requested title in source encounter order.
     *
     * @param tasks source collection of project tasks
     * @param title exact title to search for
     * @return first matching task, or {@link Optional#empty()} when no title matches
     * @throws NullPointerException if {@code title} is null
     */
    public static Optional<ProjectTask> findFirstByTitle(List<ProjectTask> tasks, String title) {
        Objects.requireNonNull(title, "Назва не може бути null");
        return streamOf(tasks).filter(task -> task.getTitle().equals(title)).findFirst();
    }

    private static Stream<ProjectTask> streamOf(List<ProjectTask> tasks) {
        return Objects.requireNonNull(tasks, "Список задач не може бути null").stream();
    }
}
