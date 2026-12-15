package software.ulpgc.katas;

import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.adapters.JsonFileSummaryWriter;
import software.ulpgc.katas.adapters.RandomUserStore;
import software.ulpgc.katas.domain.UserSummarizer;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EndToEndTest {
    @Test
    void known_response_produces_the_expected_json(@TempDir Path folder) throws Exception {
        byte[] response = Files.readAllBytes(Path.of("examples", "sample-response.json"));
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api", exchange -> {
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(response);
            }
        });
        server.start();
        try {
            URI uri = URI.create("http://localhost:" + server.getAddress().getPort() + "/api");
            Path output = folder.resolve("summary.json");

            var users = new RandomUserStore(uri, Duration.ofSeconds(2)).load();
            new JsonFileSummaryWriter(output).write(new UserSummarizer(30).summarize(users));

            String expected = Files.readString(Path.of("examples", "expected-summary.json"));
            assertEquals(JsonParser.parseString(expected), JsonParser.parseString(Files.readString(output)));
        } finally {
            server.stop(0);
        }
    }
}