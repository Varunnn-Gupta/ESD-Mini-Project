-- insert_data.sql
-- Seed data. BEFORE RUNNING: replace the two REPLACE_ME emails with your real
-- Google accounts (keep your edited copy as db/insert_data.local.sql, which git ignores).
-- Role is decided from the department:  Accounts -> ADMIN,  Faculty -> USER.

INSERT INTO departments (name, capacity) VALUES
    ('Accounts', 10),
    ('Faculty',  50);

-- Accounts employee = admin login
INSERT INTO employees (first_name, last_name, email, title, department, base_salary)
SELECT 'Asha', 'Rao', 'REPLACE_ME_ADMIN_EMAIL@gmail.com', 'Accounts Officer', department_id, 60000.00
FROM departments WHERE name = 'Accounts';

-- Faculty = normal-user login (the first one) plus dummy colleagues
INSERT INTO employees (first_name, last_name, email, title, department, base_salary)
SELECT 'Vikram', 'Nair', 'REPLACE_ME_FACULTY_EMAIL@gmail.com', 'Professor', department_id, 150000.00
FROM departments WHERE name = 'Faculty';

INSERT INTO employees (first_name, last_name, email, title, department, base_salary)
SELECT t.first_name, t.last_name, t.email, t.title, d.department_id, t.base_salary
FROM departments d
JOIN (
    SELECT 'Meera'  AS first_name, 'Iyer'  AS last_name, 'meera.iyer@example.com'  AS email, 'Associate Professor' AS title, 120000.00 AS base_salary
    UNION ALL SELECT 'Rohan',  'Gupta', 'rohan.gupta@example.com',  'Assistant Professor',  95000.00
    UNION ALL SELECT 'Sneha',  'Menon', 'sneha.menon@example.com',  'Assistant Professor',  92000.00
    UNION ALL SELECT 'Arjun',  'Das',   'arjun.das@example.com',    'Professor',           145000.00
) t ON d.name = 'Faculty';
