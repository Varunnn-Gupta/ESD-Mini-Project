-- create_tables.sql
-- Academic ERP 6.4 : Faculty Disburse Salary
-- Table and column names follow the shared Academic-ERP schema (departments, employees, employee_salary).
-- Run: mysql -u esd_user -p salary_db < create_tables.sql

CREATE TABLE IF NOT EXISTS departments (
    department_id  INT            NOT NULL AUTO_INCREMENT,
    name           VARCHAR(100)   NOT NULL,
    capacity       INT            NOT NULL,
    CONSTRAINT pk_departments PRIMARY KEY (department_id),
    CONSTRAINT uq_departments_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employees (
    employee_id      INT            NOT NULL AUTO_INCREMENT,
    first_name       VARCHAR(100)   NOT NULL,
    last_name        VARCHAR(100)   NOT NULL,
    email            VARCHAR(255)   NOT NULL,
    title            VARCHAR(100),
    photograph_path  VARCHAR(255),
    department       INT            NOT NULL,
    base_salary      DECIMAL(12,2)  NOT NULL DEFAULT 0.00,   -- extension: salary details edited by Accounts
    CONSTRAINT pk_employees PRIMARY KEY (employee_id),
    CONSTRAINT uq_employees_email UNIQUE (email),
    CONSTRAINT fk_employees_department FOREIGN KEY (department)
        REFERENCES departments (department_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employee_salary (
    id            INT           NOT NULL AUTO_INCREMENT,
    employee_id   INT           NOT NULL,   -- the faculty member who was paid
    payment_date  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    amount        DECIMAL(12,2) NOT NULL,
    description   VARCHAR(255),
    pay_month     CHAR(7)       NOT NULL,   -- extension: 'YYYY-MM' the payment is for
    disbursed_by  INT           NOT NULL,   -- extension: the Accounts employee who paid
    CONSTRAINT pk_employee_salary PRIMARY KEY (id),
    -- the rule that blocks paying the same person twice for the same month
    CONSTRAINT uq_employee_salary_emp_month UNIQUE (employee_id, pay_month),
    CONSTRAINT fk_employee_salary_employee FOREIGN KEY (employee_id)
        REFERENCES employees (employee_id),
    CONSTRAINT fk_employee_salary_paid_by FOREIGN KEY (disbursed_by)
        REFERENCES employees (employee_id)
) ENGINE=InnoDB;
