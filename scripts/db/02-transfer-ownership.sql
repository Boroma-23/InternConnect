-- Transfers ownership of InternConnect schema objects to the backend role.
-- Changes ownership metadata only; it does not modify application rows.
-- Run only after taking a Neon restore point/branch.
-- Set app_role to the exact SPRING_DATASOURCE_USERNAME used by Render.
-- Run as the current owner of the objects (or a suitably privileged role).

BEGIN;

DO $$
DECLARE
    app_role text := 'REPLACE_WITH_SPRING_DATASOURCE_USERNAME';
    obj record;
    current_owner text;
    moved int := 0;
BEGIN
    IF app_role = 'REPLACE_WITH_SPRING_DATASOURCE_USERNAME' THEN
        RAISE EXCEPTION 'Edit app_role in this script before running it.';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = app_role) THEN
        RAISE EXCEPTION 'Role % does not exist.', app_role;
    END IF;

    -- PostgreSQL 16+ requires membership in the new owner role.
    IF current_setting('server_version_num')::int >= 160000
       AND NOT pg_has_role(current_user, app_role, 'SET') THEN
        BEGIN
            EXECUTE format('GRANT %I TO %I WITH SET TRUE, INHERIT FALSE', app_role, current_user);
        EXCEPTION WHEN insufficient_privilege THEN
            RAISE EXCEPTION
                'Cannot grant membership in %. Run as a role authorized to grant it, '
                'or configure the backend to connect as the current object owner.',
                app_role;
        END;
    ELSIF current_setting('server_version_num')::int < 160000
       AND NOT pg_has_role(current_user, app_role, 'MEMBER') THEN
        BEGIN
            EXECUTE format('GRANT %I TO %I', app_role, current_user);
        EXCEPTION WHEN insufficient_privilege THEN
            RAISE EXCEPTION
                'Cannot grant membership in %. Run as a role authorized to grant it, '
                'or configure the backend to connect as the current object owner.',
                app_role;
        END;
    END IF;

    EXECUTE format('GRANT USAGE, CREATE ON SCHEMA %I TO %I', current_schema(), app_role);

    FOR obj IN
        SELECT c.relname, c.relkind, pg_get_userbyid(c.relowner) AS owner
        FROM pg_class c
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = current_schema()
          AND c.relkind IN ('r', 'p', 'S', 'v', 'm')
        ORDER BY CASE c.relkind WHEN 'r' THEN 0 WHEN 'p' THEN 0 WHEN 'S' THEN 1 ELSE 2 END, c.relname
    LOOP
        CONTINUE WHEN obj.owner = app_role;
        EXECUTE format(
            'ALTER %s %I.%I OWNER TO %I',
            CASE obj.relkind WHEN 'S' THEN 'SEQUENCE' WHEN 'v' THEN 'VIEW'
                             WHEN 'm' THEN 'MATERIALIZED VIEW' ELSE 'TABLE' END,
            current_schema(), obj.relname, app_role
        );
        moved := moved + 1;
    END LOOP;

    RAISE NOTICE 'Transferred ownership of % object(s) to %.', moved, app_role;
END
$$;

COMMIT;

-- Verify ownership after the transfer.
SELECT c.relname AS object, pg_get_userbyid(c.relowner) AS owner
FROM pg_class c
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = current_schema()
  AND c.relkind IN ('r', 'p', 'S', 'v', 'm')
ORDER BY owner, object;
