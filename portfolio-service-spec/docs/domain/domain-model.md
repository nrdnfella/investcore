# Модель предметной области

Сущности портфельного сервиса и их связи. Диаграмма — источник для понимания;
точные типы и ограничения — в [спеке](../../README.md) (инварианты DATA-1..6).

## ER / модель данных

```plantuml
@startuml
hide circle
skinparam linetype ortho

entity "Portfolio" as portfolio {
  * id : UUID <<PK>>
  --
  * name : varchar(120)
  * base_currency : char(3)
  * created_at : timestamptz
  * updated_at : timestamptz
  --
  deleted_at : timestamptz  // soft-delete (DATA-5)
}

entity "Position" as position {
  * id : UUID <<PK>>
  --
  * portfolio_id : UUID <<FK>>
  * instrument : varchar(32)
  * quantity : numeric(19,4)   // DATA-1, DATA-3
  * avg_price : numeric(19,4)  // DATA-2 (HALF_UP)
  * created_at : timestamptz
  * updated_at : timestamptz
}

portfolio ||--o{ position : "содержит"

note bottom of position
  UNIQUE (portfolio_id, instrument)
  среди не-удалённых (DATA-4)
end note
@enduml
```

## Ключевые связи и правила

- Портфель агрегирует ноль или несколько позиций (композиция: позиция не живёт
  вне портфеля).
- В пределах портфеля инструмент уникален среди активных позиций — повторная
  покупка не создаёт дубль, а агрегируется в существующую позицию (инвариант
  DATA-4, поведение — сценарий «Докупка...» в `behavior/portfolio.feature`).
- `avg_price` — производная величина: не вводится пользователем, а вычисляется
  системой по формуле из спеки. Это инвариант, а не поле ввода.

> Точные типы (`numeric(19,4)`), режим округления и формула здесь намеренно
> не повторяются — они в спеке, чтобы не плодить второй источник истины.
