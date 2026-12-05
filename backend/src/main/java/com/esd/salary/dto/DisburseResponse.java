package com.esd.salary.dto;

import java.util.List;

public record DisburseResponse(String month, int successCount, int failedCount, List<DisburseItemResult> results) {
}
