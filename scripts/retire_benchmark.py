"""Inventory and retire the former RAG benchmark in a maintenance window."""

import argparse
import json
import os
import subprocess
from urllib.error import HTTPError
from urllib.request import Request, urlopen


COLLECTION = "mora_chunks_openai_v1"
DESCRIPTION = "Dedicated benchmark corpus"
PROTECTED_CONTENT = (
    "chat_messages", "ai_chat_turns", "study_sets", "space_invitations",
    "space_member_invitations", "space_members",
)


def sql(statement):
    result = subprocess.run(
        ["psql", "-X", "-w", "-v", "ON_ERROR_STOP=1", "-qAt", "-f", "-"],
        input=statement, capture_output=True, encoding="utf-8",
        env={**os.environ, "PGCLIENTENCODING": "UTF8"},
    )
    if result.returncode:
        raise RuntimeError(result.stderr.strip())
    return result.stdout.strip()


def rows(statement):
    return json.loads(sql(f"SELECT COALESCE(json_agg(row_data), '[]') FROM ({statement}) row_data;"))


def exists(table):
    return sql(f"SELECT to_regclass('public.{table}') IS NOT NULL;") == "t"


def inventory():
    if not exists("benchmark_dataset"):
        return []
    result = []
    seen_spaces = set()
    for dataset in rows("SELECT id, space_id, definition_json::json AS manifest FROM public.benchmark_dataset ORDER BY id"):
        space_id = dataset["space_id"]
        if type(space_id) is not int or space_id <= 0 or space_id in seen_spaces:
            raise RuntimeError(f"Invalid or duplicated Space ID on dataset {dataset['id']}")
        seen_spaces.add(space_id)
        manifest = dataset["manifest"]["documents"]
        allowed = {doc["documentId"]: doc["fileName"] for doc in manifest if doc["documentId"] is not None}
        if any(type(doc_id) is not int or doc_id <= 0 for doc_id in allowed):
            raise RuntimeError(f"Invalid document ID in Space {space_id} manifest")
        spaces = rows(f"SELECT name, description FROM public.spaces WHERE id = {space_id}")
        if spaces and spaces[0]["description"] != DESCRIPTION:
            raise RuntimeError(f"Space {space_id} no longer has the benchmark corpus marker")
        manifest_ids = ", ".join(map(str, allowed)) or "NULL"
        docs = rows(f"""
            SELECT id, name, space_id, storage_url,
                EXISTS (SELECT 1 FROM public.documents other
                        WHERE other.id <> doc.id AND other.storage_url = doc.storage_url) AS shared_object
            FROM public.documents doc WHERE space_id = {space_id} OR id IN ({manifest_ids})
            ORDER BY id
        """)
        for doc in docs:
            if (not spaces or doc["space_id"] != space_id or allowed.get(doc["id"]) != doc["name"]
                    or (doc["storage_url"] and doc["shared_object"])):
                raise RuntimeError(f"Space {space_id} has an unexpected document or shared object (document {doc['id']})")
        for table in PROTECTED_CONTENT:
            if exists(table) and sql(f"SELECT EXISTS (SELECT 1 FROM public.{table} WHERE space_id = {space_id});") == "t":
                raise RuntimeError(f"Space {space_id} contains additional data in {table}")
        result.append({
            "id": space_id, "name": spaces[0]["name"] if spaces else None,
            "manifest_ids": sorted(allowed), "documents": docs,
        })
    return result


def request(base, path, headers, method="GET", payload=None):
    encoded = None if payload is None else json.dumps(payload).encode("utf-8")
    req = Request(base.rstrip("/") + path, data=encoded, method=method,
                  headers={**headers, "Content-Type": "application/json"})
    try:
        with urlopen(req, timeout=60) as response:
            body = response.read()
            return json.loads(body) if body else None
    except HTTPError as error:
        raise RuntimeError(f"{method} {path} failed with HTTP {error.code}") from None


def vector_filter(space, exclude_manifest=False):
    match_space = {"key": "space_id", "match": {"value": space["id"]}}
    selector = {"must": [match_space]}
    if exclude_manifest and space["manifest_ids"]:
        selector["must_not"] = [{"key": "document_id", "match": {"any": space["manifest_ids"]}}]
    return selector


