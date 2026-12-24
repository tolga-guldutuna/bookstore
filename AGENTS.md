# Bookstore instructions

- Java 8, Spring Boot 2.1 and JUnit 4. Run `mvn clean verify` with JDK 8.
- Tests use in-memory H2 through `src/test/resources/application.yaml`. Never point them at an existing MySQL database.
- The search and sold-count queries in `BookRepository` are native MySQL. The H2 tests do not cover them; check changes on a disposable MySQL container.
- This is a fork. Keep the original attribution.
