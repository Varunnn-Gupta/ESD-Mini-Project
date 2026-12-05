package com.esd.salary.controller;

import com.esd.salary.dto.FacultySalaryDto;
import com.esd.salary.dto.UpdateSalaryRequest;
import com.esd.salary.service.FacultyService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasRole('ADMIN')")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public List<FacultySalaryDto> list(@RequestParam(required = false) String month) {
        return facultyService.listFaculty(month);
    }

    @PutMapping("/{id}/salary")
    public FacultySalaryDto updateSalary(@PathVariable Integer id,
                                         @Valid @RequestBody UpdateSalaryRequest request) {
        return facultyService.updateSalary(id, request.baseSalary());
    }
}
