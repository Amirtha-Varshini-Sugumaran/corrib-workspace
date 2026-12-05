# corrib-workspace

The live engineering workspace for the [Corrib Career Simulator](https://claude.ai/artifact/Fe8FivifM6mYP1ycVCFBjR). Every ticket in Corrib's Work tab marked **LIVE** is done here, in real code, with real tests, Docker, CI and (local) AWS.

## Start (on your own laptop)

1. On GitHub, open this repository → **Code → Codespaces → Create codespace on main**. Java 21, Python 3.12, Node 22, Docker and the AWS CLI are installed automatically (first start: about 3 minutes).
2. In the terminal: `./corrib up` starts Postgres and LocalStack (local AWS).
3. Pick the ticket from Corrib, read it in `tickets/`, and work like at a company:

```bash
git switch -c feature/LL-41-quiet-hours
# write the code
cd liffey-labs/reminders-api && pytest -q tests/unit
cd ../.. && ./corrib verify LL-41      # prints a code for Corrib
git add -A && git commit -m "LL-41: respect quiet hours"
git push -u origin HEAD                # then open a pull request on GitHub
```

4. Paste the code from `./corrib verify` into Corrib. Merge the PR when CI is green.

Codespaces is free for 60 hours a month on a personal account. Stop the codespace when you finish (it stops by itself after 30 idle minutes).

## Services

| Company | Service | Stack | Tickets |
|---|---|---|---|
| Liffey Labs (startup) | `liffey-labs/reminders-api` | Python, FastAPI, pytest, Docker, S3 (LocalStack) | LL-41, LL-52, LL-53, LL-60, LL-61, LL-62, LL-70 |
| Meridian Payments | `meridian/leave-service` | Java 21, Spring Boot, Postgres | coming next |
| Docklands Data | `docklands/storefront` | React, Node, dbt | coming next |
| Atlantic Card Services | `atlantic/payments` | Spring Boot, Postgres, fraud model, RAG | coming next |

## Commands

| Command | Does |
|---|---|
| `./corrib up` | Start Postgres and LocalStack |
| `./corrib verify <TICKET>` | Run that ticket's acceptance tests; print your Corrib code |
| `./corrib live LL-70` | Run the S3 export against LocalStack |
| `uvicorn app.main:app --reload` (in the service folder) | Run the API; open the forwarded port, then `/docs` |

## Honesty note

The companies and tickets are fictional training. On a CV this is a **project**, never employment.
