---
name: refresh-doc
description: Review and update repository Markdown documentation to match recent code, configuration, and behavior changes.
metadata:
  short-description: Keep Markdown docs current
---

# Refresh Markdown documentation

Use this skill after code or configuration changes, or when asked to check whether project documentation is current. Work from the actual diff and repository state, not assumptions about intended behavior.

## Workflow

1. Identify the changes being documented. Inspect the relevant diff, changed files, and any existing spec or acceptance criteria.
2. Find Markdown files that explain the affected behavior, setup, commands, architecture, API, or project decisions. Check root and component documentation, such as `README.md`, `docs/`, and component-specific guides. Follow repository-local documentation conventions.
3. Update documentation where the change makes existing instructions, examples, descriptions, or decisions inaccurate or incomplete. Keep edits focused and consistent with implemented behavior. Add new documentation only when readers need a new entry point or procedure.
4. Check links, command examples, names, and paths touched by the edits. Review the resulting Markdown diff alongside the code diff.
5. Report which docs changed and any documentation gap that needs a product decision or information unavailable from the repository.

Do not change code to make the documentation appear accurate. If implementation and spec disagree, report the discrepancy and use the implemented behavior unless the user specifies otherwise.
