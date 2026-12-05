package com.esd.salary.service;

import com.esd.salary.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.time.DateTimeException;
import java.time.YearMonth;

final class Months {

    private Months() {
    }

    /** null/blank means the current month. Rejects bad formats. */
    static YearMonth parseOrCurrent(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month);
        } catch (DateTimeException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "month must be in YYYY-MM format");
        }
    }

    /** Disbursing is only allowed for the current or a past month. */
    static YearMonth parseNotFuture(String month) {
        YearMonth ym = parseOrCurrent(month);
        if (ym.isAfter(YearMonth.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot disburse salary for a future month");
        }
        return ym;
    }
}
