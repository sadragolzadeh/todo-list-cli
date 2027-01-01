package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.Deadline;
import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskStatus;
import ir.ac.aut.todo.model.TaskTitle;
import ir.ac.aut.todo.model.TodoException;
import ir.ac.aut.todo.repository.TaskListRepository;
import ir.ac.aut.todo.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Adding, viewing, editing and deleting the current user's tasks (stories 7
 * to 11). Each method writes at most once, after all checks have passed, so a
 * rejected request changes nothing.
 */
public final class TaskService {
    private final TaskRepository tasks;
    private final TaskListRepository lists;
    private final CurrentUser currentUser;
    private final Clock clock;

    public TaskService(TaskRepository tasks, TaskListRepository lists, CurrentUser currentUser, Clock clock) {
        this.tasks = tasks;
        this.lists = lists;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    /** Adds a task to a list. A null deadline means "no deadline". */
    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate deadline) {
        requireOwnList(listId);
        TaskTitle title = TaskTitle.of(rawTitle);
        Deadline newDeadline = deadline == null ? null : Deadline.onOrAfter(deadline, LocalDate.now(clock));
        Task task = Task.create(tasks.nextId(), listId, title, priority, newDeadline);
        tasks.save(task);
        return task;
    }

    /** Returns the tasks of a list in ascending id order. */
    public List<Task> tasksOf(long listId) {
        requireOwnList(listId);
        return tasks.findByListId(listId);
    }

    public Task getTask(long taskId) {
        long userId = currentUser.requireId();
        return tasks.findById(taskId)
                .filter(task -> lists.findByIdAndOwner(task.listId(), userId).isPresent())
                .orElseThrow(() -> new TodoException(ErrorCode.NOT_FOUND));
    }

    /** Like getTask, but also rejects a task that is already done. */
    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.ensureEditable();
        return task;
    }

    public void editTask(long taskId, TaskChanges changes) {
        Task task = getEditableTask(taskId);
        TaskTitle title = changes.title().map(TaskTitle::of).orElse(task.title());
        Priority priority = changes.priority().orElse(task.priority());
        Deadline deadline = changes.deadline().applyTo(task.deadline().orElse(null), LocalDate.now(clock));
        tasks.save(task.edit(title, priority, deadline));
    }

    public void changeStatus(long taskId, TaskStatus newStatus) {
        tasks.save(getTask(taskId).changeStatus(newStatus));
    }

    public void deleteTask(long taskId) {
        tasks.deleteById(getTask(taskId).id());
    }

    private void requireOwnList(long listId) {
        if (lists.findByIdAndOwner(listId, currentUser.requireId()).isEmpty()) {
            throw new TodoException(ErrorCode.NOT_FOUND);
        }
    }
}
