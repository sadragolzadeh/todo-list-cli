package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.Priority;

import java.util.Optional;

/** New values for a task. An empty title or priority keeps the current one. */
public record TaskChanges(Optional<String> title, Optional<Priority> priority, DeadlineChange deadline) {
}
