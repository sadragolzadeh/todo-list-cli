package ir.ac.aut.todo.architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Each layer may only use the layers listed for it. */
class LayerRulesTest {
    private static final String ROOT = "ir.ac.aut.todo.";
    private static final Path SOURCES = Path.of("src/main/java/ir/ac/aut/todo");
    private static final Pattern USED_PACKAGE =
            Pattern.compile("(?<!package )ir\\.ac\\.aut\\.todo\\.([a-z]+(?:\\.[a-z]+)*)");

    @ParameterizedTest(name = "{0} uses only: {1}")
    @CsvSource({
            "model, ''",
            "repository, 'model'",
            "repository/memory, 'model repository'",
            "service, 'model repository'",
            "cli, 'model service cli.command'",
            "cli/command, 'model service cli'",
    })
    void layerUsesOnlyWhatItMay(String layer, String allowed) throws IOException {
        Set<String> forbidden = new TreeSet<>();
        List<Path> files = javaFilesIn(SOURCES.resolve(layer));
        assertFalse(files.isEmpty());
        for (Path file : files) {
            Matcher matcher = USED_PACKAGE.matcher(Files.readString(file));
            while (matcher.find()) {
                String used = matcher.group(1);
                if (!used.equals(layer.replace('/', '.')) && !List.of(allowed.split(" ")).contains(used)) {
                    forbidden.add(file.getFileName() + " -> " + ROOT + used);
                }
            }
        }
        assertEquals(Set.of(), forbidden);
    }

    private static List<Path> javaFilesIn(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(file -> file.toString().endsWith(".java")).toList();
        }
    }
}
