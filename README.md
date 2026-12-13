# Mastering RESTful Web Services with Spring Boot, 2nd edition: companion code

Code for the book *Mastering RESTful Web Services with Spring Boot, Second Edition* by Aneesh Kumar.
Built on **Spring Boot 4.2.0** (Spring Framework 7). All modules compile and pass their tests (30 tests) with Maven on **Java 21**; Java 25 LTS is also a supported choice for Boot 4.

## Prerequisites
- JDK 21 or newer (check with `java -version`)
- Nothing else: the Maven wrapper (`./mvnw`, `mvnw.cmd` on Windows) downloads Maven.
- Optional: Docker, only for the MySQL profile and the Dockerfile (these two were not run by the author's automated build).

## Chapter to module map

| Chapters | Module | What it is |
|---|---|---|
| 3 | `ch03-hello` | First Spring Boot 4 REST app and test |
| 4-14 | `library-api` | The Library API: controllers, records, Jackson 3, validation, Problem Details, OpenAPI, JPA, Flyway, paging, API versioning, ETags, idempotency keys, file upload, CSV/XML, HATEOAS, rate limiting, Actuator |
| 15-16 | `secure-library-api` | HTTP Basic with users in a database (BCrypt), JWT login and validation, roles, method security, CORS |
| 17 | `library-client` | `RestClient`, declarative `@HttpExchange` client, `@Retryable` |
| 18 | tests in every module | JUnit, `MockMvcTester`, `RestTestClient`, `@DataJpaTest` |
| 20 | `library-api/Dockerfile`, `.github/workflows/ci.yml` | Packaging and CI |

## Run everything's tests
```bash
./mvnw verify
```

## Run a module
```bash
./mvnw -pl library-api spring-boot:run          # http://localhost:8080/swagger-ui.html, H2 console at /h2-console
./mvnw -pl secure-library-api spring-boot:run   # users: alice (USER) and bob (ADMIN), password "password" (demo only)
./mvnw -pl library-client spring-boot:run       # http://localhost:8081/report/1 (start library-api first)
```

## MySQL profile (optional)
```bash
cd library-api && cp .env.example .env && docker compose up -d
../mvnw -pl library-api spring-boot:run -Dspring-boot.run.profiles=mysql
```

## Security notes
No real secrets are stored in this repository. The demo JWT secret and demo password are development defaults; override them with `JWT_SECRET` and `SEED_PASSWORD` (see `secure-library-api/.env.example`).

## License
MIT, see `LICENSE`.
