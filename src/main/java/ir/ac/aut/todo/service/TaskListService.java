package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.ListName;
import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.model.TodoException;
import ir.ac.aut.todo.repository.TaskListRepository;
import ir.ac.aut.todo.repository.TaskRepository;

import java.util.List;

/** Creating, viewing and deleting the current user's lists (stories 4 to 6). */
public final class TaskListService {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public TaskListService(TaskListRepository lists, TaskRepository tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public TaskList createList(String rawName) {
        long ownerId = currentUser.requireId();
        ListName name = ListName.of(rawName);
        if (lists.findByOwner(ownerId).stream().anyMatch(list -> list.name().equals(name))) {
            throw new TodoException(ErrorCode.DUPLICATE_LIST_NAME);
        }
        TaskList list = new TaskList(lists.nextId(), ownerId, name);
        lists.save(list);
        return list;
    }

    public TaskList getList(long listId) {
        return lists.findByIdAndOwner(listId, currentUser.requireId())
                .orElseThrow(() -> new TodoException(ErrorCode.NOT_FOUND));
    }

    /** Returns all lists in ascending id order, empty ones included. */
    public List<TaskListSummary> summaries() {
        return lists.findByOwner(currentUser.requireId()).stream()
                .map(list -> new TaskListSummary(list, countRemaining(list)))
                .toList();
    }

    public void deleteList(long listId) {
        TaskList list = getList(listId);
        if (!tasks.findByListId(list.id()).isEmpty()) {
            throw new TodoException(ErrorCode.LIST_NOT_EMPTY);
        }
        lists.deleteById(list.id());
    }

    private long countRemaining(TaskList list) {
        return tasks.findByListId(list.id()).stream().filter(task -> !task.isDone()).count();
    }
}
