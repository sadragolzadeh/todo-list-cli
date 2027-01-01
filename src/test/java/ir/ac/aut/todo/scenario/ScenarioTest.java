package ir.ac.aut.todo.scenario;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Every user story must produce exactly the recorded transcript. */
class ScenarioTest {
    private static final Path SCENARIOS = Path.of("src/test/resources/scenarios");

    @TestFactory
    Stream<DynamicTest> transcriptIsUnchanged() throws IOException {
        return ScenarioRunner.inputsIn(SCENARIOS.resolve("input")).map(input ->
                DynamicTest.dynamicTest(input.getFileName().toString(), () -> {
                    Path expected = SCENARIOS.resolve("expected").resolve(input.getFileName());
                    assertEquals(Files.readString(expected), ScenarioRunner.play(input));
                }));
    }
}
