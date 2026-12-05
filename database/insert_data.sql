-- =====================================================================
--  Academic ERP  |  Use case 1.1 : Student Admission
--  insert_data.sql
--  Seed (master) data. Run this AFTER alter_tables.sql:
--      psql -U postgres -d academic_erp -f database/insert_data.sql
--
--  !!! IMPORTANT !!!
--  Replace  your.admin.email@gmail.com  below with the Google account
--  you will use to log in as ADMIN. Use a DIFFERENT Google account for
--  the Normal User (student) login.
-- =====================================================================

-- ----------------------------- departments ---------------------------
INSERT INTO departments (name, capacity) VALUES
    ('Admin',     10),
    ('Accounts',  10),
    ('Outreach',  10),
    ('Estate',    10);

-- ----------------------------- employees -----------------------------
-- An employee of the Admin department logs in with Google and gets ROLE_ADMIN.
INSERT INTO employees (first_name, last_name, email, title, photograph_path, department)
VALUES ('ERP', 'Admin', 'ocarm153@@gmail.com', 'Admission Officer', NULL,
        (SELECT department_id FROM departments WHERE name = 'Admin'));

-- ----------------------------- domains -------------------------------
-- Roll-number prefix is derived from the program:
--   iMTech -> IMT , MTech -> MT , MS -> MS , PhD -> PH
-- Roll number = prefix + batch + 3-digit sequence  (e.g. IMT2024001)
INSERT INTO domains (program, batch, capacity, qualification) VALUES
    ('iMTech CSE',        2024, 120, '12th standard with Physics, Chemistry and Mathematics'),
    ('iMTech ECE',        2024,  60, '12th standard with Physics, Chemistry and Mathematics'),
    ('MTech CSE',         2024, 150, 'B.E./B.Tech in CSE/IT or equivalent with valid GATE score'),
    ('MTech ECE',         2024,  40, 'B.E./B.Tech in ECE/EEE or equivalent with valid GATE score'),
    ('MS by Research CSE',2024,  30, 'B.E./B.Tech or M.Sc. with research aptitude'),
    -- PhD CSE has a small capacity (2) to demonstrate the "domain full" error
    ('PhD CSE',           2024,   2, 'M.Tech/M.E./MS in a relevant discipline');

-- ----------------------------- specialisation ------------------------
INSERT INTO specialisation (code, name, description, year, credits_required) VALUES
    ('TS', 'Theory & Systems',    'Algorithms, systems and theory of computing', 2024, 20),
    ('DS', 'Data Science',        'Machine learning, data analytics and AI',     2024, 20),
    ('NC', 'Networking & Comm.',  'Computer networks and communication systems', 2024, 20),
    ('VD', 'VLSI Design',         'VLSI and embedded systems design',            2024, 20);
