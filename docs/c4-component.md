# C4: компоненты API Service

```mermaid
C4Component
    title API Service — компоненты
    Container_Ext(client, "Клиент", "HTTPS/JSON")
    Container_Boundary(api, "API Service") {
        Component(ctrl, "ClassifyHandler", "Inbound adapter", "1. Парсит JSON, маппит ошибки в 400/405/500")
        Component(uc, "ClassifyReviewUseCase", "Application", "2. Оркестрация")
        Component(val, "ReviewValidator", "Application", "3. Проверка text")
        Component(dom, "ReviewClassifier", "Domain", "4. Сумма весов")
        Component(san, "PiiSanitizer", "Domain", "5. Маскирование ПДн")
        Component(mport, "SentimentModel", "Port", "")
        Component(lport, "ClassificationLog", "Port", "")
        Component(mimpl, "FileSentimentModel", "Outbound adapter", "")
        Component(limpl, "FileClassificationLog", "Outbound adapter", "6. Запись аудита")
    }
    Rel(client, ctrl, "POST", "HTTPS/JSON")
    Rel(ctrl, uc, "execute(text)")
    Rel(uc, val, "validate")
    Rel(uc, dom, "classify")
    Rel(dom, mport, "weightOf")
    Rel(mimpl, mport, "implements")
    Rel(uc, san, "sanitize")
    Rel(uc, lport, "record")
    Rel(limpl, lport, "implements")
```
