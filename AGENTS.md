# Agent guidance

## Repository context

- EatMe is a monorepo. Keep backend, Android, deployment, and documentation changes within their component boundaries.
- Read `docs/repository.md` for accepted architecture and release decisions, and `README.md` for local development basics.
- The Android directory is currently reserved for the Kotlin and Jetpack Compose app; avoid assuming application code exists there.

## Local commands

- Run backend lint with `make backend-lint` from the repository root.
- Run the strict documentation build with `make docs-build` from the repository root.
- Backend dependencies and development commands are documented in `README.md`; use the `backend/` project configuration for backend-specific tooling.

## Changes

- Keep changes focused on the request and update Markdown documentation when behavior, setup, or project decisions change.
- Follow existing component conventions and the root `Makefile` for common commands.
- Do not commit, push, or publish changes unless the user asks.

## Git conventions

- Name branches `<type>/<short-kebab-description>`, using a Conventional Commit type such as `feat`, `fix`, `docs`, or `chore` (for example, `docs/build-skills`).
- Format every commit message as a Conventional Commit, `type(scope): summary` (scope is optional). Follow `skills/conventional-commit/SKILL.md`.

## Skills

- Use `skills/build/SKILL.md` for implementing requested changes in a dedicated worktree.
- Use `skills/refresh-doc/SKILL.md` after code or configuration changes to keep Markdown documentation current.
- Use `skills/conventional-commit/SKILL.md` when drafting or creating Conventional Commits for this repository.
