package ua.lpnu.kzp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests the subtype-specific priority score through the common {@link ProjectTask} contract. */
class TaskPriorityScoreTest {
    @Test
    void developmentTaskAddsEstimateInWorkdaysToBasePriority() {
        ProjectTask task = new DevelopmentTask("Реалізувати API", "Ірина", 12.0, 3, false);

        assertEquals(TaskKind.DEVELOPMENT, task.getTaskKind());
        assertEquals(4.5, task.calculatePriorityScore(), 0.0001);
        assertEquals(3, task.getPriority());
    }

    @Test
    void testingTaskAddsOnePointOnlyWhileItIsUnfinished() {
        ProjectTask pending = new TestingTask("Перевірити API", "Олег", 2.0, 3, false);
        ProjectTask completed = new TestingTask("Перевірити API", "Олег", 2.0, 3, true);

        assertEquals(TaskKind.TESTING, pending.getTaskKind());
        assertEquals(4.0, pending.calculatePriorityScore(), 0.0001);
        assertEquals(3.0, completed.calculatePriorityScore(), 0.0001);
    }

    @Test
    void testingTaskInheritsCommonConstructorValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> new TestingTask("Перевірити API", "Олег", -1.0, 3, false));
    }

    @Test
    void commonContractDispatchesToDifferentSubtypeRules() {
        List<ProjectTask> tasks = List.of(
                new DevelopmentTask("Реалізувати API", "Ірина", 8.0, 3, false),
                new TestingTask("Перевірити API", "Олег", 2.0, 3, true));

        List<Double> scores = tasks.stream().map(ProjectTask::calculatePriorityScore).toList();

        assertEquals(List.of(4.0, 3.0), scores);
    }
}
