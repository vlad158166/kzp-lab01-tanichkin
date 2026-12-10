package ua.lpnu.kzp.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import ua.lpnu.kzp.model.ProjectTask;

/** Tests the six Lab 04 Stream API queries for variant 22. */
class ProjectTaskStreamQueriesTest {
    private static final List<ProjectTask> TASKS = List.of(
            ProjectTask.fromCsv("Повтор;Ірина;8.0;5;false;DEVELOPMENT"),
            ProjectTask.fromCsv("API;Олег;2.0;5;false;TESTING"),
            ProjectTask.fromCsv("Документація;Ірина;4.0;3;true;DEVELOPMENT"),
            ProjectTask.fromCsv("Повтор;Марія;1.0;3;false;TESTING"),
            ProjectTask.fromCsv("CI;Олег;6.0;2;true;DEVELOPMENT"),
            ProjectTask.fromCsv("Рефакторинг;Ірина;10.0;1;false;DEVELOPMENT"));

    @Test
    void filtersUnfinishedTasksWithoutChangingSource() {
        List<ProjectTask> before = List.copyOf(TASKS);

        List<String> titles = ProjectTaskStreamQueries.unfinishedTasks(TASKS).stream()
                .map(ProjectTask::getTitle)
                .toList();

        assertEquals(List.of("Повтор", "API", "Повтор", "Рефакторинг"), titles);
        assertEquals(before, TASKS);
    }

    @Test
    void mapsTitlesInEncounterOrderAndHandlesEmptyInput() {
        assertEquals(List.of("Повтор", "API", "Документація", "Повтор", "CI", "Рефакторинг"),
                ProjectTaskStreamQueries.taskTitles(TASKS));
        assertTrue(ProjectTaskStreamQueries.taskTitles(List.of()).isEmpty());
    }

    @Test
    void groupsEstimateHoursByAssignee() {
        Map<String, Double> totals = ProjectTaskStreamQueries.estimateHoursByAssignee(TASKS);

        assertEquals(List.of("Ірина", "Олег", "Марія"), List.copyOf(totals.keySet()));
        assertEquals(22.0, totals.get("Ірина"), 0.0001);
        assertEquals(8.0, totals.get("Олег"), 0.0001);
        assertEquals(1.0, totals.get("Марія"), 0.0001);
        assertTrue(ProjectTaskStreamQueries.estimateHoursByAssignee(List.of()).isEmpty());
    }

    @Test
    void calculatesEstimateHoursStatisticsIncludingEmptyInput() {
        DoubleSummaryStatistics statistics = ProjectTaskStreamQueries.estimateHoursStatistics(TASKS);
        DoubleSummaryStatistics empty = ProjectTaskStreamQueries.estimateHoursStatistics(List.of());

        assertEquals(6, statistics.getCount());
        assertEquals(31.0, statistics.getSum(), 0.0001);
        assertEquals(1.0, statistics.getMin(), 0.0001);
        assertEquals(10.0, statistics.getMax(), 0.0001);
        assertEquals(31.0 / 6.0, statistics.getAverage(), 0.0001);
        assertEquals(0, empty.getCount());
        assertEquals(0.0, empty.getSum(), 0.0001);
    }

    @Test
    void sortsTopTasksByDescendingPriorityThenAscendingEstimate() {
        List<String> titles = ProjectTaskStreamQueries.topTasksByPriorityAndEstimate(TASKS, 5)
                .stream()
                .map(ProjectTask::getTitle)
                .toList();

        assertEquals(List.of("API", "Повтор", "Повтор", "Документація", "CI"), titles);
    }

    @Test
    void handlesZeroLargeAndNegativeTopLimit() {
        assertTrue(ProjectTaskStreamQueries.topTasksByPriorityAndEstimate(TASKS, 0).isEmpty());
        assertEquals(6, ProjectTaskStreamQueries.topTasksByPriorityAndEstimate(TASKS, 10).size());
        assertThrows(IllegalArgumentException.class,
                () -> ProjectTaskStreamQueries.topTasksByPriorityAndEstimate(TASKS, -1));
    }

    @Test
    void findsFirstDuplicateTitleAndReportsMissingTitleAsEmptyOptional() {
        ProjectTask first = ProjectTaskStreamQueries.findFirstByTitle(TASKS, "Повтор").orElseThrow();

        assertEquals("Ірина", first.getAssignee());
        assertTrue(ProjectTaskStreamQueries.findFirstByTitle(TASKS, "Немає").isEmpty());
        assertFalse(ProjectTaskStreamQueries.findFirstByTitle(List.of(), "Повтор").isPresent());
    }
}
