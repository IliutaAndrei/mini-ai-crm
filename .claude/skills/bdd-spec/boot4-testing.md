# Testing on Spring Boot 4.2 (verified in this project)

## Versions
- Cucumber **8.1.0**, imported through `io.cucumber:cucumber-bom`. It is built on Spring 7.0 and JUnit 6.1, matching Boot 4.2 (Spring 7.1, JUnit 6.1.3). Cucumber 7.x targets Spring 6: do not use it.
- Test modules: `cucumber-java`, `cucumber-spring`, `cucumber-junit-platform-engine`, plus `org.junit.platform:junit-platform-suite` (version managed by Boot).

## Imports that moved in Boot 4
| Class | Boot 4 package |
|---|---|
| `AutoConfigureMockMvc` | `org.springframework.boot.webmvc.test.autoconfigure` |
| `DataJpaTest` | `org.springframework.boot.data.jpa.test.autoconfigure` |
| `AutoConfigureTestDatabase` | `org.springframework.boot.jdbc.test.autoconfigure` |
| `JsonMapper` (Jackson 3) | `tools.jackson.databind.json` (not `com.fasterxml.jackson.databind`) |

Jackson annotations remain `com.fasterxml.jackson.annotation`.

## Starters
Each Boot 4 starter has its own test starter (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, ...). Add the matching test starter when a test needs a slice.

## If an import is unknown
Do not guess from Boot 3 memory. Find the class in the jar:
`unzip -l ~/.m2/repository/org/springframework/boot/<module>/4.2.0/<module>-4.2.0.jar | grep <ClassName>`
