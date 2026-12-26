---
name: lastarch-review
description: >-
  Strict Last Arch review of a code diff for Compose Calendar. Count every new entity's useful
  payload, inspect changed entities and connections, find unnecessary layers, wrappers, proxies,
  mappers, global state and speculative mechanisms, and identify concrete deletions or
  simplifications. Use whenever the user asks for Last Arch, architecture diff review, entity
  payload accounting, "полезная нагрузка", "лишние сущности", "что упростить", "проверь diff по
  AGENTS.md", or a final post-fix architecture self-check.
---

# Last Arch Review

Review the actual delivered diff as an independent reviewer. The project's `AGENTS.md` is the
source of project policy. This skill owns entity-payload accounting and simplification review;
broader platform and lifecycle checks belong to their respective reviews.

Review only. Do not edit project code, tooling, policy or tests as a side effect of this skill.

## Scope and evidence

1. Read `AGENTS.md`, `git status --short`, the complete diff and every new or renamed file. Include
   tests and build changes. Do not review a remembered or partial diff.
2. Use the range explicitly supplied by the user. For a working-tree review, inspect staged,
   unstaged and untracked files. If no reviewable change exists, report that fact and finish with
   `UNVERIFIED`; do not invent a base.
3. Separate in-scope defects from pre-existing architecture. An existing entity is in scope when
   the diff changes its declaration or body, its production call sites, its state/result types or
   its dedicated tests. Report other pre-existing context without expanding the requested change
   into a repository-wide cleanup.
4. Require a concrete current `AGENTS.md` violation or unnecessary cost with a direct alternative.
   Do not turn hypothetical races, unreachable platform quirks, naming preferences or generic best
   practices into findings.

## Review workflow

### 1. Count every new entity

An entity is a class, interface, function, object, module or file. For each one, record its name,
`file:line`, numeric useful payload and the concrete decisions behind that number.

Payload consists of conditions, branches, calculations, transformations, checks and effects. A call
to another entity adds zero. A number without the list of decisions is not evidence. If there are no
new entities, write `New entities: 0` explicitly.

Count every declared function separately, including member functions. A class, interface or object
never absorbs its members into one total: list the container and each new member individually, even
when a forwarding member has payload 0. Do not hide declarations behind a file-level total.

List decisions first and derive the number from that list. Use the same granularity for equivalent
expression and block forms: count transformations, explicit checks and branches/defaults
consistently rather than changing the total because one uses a helper such as `ifEmpty` and another
uses `if`.

Apply the same payload accounting to every in-scope existing function. Keep it out of the `New
entities` count, but list its decisions in the simplification analysis. A refactor that touches an
old helper, its callers or its dedicated tests must reconsider whether the helper should exist;
do not exempt it merely because it predates the diff.

### 2. Inspect changed entities and connections

Look for added global state, callbacks, interface methods, configuration sources, indirection,
dependencies and behavior outside the requested change. Treat a mechanical rename across many files
as a large behavioral-review surface even when tests pass.

Check diff hygiene:
- the change is focused and does not include unrelated formatting or refactoring risk;
- state logic lives near usage, and business rules remain verifiable through existing boundaries;
  do not demand new test seams or report missing test coverage. Tests can establish confidence in
  behavior, but test coverage and a passing suite do not justify an entity's existence;
- replacements delete or simplify the entities they make obsolete;
- new or changed functions that implement calendar or domain rules use the acted-on type as the
  first parameter of a regular function; extension functions do not attach such rules to project
  types or third-party types such as `LocalDate` or `CalendarMode`. Extensions stay reserved for
  thin adapters to third-party APIs and explicit DSLs and must match the receiver's responsibility.
  This restriction targets calendar/domain logic and project-owned value types; do not convert thin
  Gradle/Kotlin DSL convention helpers on third-party build or UI types into regular functions.
  Helpers in `buildSrc` like `Project.excludeTestsFromCheck(...)` and
  `KotlinMultiplatformExtension.configureWebTargets()` are idiomatic DSL extensions: the receiver
  is the build object being configured, not a calendar/domain value. The same applies to thin
  Compose DSL extensions on `Modifier`/`RowScope` when they match the receiver's responsibility;
- no copied UI models, redundant aliases, wrappers, mappers, layers or packages appear
  unnecessarily.

### 3. Compare with the most direct solution

For every new abstraction, in-scope existing helper or extra branch, compare it with using the
existing call, field, value or error boundary directly. Small duplication is cheaper than a proxy or
framework. Ask what can be deleted or simplified, and name the direct alternative rather than
prescribing another layer.

### Trivial helpers and tests

Do not confuse confidence in behavior with justification for structure. Tests, test count, boundary
cases and passing checks add zero useful payload and are not production dependents. Never excuse a
helper because it has dedicated tests or because inlining it would make those tests unnecessary.

