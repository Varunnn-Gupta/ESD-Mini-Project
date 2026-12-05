-- alter_tables.sql
-- Constraints and indexes added after the tables exist.
-- Run after create_tables.sql. MySQL 8.0.16+ enforces CHECK constraints.

ALTER TABLE department
    ADD CONSTRAINT chk_department_capacity CHECK (capacity > 0);

ALTER TABLE employee
    ADD CONSTRAINT chk_employee_base_salary CHECK (base_salary >= 0);

ALTER TABLE salary_disbursement
    ADD CONSTRAINT chk_disbursement_amount CHECK (amount > 0),
    ADD CONSTRAINT chk_disbursement_pay_month
        CHECK (pay_month REGEXP '^[0-9]{4}-(0[1-9]|1[0-2])$');

CREATE INDEX idx_employee_department ON employee (department_id);
CREATE INDEX idx_disbursement_pay_month ON salary_disbursement (pay_month);
