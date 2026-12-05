package com.esd.salary.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MySalaryDto(String payMonth, BigDecimal amount, LocalDateTime paymentDate, String description) {
}
