# C4: диаграмма контейнеров

```mermaid
C4Container
    title Review Classifier — контейнеры
    Person(client, "Система маркетинга", "Отправляет отзывы на классификацию")
    System_Ext(quality, "Служба качества", "Получает критические отзывы")
    System_Boundary(sys, "Review Classifier") {
        Container(api, "API Service", "Java 21, HttpServer", "REST, валидация, use case, классификатор")
        ContainerDb(model, "Model File", "Текстовый файл", "Веса слов")
        ContainerDb(logs, "Log Storage", "Файл (append)", "Аудит результатов без ПДн")
    }
    System_Ext(mon, "Мониторинг", "Опрашивает /health")
    Rel(client, api, "POST /api/v1/classify", "HTTPS/JSON")
    Rel(api, model, "Читает при старте", "File I/O")
    Rel(api, logs, "Дописывает записи", "File I/O")
    Rel(mon, api, "GET /health", "HTTP")
    Rel(client, quality, "Пересылает critical=true", "по процессу заказчика")
```
