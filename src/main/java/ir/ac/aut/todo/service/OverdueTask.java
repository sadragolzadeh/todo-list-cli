package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.ListName;
import ir.ac.aut.todo.model.Task;

/** An overdue task with the name of the list it is in. */
public record OverdueTask(Task task, ListName listName) {
}
