package com.esd.salary.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "salary_disbursement")
@Getter
@Setter
@NoArgsConstructor
public class SalaryDisbursement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "disbursement_id")
    private Integer id;

    /** The faculty member who was paid. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /** 'YYYY-MM' */
    @Column(name = "pay_month", nullable = false, length = 7)
    private String payMonth;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Column(name = "description")
    private String description;

    /** The accounts employee who paid. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "disbursed_by", nullable = false)
    private Employee disbursedBy;
}
