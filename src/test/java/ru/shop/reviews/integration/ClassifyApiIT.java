package ru.shop.reviews.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import ru.shop.reviews.adapters.out.FileClassificationLog;
import ru.shop.reviews.adapters.out.FileSentimentModel;
import ru.shop.reviews.infrastructure.ClassifierServer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

//Сквозные тесты
//реальный HTTP-сервер на свободном порту, реальные файловые адаптеры
class ClassifyApiIT {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();
    @TempDir Path dir;
    HttpServer server;
    Path auditLog;
    String base;

    @BeforeEach
    void start() throws Exception {
        Path model = Files.writeString(dir.resolve("model.txt"), "отлично=2\nужасный=-2.5\nсломался=-3\n");
        auditLog = dir.resolve("logs/audit.log");
        server = ClassifierServer.start(0, FileSentimentModel.load(model), new FileClassificationLog(auditLog), 200, 1024);
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
        ((ExecutorService) server.getExecutor()).shutdownNow();
    }

    private HttpResponse<String> post(String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(base + "/api/v1/classify"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    void negativeReviewReturnsCritical() throws Exception {
        var resp = post("{\"text\":\"Товар ужасный, сломался через день! Иван, +7-999-123-45-67\"}");
        assertEquals(200, resp.statusCode());
        JsonNode j = JSON.readTree(resp.body());
        assertEquals("negative", j.get("sentiment").asText());
        assertTrue(j.get("critical").asBoolean());
        assertEquals(-5.5, j.get("score").asDouble());
    }

    @Test
    void positiveReview() throws Exception {
        JsonNode j = JSON.readTree(post("{\"text\":\"Отлично!\"}").body());
        assertEquals("positive", j.get("sentiment").asText());
        assertFalse(j.get("critical").asBoolean());
    }

    @Test
    void auditLogContainsMaskedPhone() throws Exception {
        post("{\"text\":\"сломался +7-999-123-45-67\"}");
        String log = Files.readString(auditLog);
        assertTrue(log.contains("[PHONE]"));
        assertFalse(log.contains("999"));
    }

    @Test
    void invalidRequestsReturn400() throws Exception {
        for (String body : new String[]{"{}", "{\"text\":\"\"}", "{\"text\":5}", "not json", "[]",
                "{\"text\":\"" + "а".repeat(201) + "\"}"}) {
            var resp = post(body);
            assertEquals(400, resp.statusCode(), body);
            assertNotNull(JSON.readTree(resp.body()).get("error"));
        }
    }

    @Test
    void tooLargeBodyReturns400() throws Exception {
        assertEquals(400, post("{\"text\":\"" + "a".repeat(2000) + "\"}").statusCode());
    }

    @Test
    void wrongMethodReturns405() throws Exception {
        var resp = client.send(HttpRequest.newBuilder(URI.create(base + "/api/v1/classify")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(405, resp.statusCode());
    }

    @Test
    void healthEndpoint() throws Exception {
        var resp = client.send(HttpRequest.newBuilder(URI.create(base + "/health")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode());
    }

    @Test
    void unexpectedFailureReturns500() throws Exception {
        server.stop(0);
        ((ExecutorService) server.getExecutor()).shutdownNow();
        server = ClassifierServer.start(0, w -> { throw new IllegalStateException("boom"); },
                (t, r) -> {}, 200, 1024);
        base = "http://localhost:" + server.getAddress().getPort();
        var resp = post("{\"text\":\"привет\"}");
        assertEquals(500, resp.statusCode());
        assertEquals("internal error", JSON.readTree(resp.body()).get("error").asText());
    }

    @Test
    void concurrentRequestsDoNotCorruptAuditLog() throws Exception {
        int n = 50;
        ExecutorService pool = Executors.newFixedThreadPool(10);
        List<Future<Integer>> fs = new ArrayList<>();
        for (int i = 0; i < n; i++) fs.add(pool.submit(() -> post("{\"text\":\"сломался\"}").statusCode()));
        for (var f : fs) assertEquals(200, f.get(10, TimeUnit.SECONDS));
        pool.shutdown();
        var lines = Files.readAllLines(auditLog);
        assertEquals(n, lines.size());
        lines.forEach(l -> assertTrue(l.endsWith("| сломался | negative"), l));
    }
}
