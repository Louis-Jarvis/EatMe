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
