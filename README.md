# EatMe

EatMe tracks food inventory, expiry and consumption history. This monorepo
contains the Python backend and an offline Kotlin Android app.
See [Android setup](android/README.md) to build and run the app.

## Local development

Run these commands from the repository root on your current branch, including
`main` after pulling the latest changes. No separate worktree is required.

Install Python 3.13, [uv](https://docs.astral.sh/uv/) and Make, and start a
local PostgreSQL database. From the repository root, copy the example settings
and edit `.env` to match your local database credentials:

```sh
cp .env.example .env
```

The `backend-dev` and `backend-migrate` Make targets load `.env` automatically.
The file is ignored by Git; keep real credentials there, not in `.env.example`.

For the initial setup, install dependencies and create or update the database
schema:

```sh
make backend-sync
make backend-migrate
```

After that, start the API whenever you want to use it:

```sh
make backend-dev
```

Run `make backend-sync` again when dependencies change. Run
`make backend-migrate` on initial setup and after pulling changes that add or
update database migrations.

The API listens at <http://127.0.0.1:8000>. Open the interactive API docs at
<http://127.0.0.1:8000/docs> or check <http://127.0.0.1:8000/health>. Stop the
development server with Ctrl+C. `EATME_DATABASE_URL` is required when the API
handles database requests.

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
