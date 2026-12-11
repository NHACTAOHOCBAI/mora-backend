-- Run in psql after backing up both tables and stopping all old Spring instances.
-- Supply the verified schema with -v trace_schema=<schema>.
\set ON_ERROR_STOP on
BEGIN;
DROP TABLE IF EXISTS :"trace_schema".ai_trace_run RESTRICT;
DROP TABLE IF EXISTS :"trace_schema".ai_trace_setting RESTRICT;
COMMIT;
