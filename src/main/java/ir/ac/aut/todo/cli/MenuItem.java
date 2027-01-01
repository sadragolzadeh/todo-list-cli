package ir.ac.aut.todo.cli;

/** A numbered menu entry and who may choose it. */
public record MenuItem(int number, String label, Access access, Command command) {
    public enum Access {
        GUEST, USER
    }
}
