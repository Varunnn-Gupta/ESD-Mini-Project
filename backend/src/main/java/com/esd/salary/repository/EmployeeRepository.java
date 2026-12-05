package com.esd.salary.repository;

import com.esd.salary.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    Optional<Employee> findByEmailIgnoreCase(String email);

    List<Employee> findByDepartmentNameIgnoreCaseOrderByFirstNameAsc(String departmentName);
}
