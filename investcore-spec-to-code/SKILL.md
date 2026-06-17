---
name: investcore-spec-to-code
description: >
  Generate Spring Boot 3.x code for an InvestCore service directly from its
  specification — the OpenAPI contract, BDD behavior scenarios, and data
  invariants — keeping the spec as the single source of truth and the code a
  derivative of it. Use this whenever implementing or extending an InvestCore
  service from its spec: adding or wiring endpoints, pagination, sorting,
  validation, persistence, error handling, or DTO/entity mapping — even if the
  user only says "implement the listing endpoint" or "add pagination" without
  mentioning the spec explicitly. Always reach for this skill when turning a
  spec slice into Spring code, so the implementation stays traceable to the
  contract and verifiable against its gates. This is a mentorship context:
  prefer guiding and explaining over dumping finished code.
---

# InvestCore: Spec → Code

This skill turns a slice of an InvestCore service specification into Spring Boot
3.x code. It exists to practice **spec-driven development** correctly: the spec
is the source of truth, the code is generated *against* it, and every piece of
generated code is traceable back to a contract clause, an invariant, or a BDD
scenario — and verifiable against those gates.

Generating untraceable code defeats the purpose. If you cannot point a line of
code at the spec clause it satisfies, that line is guesswork.

## Mentorship mode (read first)

Андрей is progressing through the InvestCore program toward senior level. The
goal is understanding, not just a working diff. So:

- **Default to guided generation.** Show the spec slice being implemented, then
  the code, then the mapping between them. Explain *why* each decision follows
  from the spec, not just *what* the code is.
- **Offer a scaffold-with-TODOs option.** Before writing a full implementation,
  ask whether to (a) generate complete code, or (b) generate the structure with
  `// TODO` markers at the instructive parts (e.g. the actual query, the mapping
  logic) for the user to fill in. Let the user choose. Do not assume (a).
- Never silently invent behavior the spec does not state. If the spec is
  ambiguous on a point, surface the gap and ask — an undefined default is
  exactly the failure SDD is meant to prevent.

## Workflow

### 1. Locate the spec

Find the spec artifacts in the project. Conventional layout:

```
<spec-root>/
├── README.md                       ← data invariants (DATA-*) + Definition of Done
├── contract/*.openapi.yaml         ← API contract (request/response shape, params)
├── behavior/*.feature              ← BDD scenarios (concrete input→output)
└── docs/                           ← prose context (glossary, business rules BR-*, ADRs)
```

Read `contract/` and `behavior/` and the invariants in `README.md`. Skim `docs/`
only for context (the *why*); never treat prose as a gate.

### 2. Identify the slice

Pin down exactly which contract operation(s) the user wants implemented (e.g.
`listPortfolios` + `listPositions` for pagination). Implement one coherent slice,
not the whole service.

### 3. Extract the gates for that slice

For the chosen slice, collect:
- the **contract** clause(s): path, params, request/response schema, status codes;
- the **invariants** it touches (DATA-* in the spec README);
- the **BDD scenario(s)** that exercise it.

These are what the code must satisfy. State them back to the user before coding.

### 4. Generate the code

Map the spec to the Spring stack following `references/spring-conventions.md`.
Annotate generated code with short traceability comments pointing at the spec,
e.g. `// contract: listPortfolios; invariant DATA-5 (soft-delete)`.

Layer the code conventionally: controller (DTO + HTTP) → service (logic) →
repository (Spring Data JPA) → migration (Flyway) if schema changes.

### 5. Show traceability and verification

End every generation with two things:

- **Traceability**: a short table mapping each generated artifact to the spec
  clause it satisfies.
- **Verification**: how to prove it — which contract check, which BDD scenario
  on Testcontainers-Postgres, which unit test. If a needed scenario is missing
  from the `.feature`, say so and propose adding it. The code is not "done" until
  its gates are green (see the spec's Definition of Done).

## Stack conventions

Spring Boot 3.x, Java 21, Spring Data JPA, Flyway, springdoc-openapi,
Testcontainers for integration tests. Money/quantities: `BigDecimal` (scale 4,
`HALF_UP`) ↔ `NUMERIC(19,4)` ↔ JSON decimal **string** (never a JSON number).
Full mapping and rationale: `references/spring-conventions.md`.

## References

- `references/spring-conventions.md` — spec-type → Java/JPA mapping, layering,
  error format (RFC 9457), validation, Flyway, springdoc, Testcontainers. Read
  before generating any code.
- `references/pagination.md` — worked example for the pagination/sorting slice
  (`Pageable`, `Page<T>` → `PortfolioPage`, query-param mapping, the gate, and
  the seek-pagination scaling note). Read when the slice involves listing,
  pagination, or sorting.
