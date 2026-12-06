# Слоистая архитектура

```mermaid
flowchart LR
    C[Клиент] -->|POST JSON| A
    subgraph Входящий адаптер
      A[ClassifyHandler<br/>REST, парсинг JSON, коды 400/405/500]
    end
    subgraph Application
      U[ClassifyReviewUseCase]
      V[ReviewValidator]
    end
    subgraph Domain
      D[ReviewClassifier]
      S[PiiSanitizer]
      P1{{порт SentimentModel}}
    end
    P2{{порт ClassificationLog}}
    subgraph Исходящие адаптеры
      M[FileSentimentModel]
      L[FileClassificationLog<br/>append + замок]
    end
    A --> U --> V
    U --> D --> P1
    U --> S
    U --> P2
    M -.реализует.-> P1
    L -.реализует.-> P2
    I[Infrastructure: AppConfig, ClassifierServer, Main] -.собирает.-> A
```

| Проблема прототипа | Как устранена |
|---|---|
| Захардкоженные пути `C:\...` | `AppConfig`: `application.properties` + переменные окружения |
| `System.out.println("[DEBUG]")`, ПДн в консоли | Дебаг-принты удалены, логирование через SLF4J |
| Всё в одном методе | Валидатор, домен, санитайзер, аудит — отдельные классы |
| `FileWriter` без закрытия при ошибке, ошибки игнорируются | `Files.writeString` с `APPEND`, `IOException` обрабатывается в use case |
| ПДн (телефон) в аудит-логе | `PiiSanitizer` маскирует телефоны, email, карты |
| Небезопасная Java-десериализация модели | Текстовый формат `слово=вес` |
| Запуск только из `main` | HTTP-сервер, каждый запрос обрабатывается отдельно |
