package ru.shop.reviews.adapters.in.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.shop.reviews.application.ClassifyReviewUseCase;
import ru.shop.reviews.application.InvalidReviewException;
import ru.shop.reviews.domain.ClassificationResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** POST /api/v1/classify {"text": "..."} -> {"sentiment","critical","score"}. */
public class ClassifyHandler implements HttpHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ClassifyHandler.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final ClassifyReviewUseCase useCase;
    private final int maxBodyBytes;

    public ClassifyHandler(ClassifyReviewUseCase useCase, int maxBodyBytes) {
        this.useCase = useCase;
        this.maxBodyBytes = maxBodyBytes;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            if (!"POST".equals(ex.getRequestMethod())) {
                ex.getResponseHeaders().set("Allow", "POST");
                send(ex, 405, error("method not allowed"));
                return;
            }
            String text = readText(ex);
            ClassificationResult r = useCase.execute(text);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("sentiment", r.sentiment().wire());
            body.put("critical", r.critical());
            body.put("score", r.score());
            send(ex, 200, body);
        } catch (InvalidReviewException | BadRequestException e) {
            send(ex, 400, error(e.getMessage()));
        } catch (Exception e) {
            LOG.error("Unhandled error", e);
            send(ex, 500, error("internal error"));
        } finally {
            ex.close();
        }
    }

    private String readText(HttpExchange ex) throws IOException {
        byte[] bytes;
        try (InputStream in = ex.getRequestBody()) {
            bytes = in.readNBytes(maxBodyBytes + 1);
        }
        if (bytes.length > maxBodyBytes) throw new BadRequestException("request body too large");
        try {
            JsonNode node = JSON.readTree(new String(bytes, StandardCharsets.UTF_8));
            if (node == null || !node.isObject()) throw new BadRequestException("body must be a JSON object");
            JsonNode t = node.get("text");
            if (t == null || t.isNull()) return null;
            if (!t.isTextual()) throw new BadRequestException("text must be a string");
            return t.asText();
        } catch (JsonProcessingException e) {
            throw new BadRequestException("invalid JSON");
        }
    }

    private static Map<String, Object> error(String msg) {
        return Map.of("error", msg);
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        byte[] out = JSON.writeValueAsBytes(body);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, out.length);
        ex.getResponseBody().write(out);
    }

    static class BadRequestException extends RuntimeException {
        BadRequestException(String m) {
            super(m);
        }
    }
}
