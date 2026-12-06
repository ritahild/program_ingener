# Review Classifier

HTTP-микросервис классификации тональности отзывов интернет-магазина (вариант 1). Рефакторинг прототипа `ReviewClassifier.java`.
Негативные отзывы помечаются `critical: true` для пересылки в службу качества.

## Запуск
```bash
gradle run                       # порт 8080
curl -XPOST localhost:8080/api/v1/classify -H 'Content-Type: application/json' \
     -d '{"text":"Товар ужасный, сломался через день!"}'
# {"sentiment":"negative","critical":true,"score":-5.5}
```

## Настройки (переменные окружения)
`PORT`, `MODEL_PATH` (по умолчанию `models/sentiment_v1.txt`), `AUDIT_LOG_PATH` (`logs/reviews.log`), `MAX_TEXT_LENGTH`, `MAX_BODY_BYTES`.

## Тесты
```bash
gradle test      # 30 тестов: unit (domain, application, adapters, config) + integration (ClassifyApiIT)
```
Интеграционные тесты поднимают реальный HTTP-сервер на свободном порту и проверяют 200/400/405/500, маскирование ПДн в логе и конкурентную запись.

## Структура
- `src/main/java/ru/shop/reviews/{domain,application,adapters,infrastructure}`
- `docs/` — слои, OpenAPI, C4, пояснительная записка, требования
