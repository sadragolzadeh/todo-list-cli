package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.TaskList;

/** A list with the number of its tasks that are not done. */
public record TaskListSummary(TaskList list, long remainingTasks) {
}
