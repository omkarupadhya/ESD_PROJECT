-- =====================================================================
--  Academic ERP  |  drop_tables.sql
--  Helper script to reset the schema (drops children before parents).
--      psql -U postgres -d academic_erp -f database/drop_tables.sql
-- =====================================================================

DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS placement;
DROP TABLE IF EXISTS organisations;
DROP TABLE IF EXISTS specialisation;
DROP TABLE IF EXISTS domains;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;
