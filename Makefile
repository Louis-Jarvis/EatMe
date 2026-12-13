.PHONY: backend-sync backend-dev backend-lint docs-serve docs-build

backend-sync:
	uv sync --project backend

backend-dev:
	@set -a; if [ -f .env ]; then . ./.env || exit; fi; set +a; uv run --project backend uvicorn eatme_backend.main:app --reload --reload-dir backend/src

backend-lint:
	uv run --project backend ruff check backend

docs-serve:
	uv run --group docs mkdocs serve

docs-build:
	uv run --group docs mkdocs build --strict

.PHONY: backend-test backend-migrate

backend-test:
	uv run --project backend pytest backend/tests

backend-migrate:
	@set -a; if [ -f .env ]; then . ./.env || exit; fi; set +a; cd backend && uv run alembic upgrade head

.PHONY: android-build android-test android-lint

android-build:
	cd android && ./gradlew assembleDebug

android-test:
	cd android && ./gradlew testDebugUnitTest

android-lint:
	cd android && ./gradlew lintDebug
