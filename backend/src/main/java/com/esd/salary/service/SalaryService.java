package com.esd.salary.service;

import com.esd.salary.dto.DisburseItemResult;
import com.esd.salary.dto.DisburseRequest;
import com.esd.salary.dto.DisburseResponse;
import com.esd.salary.dto.MySalaryDto;
import com.esd.salary.entity.Employee;
import com.esd.salary.entity.SalaryDisbursement;
import com.esd.salary.exception.ApiException;
import com.esd.salary.repository.EmployeeRepository;
import com.esd.salary.repository.SalaryDisbursementRepository;
import com.esd.salary.security.AuthUser;
import com.esd.salary.security.Roles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SalaryService {

    private static final String SUCCESS = "SUCCESS";
    private static final String FAILED = "FAILED";

    private final EmployeeRepository employeeRepository;
    private final SalaryDisbursementRepository disbursementRepository;
    private final TransactionTemplate transactionTemplate;

    public SalaryService(EmployeeRepository employeeRepository,
                         SalaryDisbursementRepository disbursementRepository,
                         TransactionTemplate transactionTemplate) {
        this.employeeRepository = employeeRepository;
        this.disbursementRepository = disbursementRepository;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Disburses the month's salary to each selected faculty member.
     * Each person is handled in its own transaction, so one failure never blocks the others;
     * the result lists what happened to everyone.
     */
    public DisburseResponse disburse(DisburseRequest request, AuthUser adminUser) {
        String month = Months.parseNotFuture(request.month()).toString();

        Employee admin = employeeRepository.findById(adminUser.employeeId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Your account no longer exists"));

        Set<Integer> ids = new LinkedHashSet<>(request.employeeIds()); // drop duplicates, keep order
        List<DisburseItemResult> results = new ArrayList<>();
        for (Integer id : ids) {
            results.add(disburseOne(id, month, admin));
        }

        int ok = (int) results.stream().filter(r -> SUCCESS.equals(r.status())).count();
        return new DisburseResponse(month, ok, results.size() - ok, results);
    }

    private DisburseItemResult disburseOne(Integer employeeId, String month, Employee admin) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null) {
            return new DisburseItemResult(employeeId, null, FAILED, "Employee not found");
        }
        String name = employee.getFirstName() + " " + employee.getLastName();

        if (!Roles.FACULTY_DEPARTMENT.equalsIgnoreCase(employee.getDepartment().getName())) {
            return new DisburseItemResult(employeeId, name, FAILED, "Not a faculty member");
        }
        if (employee.getBaseSalary() == null || employee.getBaseSalary().signum() <= 0) {
            return new DisburseItemResult(employeeId, name, FAILED, "Salary is not set (must be greater than 0)");
        }
        if (disbursementRepository.existsByEmployeeIdAndPayMonth(employeeId, month)) {
            return new DisburseItemResult(employeeId, name, FAILED, "Already disbursed for " + month);
        }

        SalaryDisbursement d = new SalaryDisbursement();
        d.setEmployee(employee);
        d.setPayMonth(month);
        d.setAmount(employee.getBaseSalary());
        d.setPaymentDate(LocalDateTime.now());
        d.setDescription("Salary for " + month);
        d.setDisbursedBy(admin);

        try {
            transactionTemplate.executeWithoutResult(status -> disbursementRepository.saveAndFlush(d));
        } catch (DataIntegrityViolationException e) {
            // two requests raced; the UNIQUE(employee_id, pay_month) constraint stopped the duplicate
            return new DisburseItemResult(employeeId, name, FAILED, "Already disbursed for " + month);
        }
        return new DisburseItemResult(employeeId, name, SUCCESS, "Disbursed " + employee.getBaseSalary());
    }

    public List<MySalaryDto> myHistory(AuthUser user) {
        return disbursementRepository.findByEmployeeIdOrderByPayMonthDesc(user.employeeId()).stream()
                .map(d -> new MySalaryDto(d.getPayMonth(), d.getAmount(), d.getPaymentDate(), d.getDescription()))
                .toList();
    }
}
