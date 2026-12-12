# Security decisions

These decisions describe the intended architecture. The current state of
implementation must be checked in the code and deployment configuration.

| Decision | Agreed approach | Rationale | Alternatives to revisit |
| --- | --- | --- | --- |
| Authentication | No authentication for the offline MVP; add it when cloud sync is introduced | Keep the local MVP simple while protecting synchronized user data | Authentication earlier in development |
| API security | HTTPS, Pydantic validation, safe errors and basic rate limiting; add authentication and user-scoped authorization with cloud sync | Protect network traffic, validate input and restrict access to each user's data | More advanced gateway and security controls as needs grow |
| Secrets | Local `.env` files and Pydantic Settings; Kubernetes Secrets with access controls. Never commit secrets to Git or Helm values | Keep credentials out of source and configure each environment separately | External secrets manager |
| Infrastructure | Non-root containers, minimal images, vulnerability scanning, private PostgreSQL, least-privilege RBAC, restrictive pod security, secure GitHub Actions, backups and updates | Establish a practical security baseline for deployment | More advanced infrastructure controls as needs grow |

The offline MVP decision does not establish that an unauthenticated API is
suitable for public exposure. The backend's initial access decision is
localhost only. Backup automation and recovery details remain open.

Source: [security decisions](https://chatgpt.com/c/6adc18a6-738c-83e8-b3ba-20bb5b2568ef).
