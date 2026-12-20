---
name: bdd-spec
description: Conventions for this project's Cucumber BDD specs. Use when turning a user story or acceptance criteria into Gherkin scenarios, proposing a spec in plan mode, writing or changing a .feature file or Cucumber step definitions for the Mini AI-CRM, and when a BDD test passes or fails unexpectedly.
---

# BDD specs in Mini AI-CRM

## Where things live
- Specs: `src/test/resources/features/<area>/<feature>.feature`
- Glue: package `com.example.crm.bdd`, one `<Area>Steps` class per area. `RunCucumberTest` already runs every feature; do not add runners.
- Before adding a step, reuse an existing phrase from the `*Steps` classes if one fits. Actors are phrased as "a sales rep ...".

## From acceptance criteria to scenarios
The spec is the contract the code is generated from, so a gap in the spec becomes a gap in the code. Derive scenarios systematically, not by intuition:

1. Write the user story (`As a / I want / So that`), then number each business rule as an acceptance criterion (AC1, AC2, ...). One rule per criterion.
2. Give every criterion at least one scenario, then walk this checklist and add what applies:
   - **Happy path**: the main success case, plus each optional field left out.
   - **Invalid input**: one `Scenario Outline` per field, with examples for empty, malformed and boundary values (just inside and just outside a limit).
   - **Uniqueness**: a duplicate, and a near-duplicate that must still count as one (letter case, surrounding spaces).
   - **Not found**: acting on something that does not exist.
   - **State rules**: an allowed table and a forbidden table. Consider every from/to pair, including staying in the same state and leaving a final state.
   - **Lists and filters**: always include an item that must NOT match, or the filter is never tested.
3. If a criterion is ambiguous (what happens on a tie, is the field required, who is allowed), do not guess: list it as an open question for the user.

When proposing a spec in plan mode, show: the user story, the numbered criteria, each scenario tagged with the criterion it covers, what is out of scope, and the open questions. The user approves rules, not just Gherkin text.

## Spec rules
- No HTTP verbs, URLs, JSON or status codes in `.feature` files. Those belong only in step definitions.
- A rejection step names the reason (`rejected because "email" is invalid`, `rejected as a duplicate`), so a test cannot pass for the wrong reason.
- After a rejected state change, also assert the state is unchanged.

## Step definition rules
- Arrange data only through the API, never by inserting into the DB. To reach a status, walk the allowed path from NEW (see `PATH_FROM_NEW` in `LeadSteps`).
- "Then" steps that check state re-read it with a GET, not from the last response.
- A not-found step must also assert the Problem Details `title` (for example "Lead not found"): a missing endpoint also returns 404, which gives a false green.

## API error contract the steps rely on
- 400: Problem Details with `fieldErrors.<field>`
- 404: Problem Details with a specific `title`
- 409: duplicate, or forbidden status change

## Checking RED
Before implementing, the new scenarios must show 0 passed and 0 errors: only assertion failures. A scenario that passes in RED is a false green: fix the step before writing production code. An error (exception) instead of a failure means the step crashed before asserting anything.

## Library versions and imports
Spring Boot 4 moved many test classes and Cucumber 8 is required. Read [boot4-testing.md](boot4-testing.md) before writing or changing Java test code or test dependencies.
