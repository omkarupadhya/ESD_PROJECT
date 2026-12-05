-- =====================================================================
--  Academic ERP  |  create_database.sql
--  Run ONCE, connected to the default "postgres" database:
--      psql -U postgres -f database/create_database.sql
--  (pgAdmin: right-click Databases -> Create -> Database... -> academic_erp)
-- =====================================================================

CREATE DATABASE academic_erp
    WITH ENCODING = 'UTF8'
    TEMPLATE = template0;
