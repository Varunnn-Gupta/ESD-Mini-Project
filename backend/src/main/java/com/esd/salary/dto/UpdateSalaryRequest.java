package com.esd.salary.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateSalaryRequest(
        @NotNull(message = "baseSalary is required")
        @DecimalMin(value = "0.01", message = "baseSalary must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "baseSalary must have at most 10 digits and 2 decimals")
        BigDecimal baseSalary) {
}
