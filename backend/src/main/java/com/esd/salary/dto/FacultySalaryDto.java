package com.esd.salary.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One faculty row on the admin screen, with disbursement status for the chosen month. */
public record FacultySalaryDto(
        Integer employeeId,
        String name,
        String email,
        String title,
        BigDecimal baseSalary,
        boolean disbursed,
        BigDecimal disbursedAmount,
        LocalDateTime paymentDate) {
}
