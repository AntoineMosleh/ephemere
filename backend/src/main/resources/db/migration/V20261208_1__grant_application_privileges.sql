-- Run by ephemere_migration, owner of the schema (ADR 0015, least privilege).
-- The application account may only read and write data: never create, alter or drop anything.
GRANT USAGE ON SCHEMA ephemere TO ephemere_app;

-- Applies to every table and sequence that later migrations will create.
ALTER DEFAULT PRIVILEGES IN SCHEMA ephemere
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO ephemere_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA ephemere
    GRANT USAGE, SELECT ON SEQUENCES TO ephemere_app;
