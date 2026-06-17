# Системная аналитика: Portfolio Service

Перевод бизнес-задачи в системное описание. Здесь — компоненты, ключевой поток
и **матрица трассируемости**, связывающая бизнес-правила со спекой и тестами.

## Компоненты

```plantuml
@startuml
skinparam componentStyle rectangle

actor "Портфельный менеджер" as PM
[REST API\n(контроллеры + DTO)] as API
[Сервисный слой\n(бизнес-логика)] as SVC
[Репозитории\n(Spring Data JPA)] as REPO
database "PostgreSQL\n(Flyway-схема)" as DB

PM --> API : HTTP/JSON
API --> SVC
SVC --> REPO
REPO --> DB
@enduml
```

## Ключевой поток: добавление позиции

Самый важный сценарий — пересчёт средней цены. Обрати внимание на блокировку:
две одновременные покупки одного инструмента не должны «потерять» друг друга.

```plantuml
@startuml
actor PM
participant "REST API" as API
participant "Service" as SVC
database "PostgreSQL" as DB

PM -> API : POST /portfolios/{id}/positions\n{instrument, quantity, price}
API -> API : валидация DTO (BR-2)
alt невалидно
  API --> PM : 400 Problem
end
API -> SVC : addPosition(...)
SVC -> DB : SELECT position\n(portfolio, instrument) FOR UPDATE
alt позиция существует (BR-3)
  SVC -> SVC : new_avg = взвеш. среднее,\nHALF_UP 4 знака (BR-4)
  SVC -> DB : UPDATE quantity, avg_price
else новый инструмент
  SVC -> DB : INSERT position
end
SVC --> API : Position
API --> PM : 200 Position
@enduml
```

Решение `SELECT ... FOR UPDATE` (пессимистичная блокировка строки позиции)
выбрано, чтобы конкурентные покупки сериализовались и средняя цена не
рассчиталась по устаревшему состоянию. Альтернатива (оптимистичная блокировка
через `@Version`) — кандидат в ADR при росте нагрузки.

## Матрица трассируемости

Сердце системной аналитики: каждое бизнес-правило прослеживается до
исполняемого гейта. Если у правила нет гейта — это дыра.

| Бизнес-правило | Контракт (OpenAPI) | Инвариант данных | BDD-сценарий |
|----------------|--------------------|------------------|--------------|
| BR-1 (имя+валюта) | `CreatePortfolioRequest` required, `pattern` | — | «пустое имя», «невалидная валюта» |
| BR-2 (qty>0) | `AddPositionRequest` | DATA-3 (CHECK) | «количество <= 0» |
| BR-3 (агрегация) | `addPosition` 200 | DATA-4 (UNIQUE) | «докупка», «новый инструмент» |
| BR-4 (средняя цена) | `Position.avgPrice` | DATA-2 (HALF_UP) | «докупка», «округление GAZP» |
| BR-5 (soft-delete) | `getPortfolio` 404 | DATA-5 | «soft-deleted не виден» |
| BR-6 (аудит) | `Portfolio` createdAt/updatedAt | DATA-6 | — |

> Пустые ячейки — осознанные: BR-6 не проверяется BDD-сценарием (проверяется
> отдельным тестом на автозаполнение). Видеть пробелы — и есть цель матрицы.

## Связь с реализацией

Этот документ описывает *как должно быть*. Сверка с твоим текущим сервисом —
упражнение Недели 2: пройти по матрице и отметить, где гейт реально стоит, а
где правило пока держится на негласной интерпретации.
