# Spring conventions (spec → Java/JPA)

How spec elements map to the InvestCore Spring stack. Follow these so generated
code is consistent and traceable.

## Stack

- Spring Boot 3.x, Java 21
- Spring Web (MVC), Spring Data JPA
- Flyway (schema migrations)
- springdoc-openapi (contract ↔ Swagger UI)
- jakarta.validation (`@Valid`)
- Testcontainers (integration tests against real Postgres)

## Type mapping

| Spec (OpenAPI) | Java | PostgreSQL |
|----------------|------|------------|
| `Decimal` (string, pattern) | `BigDecimal`, scale 4, `RoundingMode.HALF_UP` | `NUMERIC(19,4)` |
| `format: uuid` | `java.util.UUID` | `uuid` |
| `format: date-time` | `OffsetDateTime` / `Instant` | `timestamptz` |
| `string` (bounded) | `String` + `@Size` | `varchar(n)` |
| `pattern: '^[A-Z]{3}$'` | `String` + `@Pattern` | `char(3)` |

**Money is never a JSON number.** Serialize `BigDecimal` as a string (see
ADR-001). Configure Jackson to write decimals as strings, or use a wrapper type.

## Layering

```
controller/   — DTOs, @RestController, HTTP concerns, @Valid. No business logic.
service/      — business logic, transactions (@Transactional), invariant enforcement.
repository/   — Spring Data JPA interfaces.
domain/       — JPA @Entity classes.
config/       — Jackson, springdoc, etc.
db/migration/ — Flyway V__*.sql
```

DTOs ≠ entities. Map between them explicitly (in the service or a mapper). Never
expose entities directly — the contract defines the wire shape, not the table.

## Validation → contract

Every `@Valid` constraint must correspond to a contract clause:
- `required` → field is non-null (`@NotNull`) / non-blank (`@NotBlank`)
- `minLength`/`maxLength` → `@Size`
- `pattern` → `@Pattern`
- `exclusiveMinimum: 0` (quantity) → `@Positive` / `@DecimalMin(value="0", inclusive=false)`

## Error format (RFC 9457)

Single `@RestControllerAdvice` returns the `Problem` schema from the contract.
Validation failures → 400 with the `errors[]` array (field + message). Missing
entity → 404. This is itself a gate: the contract declares these responses.

## Soft-delete (DATA-5)

Filter deleted rows out of every read. Either a Hibernate `@SQLRestriction`
(formerly `@Where`) on the entity, or explicit `deletedAt is null` predicates.
A read of a soft-deleted entity returns 404, not an empty 200.

## Money/average-price (DATA-2)

```java
BigDecimal newAvg = oldQty.multiply(oldAvg)
        .add(addQty.multiply(addPrice))
        .divide(oldQty.add(addQty), 4, RoundingMode.HALF_UP);
```

Set scale and rounding explicitly on `divide` — never rely on defaults. This is
the line the GAZP rounding scenario verifies.

## Tests

- **Unit**: pure logic (e.g. average-price math) — fast, no Spring, no DB.
- **Integration**: `@SpringBootTest` + Testcontainers Postgres, Flyway applied as
  in prod. This is where BDD scenarios run. Do NOT use H2 — its SQL dialect and
  numeric behavior diverge from Postgres and will pass code that fails in prod.
