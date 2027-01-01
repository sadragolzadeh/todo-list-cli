package ir.ac.aut.todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;

/** Prints lines and asks questions. */
public final class Terminal {
    private final BufferedReader in;
    private final PrintWriter out;

    public Terminal(BufferedReader in, PrintWriter out) {
        this.in = in;
        this.out = out;
    }

    public void print(String line) {
        out.println(line);
        out.flush();
    }

    /** Shows the prompt and returns the typed line as it is. */
    public String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInputException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The input was closed, so no more questions can be answered. */
    static final class EndOfInputException extends RuntimeException {
    }
}
