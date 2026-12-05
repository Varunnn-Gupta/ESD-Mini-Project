package com.esd.salary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record DisburseRequest(
        @NotEmpty(message = "Select at least one faculty member")
        @Size(max = 200, message = "Too many faculty selected at once (max 200)")
        List<@NotNull(message = "employeeIds must not contain null") Integer> employeeIds,

        @NotBlank(message = "month is required")
        @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "month must be in YYYY-MM format")
        String month) {
}
