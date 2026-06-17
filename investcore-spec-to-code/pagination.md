# Worked example: pagination & sorting

The slice for the pagination lesson. The contract already declares it
(`listPortfolios` with `page`/`size` query params and the `PortfolioPage`
response schema) — so the code is a derivative, not an invention.

## What the contract says (the gate)

- `GET /portfolios?page={int>=0}&size={int 1..100}` (defaults: page 0, size 20)
- Response `PortfolioPage`: `{ content[], page, size, totalElements }`
- Soft-deleted portfolios excluded (DATA-5)

## Controller

```java
@GetMapping("/portfolios")
public PortfolioPage list(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
    // contract: listPortfolios; params page/size bounded per schema
    return service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()));
}
```

Bounds (`@Min/@Max`) mirror the contract's `minimum`/`maximum` — same gate, two
places (contract + validation), intentionally.

## Service → repository

```java
Page<Portfolio> page = repository.findAllByDeletedAtIsNull(pageable); // DATA-5
```

Spring Data returns a `Page<Portfolio>`. Map it to the contract DTO — do not
leak Spring's `Page` JSON shape onto the wire (it is not what the contract
declares):

```java
return new PortfolioPage(
    page.getContent().stream().map(this::toDto).toList(),
    page.getNumber(), page.getSize(), page.getTotalElements());
```

## The gate (verification)

Add a BDD scenario if the `.feature` lacks one:

```gherkin
Сценарий: Список портфелей отдаётся постранично
  Дано существует 25 портфелей
  Когда запрашиваем страницу 0 размера 20
  Тогда в ответе 20 элементов и totalElements = 25
  И soft-deleted портфели не входят в выдачу
```

Runs on Testcontainers-Postgres. Plus a contract check that the response matches
`PortfolioPage`.

## Senior note: offset vs seek pagination

`page`/`size` is **offset pagination** (`LIMIT ... OFFSET ...`). It is fine for
small datasets and admin lists, but it has two well-known problems at scale that
are worth raising in the lesson:

1. **Deep offset is slow.** `OFFSET 100000` makes Postgres scan and discard
   100000 rows every time. Cost grows with page depth.
2. **Drift under writes.** If rows are inserted/deleted between page fetches,
   items shift across page boundaries — the user sees duplicates or skips.

The scaling answer is **keyset (seek) pagination**: instead of an offset, page by
the last seen sorted key, e.g. `WHERE (created_at, id) < (:lastTs, :lastId)
ORDER BY created_at DESC, id DESC LIMIT :size`. Stable under writes, and uses the
index instead of scanning. This ties directly to the streaming-replication and
indexing topics already explored — it is the same "don't make the database do
linear work" instinct.

For the lesson: implement offset pagination from the contract (it is what the
contract declares), but discuss keyset as the production-scale evolution and a
candidate ADR / future contract revision.
