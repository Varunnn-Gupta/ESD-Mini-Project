-- create_tables.sql
-- Academic ERP 6.4 : Faculty Disburse Salary
-- Run: mysql -u esd_user -p salary_db < create_tables.sql

CREATE TABLE IF NOT EXISTS department (
    department_id  INT            NOT NULL AUTO_INCREMENT,
    name           VARCHAR(100)   NOT NULL,
    capacity       INT            NOT NULL,
    CONSTRAINT pk_department PRIMARY KEY (department_id),
    CONSTRAINT uq_department_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employee (
    employee_id    INT            NOT NULL AUTO_INCREMENT,
    first_name     VARCHAR(100)   NOT NULL,
    last_name      VARCHAR(100)   NOT NULL,
    email          VARCHAR(255)   NOT NULL,
    title          VARCHAR(100),
    department_id  INT            NOT NULL,
    base_salary    DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
    CONSTRAINT pk_employee PRIMARY KEY (employee_id),
    CONSTRAINT uq_employee_email UNIQUE (email),
    CONSTRAINT fk_employee_department FOREIGN KEY (department_id)
        REFERENCES department (department_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salary_disbursement (
    disbursement_id INT           NOT NULL AUTO_INCREMENT,
    employee_id     INT           NOT NULL,   -- the faculty member who was paid
    pay_month       CHAR(7)       NOT NULL,   -- 'YYYY-MM'
    amount          DECIMAL(12,2) NOT NULL,
    payment_date    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description     VARCHAR(255),
    disbursed_by    INT           NOT NULL,   -- the accounts employee who paid
    CONSTRAINT pk_salary_disbursement PRIMARY KEY (disbursement_id),
    -- the rule that blocks paying the same person twice for the same month
    CONSTRAINT uq_disbursement_emp_month UNIQUE (employee_id, pay_month),
    CONSTRAINT fk_disbursement_employee FOREIGN KEY (employee_id)
        REFERENCES employee (employee_id),
    CONSTRAINT fk_disbursement_paid_by FOREIGN KEY (disbursed_by)
        REFERENCES employee (employee_id)
) ENGINE=InnoDB;
