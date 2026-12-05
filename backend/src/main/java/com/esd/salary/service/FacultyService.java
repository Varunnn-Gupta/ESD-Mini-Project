package com.esd.salary.service;

import com.esd.salary.dto.FacultySalaryDto;
import com.esd.salary.entity.Employee;
import com.esd.salary.entity.SalaryDisbursement;
import com.esd.salary.exception.ApiException;
import com.esd.salary.repository.EmployeeRepository;
import com.esd.salary.repository.SalaryDisbursementRepository;
import com.esd.salary.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FacultyService {

    private final EmployeeRepository employeeRepository;
    private final SalaryDisbursementRepository disbursementRepository;

    public FacultyService(EmployeeRepository employeeRepository,
                          SalaryDisbursementRepository disbursementRepository) {
        this.employeeRepository = employeeRepository;
        this.disbursementRepository = disbursementRepository;
    }

    @Transactional(readOnly = true)
    public List<FacultySalaryDto> listFaculty(String month) {
        String ym = Months.parseOrCurrent(month).toString();

        Map<Integer, SalaryDisbursement> paid = new HashMap<>();
        for (SalaryDisbursement d : disbursementRepository.findByPayMonth(ym)) {
            paid.put(d.getEmployee().getId(), d);
        }

        return employeeRepository
                .findByDepartmentNameIgnoreCaseOrderByFirstNameAsc(Roles.FACULTY_DEPARTMENT)
                .stream()
                .map(e -> toDto(e, paid.get(e.getId())))
                .toList();
    }

    @Transactional
    public FacultySalaryDto updateSalary(Integer employeeId, BigDecimal newSalary) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Employee not found"));
        if (!Roles.FACULTY_DEPARTMENT.equalsIgnoreCase(employee.getDepartment().getName())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only faculty salaries can be changed here");
        }
        employee.setBaseSalary(newSalary);
        employeeRepository.save(employee);

        String ym = YearMonth.now().toString();
        SalaryDisbursement current = disbursementRepository.findByPayMonth(ym).stream()
                .filter(d -> d.getEmployee().getId().equals(employeeId))
                .findFirst().orElse(null);
        return toDto(employee, current);
    }

    private FacultySalaryDto toDto(Employee e, SalaryDisbursement d) {
        return new FacultySalaryDto(
                e.getId(),
                e.getFirstName() + " " + e.getLastName(),
                e.getEmail(),
                e.getTitle(),
                e.getBaseSalary(),
                d != null,
                d != null ? d.getAmount() : null,
                d != null ? d.getPaymentDate() : null);
    }
}
