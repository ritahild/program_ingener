package ru.shop.reviews.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.shop.reviews.adapters.out.FileClassificationLog;
import ru.shop.reviews.adapters.out.FileSentimentModel;

public final class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            AppConfig cfg = AppConfig.fromEnvironment(System.getenv());
            var model = FileSentimentModel.load(cfg.modelPath());
            var log = new FileClassificationLog(cfg.auditLogPath());
            ClassifierServer.start(cfg.port(), model, log, cfg.maxTextLength(), cfg.maxBodyBytes());
            LOG.info("Started on port {}", cfg.port());
        } catch (Exception e) {
            LOG.error("Startup failed", e);
            System.exit(1);
        }
    }
}
