package software.ulpgc.katas.adapters;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.UserServiceException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.katas.ports.UserServiceException.Reason.*;

class RandomUserStoreTest {
    private static final Duration WAIT = Duration.ofSeconds(2);
    private HttpServer server;

    private URI serve(int status, String body, long delayMillis) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api", exchange -> {
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return URI.create("http://localhost:" + server.getAddress().getPort() + "/api");
    }

    @AfterEach
    void stopServer() {
        if (server != null) server.stop(0);
    }

    @Test
    void known_response_is_converted_to_users() throws Exception {
        String json = Files.readString(Path.of("examples", "sample-response.json"));
        List<User> users = new RandomUserStore(serve(200, json, 0), WAIT).load();
        assertEquals(4, users.size());
        assertEquals(new User("Ana Ruiz", "female", 34, "ES"), users.get(0));
    }

    @Test
    void http_error_is_reported_as_http_error() throws Exception {
        URI uri = serve(500, "Internal error", 0);
        UserServiceException e = assertThrows(UserServiceException.class, () -> new RandomUserStore(uri, WAIT).load());
        assertEquals(HTTP_ERROR, e.reason());
        assertTrue(e.getMessage().contains("500"));
    }

    @Test
    void body_that_is_not_json_is_reported_as_invalid_json() throws Exception {
        URI uri = serve(200, "<html>Not JSON</html>", 0);
        UserServiceException e = assertThrows(UserServiceException.class, () -> new RandomUserStore(uri, WAIT).load());
        assertEquals(INVALID_JSON, e.reason());
    }

    @Test
    void json_without_results_is_reported_as_invalid_json() throws Exception {
        URI uri = serve(200, "{\"error\": \"nothing here\"}", 0);
        UserServiceException e = assertThrows(UserServiceException.class, () -> new RandomUserStore(uri, WAIT).load());
        assertEquals(INVALID_JSON, e.reason());
    }

    @Test
    void closed_server_is_reported_as_connection_failure() throws Exception {
        URI uri = serve(200, "{}", 0);
        server.stop(0);
        server = null;
        UserServiceException e = assertThrows(UserServiceException.class, () -> new RandomUserStore(uri, WAIT).load());
        assertEquals(CONNECTION_FAILED, e.reason());
    }

    @Test
    void slow_server_is_reported_as_timeout() throws Exception {
        URI uri = serve(200, "{\"results\": []}", 3000);
        UserServiceException e = assertThrows(UserServiceException.class,
                () -> new RandomUserStore(uri, Duration.ofMillis(500)).load());
        assertEquals(TIMEOUT, e.reason());
    }
}