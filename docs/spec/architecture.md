# Architecture and development stages

## Development sequence

1. Build the Android foundation in Kotlin and Jetpack Compose, initially using
   a fake repository and navigation.
2. Complete the offline MVP with Room persistence, food management, expiry
   grouping and local reminders.
3. Develop the Python FastAPI backend using Pydantic, SQLAlchemy, Alembic and
   PostgreSQL, with automated tests.
4. Add container, Kubernetes and Helm deployment.
5. Introduce cloud synchronization and the associated authentication.

The backend and synchronization were deferred from the offline MVP. The current
repository also contains backend work started separately from the Android
sequence. Implementation status is tracked by the code and its tests.

## Backend and local development decisions

- Run PostgreSQL in Docker for backend development.
- Initially expose FastAPI only on localhost.
- Use environment variables and local `.env` files, with Pydantic Settings.
- Manage schema changes with SQLAlchemy and Alembic.
- Use a separate, isolated PostgreSQL test database. Exercise migrations and
  database behavior against PostgreSQL.
- Provide local automation and GitHub Actions. Publish backend images to GHCR.

## Local deployment plan

The selected first deployment environment is local Kubernetes, with Helm.
The learning plan uses a local cluster such as kind, with PostgreSQL in a
separate Helm release and persistent storage. FastAPI runs as a Kubernetes
Deployment, with Services providing network access. An Alembic Job runs after
the database is ready and before the API is deployed or upgraded. Start locally
with one database instance and one API replica.

Docker packages the backend; GitHub Actions builds and publishes its image to
GHCR. Helm charts, templates and values define the Kubernetes resources. Chart
versions and application versions are independent.

Backups, recovery, cloud hosting and production-specific settings require
further planning. Floci was discussed as a possible local AWS learning tool in
the hybrid Docker approach; it is not a requirement for the offline MVP.

Source: [deployment discussions](https://chatgpt.com/c/6ad2e427-fe34-83e8-8375-8f99889c7804).
