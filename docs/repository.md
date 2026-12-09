# Repository decisions

| Decision | Accepted approach |
| --- | --- |
| REPO-001 | Monorepo for Android, backend, deployment and documentation |
| REPO-002 | Each component has its own build and dependency configuration |
| REPO-003 | Trunk based development |
| REPO-004 | Root Makefile for common commands |
| REPO-005 | Separate CI workflows for each component |
| REPO-006 | Independent SemVer releases for Android, backend and Helm |

Backend releases use tags such as `backend-v0.1.0`. Android and Helm will use
`android-v0.1.0` and `helm-backend-v0.1.0` respectively.

The backend uses FastAPI and Pydantic, with SQLAlchemy and Alembic for
PostgreSQL. The scaffold provides a health endpoint and migration wiring.
Inventory, expiry reminders, consumption history and cloud sync are application
work for later phases.
