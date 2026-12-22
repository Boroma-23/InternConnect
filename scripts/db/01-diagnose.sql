-- Read-only diagnostics for the Flyway "must be owner of table users" failure.
-- Safe to run as any role (Neon SQL Editor or psql). Changes nothing.

SELECT current_user AS connected_role, current_database() AS database, current_schema() AS schema;

-- Migration history. PostgreSQL transactional failures are normally rolled back
-- and are not recorded as failed rows.
SELECT installed_rank, version, description, success, installed_by, installed_on
FROM flyway_schema_history
ORDER BY installed_rank;

-- Owner of application tables, sequences and views in the active schema.
SELECT c.relname AS object,
       CASE c.relkind WHEN 'r' THEN 'table' WHEN 'p' THEN 'table'
                      WHEN 'S' THEN 'sequence' WHEN 'v' THEN 'view'
                      WHEN 'm' THEN 'matview' END AS kind,
       pg_get_userbyid(c.relowner) AS owner
FROM pg_class c
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = current_schema()
  AND c.relkind IN ('r', 'p', 'S', 'v', 'm')
ORDER BY owner, kind, object;

-- Whether V5's column already exists.
SELECT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = current_schema()
      AND table_name = 'users'
      AND column_name = 'must_change_password'
) AS v5_column_present;

-- V6's partial unique index can fail if duplicate OPEN reports exist.
SELECT reporter_id, target_type, target_id, COUNT(*) AS open_duplicates
FROM reports
WHERE status = 'OPEN'
GROUP BY reporter_id, target_type, target_id
HAVING COUNT(*) > 1;
