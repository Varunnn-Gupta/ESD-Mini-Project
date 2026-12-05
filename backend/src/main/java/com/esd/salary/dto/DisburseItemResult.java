package com.esd.salary.dto;

/** status is SUCCESS or FAILED. */
public record DisburseItemResult(Integer employeeId, String name, String status, String message) {
}
