package software.ulpgc.katas.adapters;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.domain.model.UserSummary;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class JsonFileSummaryWriterTest {
    @Test
    void writes_the_summary_as_utf8_json(@TempDir Path folder) throws Exception {
        Path file = folder.resolve("out").resolve("summary.json");
        UserSummary summary = new UserSummary(30, 3, 47.3, new TreeMap<>(Map.of("female", 2L, "male", 1L)),
                new TreeMap<>(Map.of("ES", 1L, "FR", 1L, "GB", 1L)),
                "Marie Dubois",
                List.of("Ana Ruiz", "Liam Brown", "Marie Dubois"));

        new JsonFileSummaryWriter(file).write(summary);

        String written = Files.readString(file, StandardCharsets.UTF_8);
        String expected = Files.readString(Path.of("examples", "expected-summary.json"));
        assertEquals(JsonParser.parseString(expected), JsonParser.parseString(written));
    }

    @Test
    void keeps_non_ascii_names(@TempDir Path folder) throws Exception {
        Path file = folder.resolve("summary.json");
        new JsonFileSummaryWriter(file).write(new UserSummary(0, 1, 60.0, Map.of("female", 1L), Map.of("NL", 1L), "Neşe Knop", List.of("Neşe Knop")));
        assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("Neşe Knop"));
    }
}