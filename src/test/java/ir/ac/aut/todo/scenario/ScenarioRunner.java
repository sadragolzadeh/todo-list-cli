package ir.ac.aut.todo.scenario;

import ir.ac.aut.todo.bootstrap.TodoApplication;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Plays a file of user input against the whole application and returns the
 * transcript. It only uses {@link TodoApplication#run}, so the same runner
 * works for the versions before and after the redesign.
 *
 * <p>In an input file, lines starting with "# " are comments and
 * "@today 2027-01-10" moves the application's clock to that day.
 */
public final class ScenarioRunner {
    private static final LocalDate DEFAULT_TODAY = LocalDate.of(2027, 1, 10);

    private ScenarioRunner() {
    }

    /** Usage: ScenarioRunner inputDirectory outputDirectory */
    public static void main(String[] args) throws IOException {
        Path outputDirectory = Files.createDirectories(Path.of(args[1]));
        try (Stream<Path> inputs = inputsIn(Path.of(args[0]))) {
            for (Path input : inputs.toList()) {
                Files.writeString(outputDirectory.resolve(input.getFileName()), play(input));
                System.out.println("played " + input.getFileName());
            }
        }
    }

    public static Stream<Path> inputsIn(Path directory) throws IOException {
        return Files.list(directory).filter(path -> path.toString().endsWith(".txt")).sorted();
    }

    public static String play(Path input) throws IOException {
        StringWriter transcript = new StringWriter();
        PrintWriter out = new PrintWriter(transcript) {
            @Override
            public void println() {
                write('\n');
            }

            @Override
            public void println(String text) {
                write(text);
                write('\n');
            }
        };
        SettableClock clock = new SettableClock(DEFAULT_TODAY);
        TodoApplication.run(new ScriptedReader(Files.readAllLines(input), clock, out), out, clock);
        return transcript.toString();
    }

    /** Feeds the script to the application and echoes each answer. */
    private static final class ScriptedReader extends BufferedReader {
        private final Iterator<String> lines;
        private final SettableClock clock;
        private final PrintWriter out;

        ScriptedReader(List<String> lines, SettableClock clock, PrintWriter out) {
            super(new StringReader(""));
            this.lines = lines.iterator();
            this.clock = clock;
            this.out = out;
        }

        @Override
        public String readLine() {
            while (lines.hasNext()) {
                String line = lines.next();
                if (line.startsWith("@today ")) {
                    clock.today = LocalDate.parse(line.substring("@today ".length()));
                } else if (!line.startsWith("# ")) {
                    out.println("[" + line + "]");
                    return line;
                }
            }
            return null;
        }
    }

    private static final class SettableClock extends Clock {
        private LocalDate today;

        SettableClock(LocalDate today) {
            this.today = today;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Instant instant() {
            return today.atTime(12, 0).toInstant(ZoneOffset.UTC);
        }
    }
}
