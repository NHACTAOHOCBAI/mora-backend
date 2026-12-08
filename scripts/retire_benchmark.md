# Retire the RAG v1 benchmark

Use Python 3.10+, the PostgreSQL client `psql`, and AWS CLI v2 if the corpus contains uploaded objects. Set `PGHOST`, `PGPORT`, `PGDATABASE` and `PGUSER` for the target database and configure PostgreSQL authentication separately.

Run a read-only PostgreSQL inventory from the backend directory.

```text
python scripts/retire_benchmark.py
```

Check the database identity and listed Space/document IDs. Stop the old release and pause other writers and user traffic for the maintenance window. Keep the backend Space API available on the new release and the target Qdrant server available. Restart the AI service after cleanup to clear any cached retrieval state.

Set `MORA_RETIRE_ADMIN_TOKEN` to an admin token for the target backend, `MORA_RETIRE_QDRANT_KEY` if Qdrant requires authentication, and AWS CLI credentials for the target R2 bucket. Verify that all service URLs and the bucket belong to the same deployment, then apply.

```text
python scripts/retire_benchmark.py --apply --backend-url BACKEND_URL --qdrant-url QDRANT_URL --r2-endpoint R2_ENDPOINT --r2-bucket R2_BUCKET --r2-public-url R2_PUBLIC_URL
```

R2 arguments are required when the inventory finds uploaded files. If the script stops, resolve the reported issue and rerun the inventory before applying again. The benchmark tables remain available for retries until the corpus cleanup succeeds. Superseded benchmark settings history is removed while chat and pricing entries in mixed records are preserved.
