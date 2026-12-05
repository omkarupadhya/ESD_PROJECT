-- =====================================================================
--  Academic ERP  |  Use case 1.1 : Student Admission
--  alter_tables.sql
--  Adds UNIQUE, CHECK and FOREIGN KEY constraints to the tables created
--  in create_tables.sql. Run this AFTER create_tables.sql:
--      psql -U postgres -d academic_erp -f database/alter_tables.sql
-- =====================================================================

-- ----------------------------- departments ---------------------------
ALTER TABLE departments
    ADD CONSTRAINT uk_departments_name      UNIQUE (name),
    ADD CONSTRAINT chk_departments_capacity CHECK (capacity > 0);

-- ----------------------------- employees -----------------------------
ALTER TABLE employees
    ADD CONSTRAINT uk_employees_email UNIQUE (email),
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- ----------------------------- domains -------------------------------
ALTER TABLE domains
    ADD CONSTRAINT uk_domains_program_batch UNIQUE (program, batch),
    ADD CONSTRAINT chk_domains_capacity     CHECK (capacity > 0),
    ADD CONSTRAINT chk_domains_batch        CHECK (batch BETWEEN 2000 AND 2099);

-- ----------------------------- specialisation ------------------------
ALTER TABLE specialisation
    ADD CONSTRAINT uk_specialisation_code UNIQUE (code);

-- ----------------------------- placement -----------------------------
ALTER TABLE placement
    ADD CONSTRAINT fk_placement_organisation
        FOREIGN KEY (organisation) REFERENCES organisations (id)
        ON UPDATE CASCADE ON DELETE CASCADE;

-- ----------------------------- students ------------------------------
ALTER TABLE students
    ADD CONSTRAINT uk_students_roll_number  UNIQUE (roll_number),
    ADD CONSTRAINT uk_students_email        UNIQUE (email),
    ADD CONSTRAINT chk_students_cgpa        CHECK (cgpa IS NULL OR (cgpa >= 0 AND cgpa <= 10)),
    ADD CONSTRAINT chk_students_credits     CHECK (total_credits >= 0),
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain) REFERENCES domains (domain_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    ADD CONSTRAINT fk_students_specialisation
        FOREIGN KEY (specialisation) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    ADD CONSTRAINT fk_students_placement
        FOREIGN KEY (placement_id) REFERENCES placement (id)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- Indexes on foreign-key columns (PostgreSQL does not create them automatically)
CREATE INDEX IF NOT EXISTS idx_employees_department    ON employees (department);
CREATE INDEX IF NOT EXISTS idx_placement_organisation  ON placement (organisation);
CREATE INDEX IF NOT EXISTS idx_students_domain         ON students (domain);
CREATE INDEX IF NOT EXISTS idx_students_specialisation ON students (specialisation);
CREATE INDEX IF NOT EXISTS idx_students_placement      ON students (placement_id);