def remove_corpus(args, spaces):
    if not spaces:
        return
    qdrant_key = os.getenv("MORA_RETIRE_QDRANT_KEY")
    qdrant_headers = {"api-key": qdrant_key} if qdrant_key else {}
    space_headers = {}
    if any(space["name"] is not None for space in spaces):
        space_headers["Authorization"] = "Bearer " + os.environ["MORA_RETIRE_ADMIN_TOKEN"]
        if not args.backend_url:
            raise RuntimeError("--backend-url is required for existing Spaces")
    if not args.qdrant_url:
        raise RuntimeError("--qdrant-url is required for benchmark datasets")
    collections = request(args.qdrant_url, "/collections", qdrant_headers)["result"]["collections"]
    indexed = any(item["name"] == COLLECTION for item in collections)
    points = f"/collections/{COLLECTION}/points"

    def count(selector):
        if not indexed:
            return 0
        return request(args.qdrant_url, points + "/count", qdrant_headers, "POST",
                       {"filter": selector, "exact": True})["result"]["count"]

    object_keys = {}
    for space in spaces:
        space_id = space["id"]
        document_ids = {doc["id"] for doc in space["documents"]}
        if space["name"] is not None:
            detail = request(args.backend_url, f"/api/admin/spaces/{space_id}", space_headers)["result"]
            if (detail["space"]["id"] != space_id or detail["space"]["name"] != space["name"]
                    or detail["description"] != DESCRIPTION or detail["members"]
                    or {doc["id"] for doc in detail["documents"]} != document_ids):
                raise RuntimeError(f"Backend and database disagree on Space {space_id}")
        if count(vector_filter(space, exclude_manifest=True)):
            raise RuntimeError(f"Space {space_id} has vector points outside its manifest")
        keys = []
        for doc in space["documents"]:
            if not doc["storage_url"]:
                continue
            if not all((args.r2_public_url, args.r2_endpoint, args.r2_bucket)):
                raise RuntimeError("R2 options are required for uploaded documents")
            prefix = args.r2_public_url.rstrip("/") + "/"
            key = doc["storage_url"].removeprefix(prefix)
            if key == doc["storage_url"] or not key or "/" in key:
                raise RuntimeError(f"Unexpected R2 path on document {doc['id']}")
            keys.append(key)
        object_keys[space_id] = keys

    for space in spaces:
        space_id = space["id"]
        selector = vector_filter(space)
        if indexed and count(selector):
            request(args.qdrant_url, points + "/delete?wait=true", qdrant_headers, "POST", {"filter": selector})
            if count(selector):
                raise RuntimeError(f"Failed to remove all vector points for Space {space_id}")
        # Space deletion can swallow R2 errors. Delete explicitly first so a
        # transient failure leaves the database object keys available for retry.
        for key in object_keys[space_id]:
            subprocess.run(
                ["aws", "--endpoint-url", args.r2_endpoint, "--no-cli-pager", "s3api", "delete-object",
                 "--bucket", args.r2_bucket, "--key", key], check=True, capture_output=True,
            )
        if space["name"] is not None:
            request(args.backend_url, f"/api/spaces/{space_id}", space_headers, "DELETE")
            if sql(f"SELECT EXISTS (SELECT 1 FROM public.spaces WHERE id = {space_id});") != "f":
                raise RuntimeError(f"Space {space_id} still exists in the target database")


def drop_schema():
    guard = ""
    if exists("benchmark_dataset"):
        guard = """
        LOCK TABLE public.benchmark_dataset IN ACCESS EXCLUSIVE MODE;
        DO $guard$ BEGIN
            IF EXISTS (SELECT 1 FROM public.benchmark_dataset d JOIN public.spaces s ON s.id = d.space_id) THEN
                RAISE EXCEPTION 'Benchmark Spaces still exist';
            END IF;
        END $guard$;
        """
    history = ""
    if exists("ai_settings_history"):
        history = """
        DELETE FROM public.ai_settings_history
        WHERE changes_json::jsonb @> '[{"group":"BENCHMARK"}]'
            AND NOT EXISTS (SELECT 1 FROM jsonb_array_elements(changes_json::jsonb) AS items(entry)
                            WHERE entry->>'group' IS DISTINCT FROM 'BENCHMARK');
        UPDATE public.ai_settings_history
        SET changes_json = (SELECT COALESCE(jsonb_agg(entry ORDER BY position), '[]'::jsonb)
            FROM jsonb_array_elements(changes_json::jsonb) WITH ORDINALITY AS items(entry, position)
            WHERE entry->>'group' IS DISTINCT FROM 'BENCHMARK')::text
        WHERE changes_json::jsonb @> '[{"group":"BENCHMARK"}]';
        """
    sql(f"""
        BEGIN;
        {guard}
        {history}
        DROP TABLE IF EXISTS public.benchmark_sample, public.benchmark_run,
            public.benchmark_question, public.benchmark_dataset;
        ALTER TABLE IF EXISTS public.ai_runtime_config
            DROP COLUMN IF EXISTS encrypted_benchmark_api_key,
            DROP COLUMN IF EXISTS benchmark_key_fingerprint,
            DROP COLUMN IF EXISTS benchmark_judge_model,
            DROP COLUMN IF EXISTS benchmark_judge_embedding_model;
        COMMIT;
    """)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apply", action="store_true", help="Delete the inventoried corpus and schema")
    for option in ("backend-url", "qdrant-url", "r2-public-url", "r2-endpoint", "r2-bucket"):
        parser.add_argument("--" + option)
    args = parser.parse_args()
    try:
        for variable in ("PGHOST", "PGPORT", "PGDATABASE", "PGUSER"):
            if not os.getenv(variable):
                raise RuntimeError(f"Set {variable} explicitly")
        print(sql("SELECT current_database() || ' @ ' || inet_server_addr() || ':' || inet_server_port();"))
        spaces = inventory()
        print(json.dumps([{"space": s["id"], "name": s["name"], "documents": s["manifest_ids"]}
                          for s in spaces], ensure_ascii=True))
        if args.apply:
            remove_corpus(args, spaces)
            drop_schema()
            print("Corpus and schema cleanup complete.")
    except (RuntimeError, KeyError, ValueError, OSError, subprocess.CalledProcessError) as error:
        parser.exit(1, f"{error}\n")


if __name__ == "__main__":
    main()
