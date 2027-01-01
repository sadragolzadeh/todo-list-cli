package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.Deadline;

import java.time.LocalDate;

/** What an edit does to a task's deadline. A null deadline means "no deadline". */
public sealed interface DeadlineChange {
    Deadline applyTo(Deadline current, LocalDate today);

    /** Leaves the deadline alone, even if it has already passed. */
    record Keep() implements DeadlineChange {
        @Override
        public Deadline applyTo(Deadline current, LocalDate today) {
            return current;
        }
    }

    record Remove() implements DeadlineChange {
        @Override
        public Deadline applyTo(Deadline current, LocalDate today) {
            return null;
        }
    }

    record MoveTo(LocalDate date) implements DeadlineChange {
        @Override
        public Deadline applyTo(Deadline current, LocalDate today) {
            return Deadline.onOrAfter(date, today);
        }
    }
}
