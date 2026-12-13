---
name: build
description: Implement a requested feature or fix in an isolated Git worktree, using the PR description or an available spec as the implementation brief.
metadata:
  short-description: Build a change in a worktree
---

# Build in a worktree

Use this skill when asked to implement code changes, especially work intended for a pull request. The result is a focused change in its own worktree, with the source brief and verification summarized for review.

## Workflow

1. **Find the brief.** Use the user's request and any PR description, linked issue details already provided, or relevant repository spec/docs as the source of truth. Inspect the repo's `AGENTS.md` files and current Git state. If no adequate spec exists, derive concrete acceptance criteria from the request. Ask a concise question only when a product or API decision blocks implementation; otherwise make a small, documented assumption.
2. **Prepare an isolated worktree.** Choose a short, descriptive branch name from the task. Check existing branches and worktrees first. Create a new branch from the requested base (normally the current PR base or the repository's default branch). Always put the worktree directory directly beside the primary checkout, at the same filesystem level. For a checkout named `EatMe` and branch `feat-expiry-alerts`, use a sibling path such as `../EatMe-feat-expiry-alerts`. Do not place worktrees inside a nested worktree parent directory. Do not reuse or overwrite an existing branch or worktree. If the branch already exists, add a worktree from it only when it is clearly the requested task branch; otherwise choose a distinct name.
3. **Implement the brief.** Work only in the new worktree. Read the relevant code and follow local conventions. Keep the diff scoped to the acceptance criteria. Update docs or configuration when required by the behavior. Do not commit, push, publish, or open a PR unless asked.
4. **Refresh the docs.** Use the `refresh-doc` skill to review the implementation diff and update any Markdown documentation made stale or incomplete by the change. Include documentation in the same focused change.
5. **Verify the change.** Identify the repository's relevant checks and run focused tests, linters, or build steps for the changed component. If checks cannot run, report the exact blocker. Review the final code and documentation diff for scope, correctness, and accidental files.
6. **Hand off clearly.** Report the worktree path and branch, summarize the implementation against the brief, list checks and their outcomes, and call out any assumptions or remaining decisions. Leave the worktree ready for review.

## Worktree details

- Keep the primary checkout untouched; do not stash, reset, or modify its existing work.
- The worktree path must be a direct sibling of the primary checkout: `../<repo-name>-<branch-slug>`. The parent is the existing directory that contains the primary checkout. Check that the exact target path is unused before running `git worktree add`.
- Preserve the requested base when one is specified. When it is not, inspect the repository's branch and remote configuration to select the intended default branch; do not silently base the work on an unrelated feature branch.
- If worktree creation fails because the base or branch is unavailable, inspect the Git state and report the issue rather than removing or repointing existing work.