For a function whose complete behavior is one direct expression or predicate, including length,
bound and boolean checks, compare the helper and its result/error machinery with the expression at
each call site. Write the actual direct replacement for every production call site, simplifying
arguments specialized there: for example, a point range `value..value` reduces to `now < value`.
Listing the helper body, naming call sites or stating the consumer count is not this comparison.
One production consumer without frequent independent change is a finding even when the helper has
thorough tests. Multiple production consumers are evidence for sharing, not an automatic exemption:
retaining the helper needs a shared policy whose consumers benefit from changing together. If the
direct expression is equally clear and small duplication is cheaper, recommend inlining it. Test
calls never affect this consumer count.

Review the whole simplification, not just the function body. A one-case error type, mutable error
fields and their reset assignments, a display wrapper or helper-only tests may all become obsolete.
Group removals caused by the same unnecessary helper into one finding. Do not demand replacement
tests for the same direct language expression; behavior tests can still be valuable at a real
consumer boundary, but they do not justify keeping the helper.

Stop signals requiring a finding or simplification:
- a new or in-scope existing extension function that carries calendar/domain logic or hides a
  multi-input operation behind a receiver type; write a regular function with the acted-on type as
  its first parameter instead, for example `pageCount(mode, dateRange, firstDayOfWeek)` instead of
  `mode.pageCount(...)`. Kotlin extensions add no members and resolve statically, so method syntax
  hides the full dependency set and ownership of the rule. Microsoft's Framework Design Guidelines
  say to avoid extension methods, especially on types you don't own, and Zone84 recommends avoiding
  them when the receiver and function live in the same codebase. This project rule overrides
  Kotlin's "Use extension functions liberally" coding convention; keep extensions for thin adapters
  to APIs we don't control or explicit DSLs. The stop signal does not apply to thin Gradle/Kotlin
  DSL adapters on third-party build/UI types (`Project`, `KotlinMultiplatformExtension`, `Task`,
  `Modifier`, `RowScope`) whose purpose is configuring that receiver; do not report
  `Project.excludeTestsFromCheck(...)` or `KotlinMultiplatformExtension.configureWebTargets()` as a
  violation or demand regular functions with the receiver as a parameter. References:
  https://kotlinlang.org/docs/extensions.html,
  https://learn.microsoft.com/en-us/dotnet/standard/design-guidelines/extension-methods,
  https://kotlinlang.org/docs/coding-conventions.html#extension-functions,
  https://zone84.tech/programming/how-to-abuse-kotlin-extension-functions/;
- a new interface with one implementation and no second consumer;
- a proxy/forwarder with payload <= 1 unless frequent change or many dependents justify it;
- an in-scope existing predicate or validator reduced to one trivial expression with one production
  consumer, regardless of its tests;
- mutable error/validity state copied from current input and reset in input handlers when the UI can
  derive it directly;
- a one-to-one mapper/model copy, a wrapper without its own decisions, or a repeated invariant check
  already guaranteed by a type or branch;
- a public helper introduced only for a test;
- an arbitrary limit, delay or timeout without a product or measured reason;
- optimization without a measured problem;
- new synchronization, atomics, locks, retries, timers or wrap-around handling for a hypothetical
  event without a reachable reproduced failure and regression test;
- a parallel source of truth or runtime metadata channel when an existing build/config value can be
  passed directly;
- an incidental public API change or repository-wide rename;
- extra or duplicate `catch` branches and narrowed exception types that change existing failure
  behavior. Keep cancellation propagation.

### 4. Report violations independently

Give each violation a stable id (`LA-1`, `LA-2`, ... unless the caller supplies ids), `file:line`,
evidence, unnecessary cost and the smallest direct alternative. Keep one finding about one defect or
policy.

A Last Arch finding does not authorize an equally large cleanup. Explicit product-intent comments
are already decisions; accept matching behavior. Unresolved product intent and public-contract
questions require an explicit decision.

## Output contract

Return this structure in the final response. A read-only delegated reviewer only returns the
content; in that form the main agent persists the report if needed.

```text
Scope: <exact commits/range and working-tree files reviewed>
New entities: <count>
- <name> | <file:line> | payload <N> | <concrete decisions>
Changed entities and connections:
- <entity, added connection or behavior; explicitly state if none>
Removed or simplified entities:
- <entity and simplification; explicitly state if none>
Violations: <count>
- <LA-id> | <file:line> | <evidence and cost> | <direct alternative>
Not checked or assumptions:
- <specific limitation, if any>
PASS|FAIL|UNVERIFIED
```

Use `FAIL` for confirmed in-scope violations, `PASS` when the complete scope was reviewed without
violations, and `UNVERIFIED` when the available diff or evidence is incomplete. The final line must
contain only the status.
