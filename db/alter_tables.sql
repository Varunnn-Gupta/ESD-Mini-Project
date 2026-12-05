-- alter_tables.sql
-- Constraints and indexes added after the tables exist.
-- Run after create_tables.sql. MySQL 8.0.16+ enforces CHECK constraints.

ALTER TABLE departments
    ADD CONSTRAINT chk_departments_capacity CHECK (capacity > 0);

ALTER TABLE employees
    ADD CONSTRAINT chk_employees_base_salary CHECK (base_salary >= 0);

ALTER TABLE employee_salary
    ADD CONSTRAINT chk_employee_salary_amount CHECK (amount > 0),
    ADD CONSTRAINT chk_employee_salary_pay_month
        CHECK (pay_month REGEXP '^[0-9]{4}-(0[1-9]|1[0-2])$');

CREATE INDEX idx_employees_department ON employees (department);
CREATE INDEX idx_employee_salary_pay_month ON employee_salary (pay_month);
