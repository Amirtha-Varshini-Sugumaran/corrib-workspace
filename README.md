# corrib-workspace

The live engineering workspace for the [Corrib Career Simulator](https://claude.ai/artifact/Fe8FivifM6mYP1ycVCFBjR). Every ticket in Corrib's Work tab marked **LIVE** is done here, in real code, with real tests, Docker, CI and (local) AWS.

## Start (on your own laptop)

1. On GitHub, open this repository → **Code → Codespaces → Create codespace on main**. Java 21, Maven, Docker and the AWS CLI are installed automatically (first start: about 3 minutes).
2. In the terminal: `./corrib up` starts Postgres and LocalStack (local AWS).
3. Pick the ticket from Corrib, read it in `tickets/`, and work like at a company:

```bash
git switch -c feature/LL-41-quiet-hours
# write the code
cd liffey-labs/reminders-api && mvn -q test   # unit tests (JUnit 5, Mockito)
cd ../.. && ./corrib verify LL-41      # acceptance tests; prints a code for Seravyn
git add -A && git commit -m "LL-41: respect quiet hours"
git push -u origin HEAD                # then open a pull request on GitHub
```

4. Paste the code from `./corrib verify` into Seravyn. Merge the PR when CI is green.

Codespaces is free for 60 hours a month on a personal account. Stop the codespace when you finish (it stops by itself after 30 idle minutes).

## Tools (the same ones Irish companies use)

| Job | Tool | How |
|---|---|---|
| Java IDE | **IntelliJ IDEA** (Community is free) | On your laptop: install JetBrains Gateway, choose **GitHub Codespaces**, pick this codespace. Or clone the repo and open `liffey-labs/reminders-api/pom.xml` as a project. |
| Editor in the browser | **VS Code** | Codespaces opens VS Code with the Java and Spring Boot extensions already installed. |
| Build and tests | **Maven**, **JUnit 5**, **Mockito** | `mvn test`, or the green ▶ next to a test in IntelliJ / VS Code |
| Try the API | **Postman** (or `curl`) | `POST http://localhost:8080/v1/dev/token`, then use the token as a Bearer token |
| Database | **PostgreSQL** + **DBeaver** or IntelliJ's Database tool | `./corrib up`, then connect to `localhost:5432`, database `corrib`, user `corrib` |
| Containers | **Docker** | `docker build`, `docker run`, `docker compose` |
| Cloud | **AWS CLI** + LocalStack | `aws --endpoint-url http://localhost:4566 s3 ls` |
| Code review and CI | **GitHub** pull requests + **GitHub Actions** | every ticket ends with a PR and a green check |
| AI coding assistants | **GitHub Copilot Free**, **Claude**, **Codex** (own laptop only) | read `docs/ai-assisted-development.md`; LL-80 is a review of AI-written code |
| Diagrams | **Lucidchart** (free plan) or **diagrams.net** (free, no login) | architecture and sequence diagrams in PRs |
| Tickets | `tickets/` (written like **Jira** stories) | branch name and commit messages start with the ticket key |

## Services

| Company | Service | Stack | Tickets |
|---|---|---|---|
| Liffey Labs (startup) | `liffey-labs/reminders-api` | Java 21, Spring Boot, Spring Data JPA/Hibernate, H2/PostgreSQL, Maven, JUnit 5, Mockito, Docker, AWS SDK v2 S3 (LocalStack) | LL-41, LL-52, LL-53, LL-60, LL-61, LL-62, LL-70, LL-80 |
| Computer science foundations | `cs-foundations` | Plain Java 21, JUnit 5 (complexity, data structures, concurrency, OS, databases, distributed systems) | CS-1 to CS-6 |

## Commands

| Command | Does |
|---|---|
| `./corrib up` | Start Postgres and LocalStack |
| `./corrib verify <TICKET>` | Run that ticket's acceptance tests; print your Corrib code |
| `./corrib live LL-70` | Run the S3 export against LocalStack |
| `mvn spring-boot:run` (in the service folder) | Run the API on port 8080; test it with Postman or `curl` |
| `mvn spring-boot:run -Dspring-boot.run.profiles=postgres` | Run it against the Postgres from `./corrib up` |

## Honesty note

The companies and tickets are fictional training. On a CV this is a **project**, never employment.
