# Требования, критерии приемки и трассировка

## Допущения, ограничения, неопределенности
| Тип | Запись |
|---|---|
| Допущение | Клиент сам преобразует оценку 1–2 звезды в вызов сервиса; сервис опирается на текст |
| Ограничение | Java 21, один процесс, модель и лог — локальные файлы |
| Ограничение | Нагрузка до ~10 000 отзывов/день (≈7/мин в среднем) |
| Неопределенность | Что делать с `score == 0` — решено: negative (журнал решений ниже) |
| Неопределенность | Как пересылаются critical-отзывы в службу качества — вне сервиса, клиент читает `critical` |
| Противоречие | «Логировать для аудита» vs «не хранить ПДн» — решено маскированием |

## Журнал решений
| # | Решение | Причина |
|---|---|---|
| D1 | Модель в формате `слово=вес` | Исключить небезопасную десериализацию |
| D2 | `score == 0` → negative | Как в прототипе, безопаснее для службы качества |
| D3 | Сбой аудита не ломает ответ | Доступность важнее полноты аудита; ошибка пишется в SLF4J |

## Требования, приемка и трассировка
| ID | Требование | Критерий приемки | Компонент | Тест |
|---|---|---|---|---|
| FR-1 | Классифицировать отзыв как positive/negative | Отзыв с «брак» → negative, с «отлично» → positive | `ReviewClassifier` | `ReviewClassifierTest` |
| FR-2 | Помечать негатив как critical | `critical=true` ⇔ negative | `ClassificationResult` | `ClassifyApiIT.negativeReviewReturnsCritical` |
| FR-3 | Принимать POST JSON и возвращать JSON | 200 и поля `sentiment, critical, score` | `ClassifyHandler` | `ClassifyApiIT` |
| FR-4 | Валидировать вход | Пустой/отсутствующий/слишком длинный text → 400 с `error` | `ReviewValidator` | `ReviewValidatorTest`, `invalidRequestsReturn400` |
| FR-5 | Вести аудит | Каждый успешный запрос — одна строка в логе | `FileClassificationLog` | `FileClassificationLogTest` |
| NFR-1 | Приватность | Телефон, email, номер карты не попадают в лог | `PiiSanitizer` | `PiiSanitizerTest`, `auditLogContainsMaskedPhone` |
| NFR-2 | Надежность | Внутренний сбой → 500 без падения процесса; сбой лога → 200 | `ClassifyHandler`, use case | `unexpectedFailureReturns500`, `auditFailureDoesNotBreakClassification` |
| NFR-3 | Конкурентность | 50 параллельных запросов — 50 целых строк в логе | `FileClassificationLog` | `concurrentRequestsDoNotCorruptAuditLog` |
| NFR-4 | Конфигурируемость | Пути и лимиты задаются окружением | `AppConfig` | `AppConfigTest` |
