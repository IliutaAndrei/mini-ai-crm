# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Workflow: spec-driven (BDD), always

No production code without an approved spec. For every feature:

1. **Spec**: write Gherkin scenarios in `src/test/resources/features/<area>/<feature>.feature`. Propose them in plan mode; stop and wait for the user's approval.
2. **Red**: write the Cucumber step definitions and run them. They must fail for the right reason before any implementation exists.
3. **Green**: implement the minimum production code that makes the scenarios pass.
4. **Review**: show the diff and summarize which scenario each change satisfies.

Never edit an approved `.feature` file to make a test pass. If a scenario looks wrong, stop and ask. Use the `bdd-spec` skill for the spec format.

## Commands

Maven is not installed globally: always use the wrapper, `.\mvnw.cmd` in PowerShell or `./mvnw` in Git Bash, never `mvn`.

Judge test runs by the exit code / `BUILD SUCCESS`, not by stderr. These warnings are expected and harmless, do not try to fix them: Mockito self-attaching / "Java agent has been loaded dynamically", "Sharing is only supported for boot loader classes", and `spring.jpa.open-in-view is enabled by default`.

## Stack

- Spring Boot **4.2** (not 3.x). Boot 4 split starters per module: the web starter is `spring-boot-starter-webmvc` (not `spring-boot-starter-web`), and each starter has its own test starter (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, `spring-boot-starter-validation-test`). The H2 web console is a separate module, `spring-boot-h2console`. Add new dependencies following this pattern.
- Hibernate ORM 7, Jakarta namespaces (`jakarta.persistence`, `jakarta.validation`).
- Compiles for Java 21 (`java.version` in pom.xml); the local JDK is 24.
- Database: H2 in-memory, so data is lost on restart and each test context gets a fresh DB.

## Architecture

Single Maven module, base package `com.example.crm` (`MiniAiCrmApplication` is the entry point). The project is currently a fresh skeleton with no domain code yet.
