package ru.shop.reviews.infrastructure;

import com.sun.net.httpserver.HttpServer;
import ru.shop.reviews.adapters.in.http.ClassifyHandler;
import ru.shop.reviews.application.ClassificationLog;
import ru.shop.reviews.application.ClassifyReviewUseCase;
import ru.shop.reviews.application.ReviewValidator;
import ru.shop.reviews.domain.ReviewClassifier;
import ru.shop.reviews.domain.SentimentModel;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;


public final class ClassifierServer {
    private ClassifierServer() {}

    public static HttpServer start(int port, SentimentModel model, ClassificationLog log,
                                   int maxTextLength, int maxBodyBytes) throws IOException {
        var useCase = new ClassifyReviewUseCase(new ReviewValidator(maxTextLength), new ReviewClassifier(model), log);
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/v1/classify", new ClassifyHandler(useCase, maxBodyBytes));
        server.createContext("/health", ex -> {
            byte[] ok = "{\"status\":\"UP\"}".getBytes();
            ex.getResponseHeaders().set("Content-Type", "application/json");
            ex.sendResponseHeaders(200, ok.length);
            ex.getResponseBody().write(ok);
            ex.close();
        });
        server.setExecutor(Executors.newFixedThreadPool(16));
        server.start();
        return server;
    }
}
