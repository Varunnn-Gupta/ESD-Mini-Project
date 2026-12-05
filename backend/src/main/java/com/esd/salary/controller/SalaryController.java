package com.esd.salary.controller;

import com.esd.salary.dto.DisburseRequest;
import com.esd.salary.dto.DisburseResponse;
import com.esd.salary.dto.MySalaryDto;
import com.esd.salary.security.AuthUser;
import com.esd.salary.service.SalaryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/salary")
public class SalaryController {

    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    @PostMapping("/disburse")
    @PreAuthorize("hasRole('ADMIN')")
    public DisburseResponse disburse(@Valid @RequestBody DisburseRequest request,
                                     @AuthenticationPrincipal AuthUser admin) {
        return salaryService.disburse(request, admin);
    }

    /** Read-only history of the logged-in user's own salary payments. */
    @GetMapping("/me")
    public List<MySalaryDto> mine(@AuthenticationPrincipal AuthUser user) {
        return salaryService.myHistory(user);
    }
}
