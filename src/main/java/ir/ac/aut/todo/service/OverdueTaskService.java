package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.repository.TaskListRepository;
import ir.ac.aut.todo.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Reports the current user's overdue tasks across all lists (story 12). */
public final class OverdueTaskService {
    private static final Comparator<Task> OLDEST_DEADLINE_FIRST =
            Comparator.comparing((Task task) -> task.deadline().orElseThrow().date()).thenComparing(Task::id);

    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;
    private final Clock clock;

    public OverdueTaskService(TaskListRepository lists, TaskRepository tasks, CurrentUser currentUser, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    /** Returns overdue tasks, oldest deadline first and then by ascending id. */
    public List<OverdueTask> overdueTasks() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(currentUser.requireId()).stream()
                .flatMap(list -> tasks.findByListId(list.id()).stream()
                        .filter(task -> task.isOverdue(today))
                        .map(task -> new OverdueTask(task, list.name())))
                .sorted(Comparator.comparing(OverdueTask::task, OLDEST_DEADLINE_FIRST))
                .toList();
    }
}
