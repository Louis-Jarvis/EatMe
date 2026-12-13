# Testing the EatMe API with Bruno

This collection sends requests to the local EatMe API and checks their responses.
It covers the health endpoint and the food lifecycle: create, read, replace,
check for duplicates, group by expiry, consume, restore, and delete.

## Before you start

1. Install and open [Bruno](https://www.usebruno.com/).
2. Start PostgreSQL and the API by following the repository's
   [local development guide](../../README.md#local-development). Keep the API
   running while you use the collection.
3. Open the `bruno/eatme-api` folder as a collection in Bruno.
4. Select the **Local** environment. It points to `http://127.0.0.1:8000`.
   If your API uses a different address, edit `baseUrl` in
   `environments/Local.bru`.

## Start the API locally

Run the backend Make targets from the repository root, the folder containing
`Makefile`. These commands work on `main` after this change is merged and you
have pulled the latest changes; no special branch or worktree is required.
If your terminal is in this collection folder (`bruno/eatme-api`), move to the
repository root:

```sh
cd ../..
```

On first setup, copy `.env.example` to `.env`, edit it with your local database
credentials, and start PostgreSQL as described in the
[local development guide](../../README.md#local-development). Then run:

```sh
make backend-sync
make backend-migrate
make backend-dev
```

For later sessions, run `make backend-dev`. Run `make backend-sync` again when
dependencies change, and `make backend-migrate` after pulling database migration
changes. Keep `make backend-dev` running while you send Bruno requests.

## Run the requests

Run the requests in sequence, from **Health** through **Delete test food**.
Each request has a response check, shown in Bruno's test results. The create
request saves the new food item's ID as a runtime variable; the following
requests use it. The final request deletes the test item created by the
collection.

The expiry groups request uses the `today` value in the **Local** environment.
Update it to today's date when checking expiry groups on another day.

You can also run a single request. Run **Create food** first before running any
request that uses `foodId`. If the sequence stops before **Delete test food**,
run that request after Create has set the ID, or delete the created item from
the API docs at <http://127.0.0.1:8000/docs>.
