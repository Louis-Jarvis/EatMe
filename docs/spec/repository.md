# Repository decisions

| ID | Decision | Rationale | Alternative to revisit |
| --- | --- | --- | --- |
| REPO-001 | Monorepo | Keep related components and shared documentation together | Separate repositories |
| REPO-002 | Component-based structure | Let Android, backend and infrastructure use their own tooling | Organize primarily by technical layer |
| REPO-003 | Trunk-based development | Keep integration frequent and branches short-lived | Longer-lived development branches |
| REPO-004 | Root Makefile with component-specific tooling | Provide common entry points while retaining component tools | Other task runners or component-only commands |
| REPO-005 | Separate component CI/CD workflows | Run relevant checks independently | A unified workflow |
| REPO-006 | Independent component SemVer | Allow Android, backend and Helm to release independently | One version for the whole product |

Documentation uses MkDocs Material and Markdown in the repository. Versioned
documentation publishing with `mike` is a future enhancement.

Example release tags are `android-v0.1.0`, `backend-v0.1.0` and
`helm-backend-v0.1.0`. Backend images should have traceable version and
commit-based tags. Chart `version` and `appVersion` serve different purposes.

Alternatives are retained as open items for later review.

Source: [repository decisions](https://chatgpt.com/c/6adc19f0-d2f0-83e8-bb5d-ff8af1c0947a).
