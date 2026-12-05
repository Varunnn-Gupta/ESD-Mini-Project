package com.esd.salary.repository;

import com.esd.salary.entity.SalaryDisbursement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaryDisbursementRepository extends JpaRepository<SalaryDisbursement, Integer> {

    List<SalaryDisbursement> findByPayMonth(String payMonth);

    boolean existsByEmployeeIdAndPayMonth(Integer employeeId, String payMonth);

    List<SalaryDisbursement> findByEmployeeIdOrderByPayMonthDesc(Integer employeeId);
}
