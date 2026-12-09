---
name: conventional-commit
description: Draft or review Conventional Commit messages for EatMe, and use the format when asked to create a Git commit in this repo.
---

# Conventional commits for EatMe

Inspect `git status --short` and `git diff --cached` when writing for staged changes. For a draft about unstaged work, inspect the relevant working-tree changes and read any relevant untracked files. On the first commit, `git diff --cached` works without `HEAD`.

Use the [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/) format `type(scope): summary`. Use a lowercase type and a concise imperative summary. Choose `feat` for new behavior, `fix` for a bug fix, or another type that expresses the main intent, such as `docs`, `test`, `ci`, `build`, `refactor`, or `chore`.

Prefer `backend`, `android`, or `helm` for a change specific to one of EatMe's independently versioned components. Omit the optional scope when the change applies across the repo and no single scope fits.

Leave a blank line before an optional body or footer. Use the body to explain why when the summary alone is insufficient. Signal a breaking change with `!` immediately before the colon or with a `BREAKING CHANGE:` footer. Explain the incompatibility and include any migration step readers need.

```text
fix(backend): reject negative inventory counts
docs: document local development setup
```

For a message-only request, return the proposed message. When asked to commit, stage only the intended changes, verify the staged diff, and commit that snapshot. If existing staged changes cannot be separated confidently from the requested work, ask before committing.
