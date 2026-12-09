# EatMe

EatMe tracks food inventory, expiry and consumption history. This monorepo
contains the Python backend scaffold and a reserved directory for the Kotlin
Android app.

## Local development

Install Python 3.13, uv and Make. Run these commands from the repository root.

```sh
make backend-sync
make backend-dev
```

Visit [API docs](http://127.0.0.1:8000/docs) or
[the health endpoint](http://127.0.0.1:8000/health). The health endpoint only
checks that the API process can respond. PostgreSQL is optional for startup.

For future migrations, set `EATME_DATABASE_URL` to a PostgreSQL connection URL
using the `postgresql+psycopg` scheme. Run `uv run alembic upgrade head` from
`backend/` once there are migrations to apply.

Run `make docs-serve` to view the project documentation.

## Inventory backend

Set `EATME_DATABASE_URL` to your PostgreSQL URL, for example
`postgresql+psycopg://eatme:password@localhost:5432/eatme`.
Run `make backend-migrate`, then `make backend-dev`.

The API at `/api/v1/foods` supports creation, listing, detail, full replacement
with PUT, and permanent deletion. Optional fields omitted from PUT become null.
Use `/{id}/consume` and `/{id}/restore` to change consumption state.

Use `/duplicates?name=Milk&expiry_date=2026-12-10` before creation to support
the duplicate warning. Creation permits separate duplicate entries.
Use `/groups?today=2026-12-09` for expiry groups based on the device's local date.
Listing defaults to active food, supports `consumed=true`, and accepts
`limit` (1–500) and `offset`.

This API currently supports local development without authentication.
Device reminders and cloud synchronization require subsequent integration.
Run `make backend-test` for the inventory behavior tests. These tests use
SQLite and do not validate PostgreSQL migrations or locking behavior.
