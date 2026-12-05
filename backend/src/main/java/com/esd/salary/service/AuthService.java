package com.esd.salary.service;

import com.esd.salary.dto.AuthResponse;
import com.esd.salary.entity.Employee;
import com.esd.salary.exception.ApiException;
import com.esd.salary.repository.EmployeeRepository;
import com.esd.salary.security.AuthUser;
import com.esd.salary.security.GoogleTokenVerifier;
import com.esd.salary.security.JwtUtil;
import com.esd.salary.security.Roles;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final GoogleTokenVerifier googleTokenVerifier;
    private final EmployeeRepository employeeRepository;
    private final JwtUtil jwtUtil;

    public AuthService(GoogleTokenVerifier googleTokenVerifier,
                       EmployeeRepository employeeRepository,
                       JwtUtil jwtUtil) {
        this.googleTokenVerifier = googleTokenVerifier;
        this.employeeRepository = employeeRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional(readOnly = true)
    public AuthResponse loginWithGoogle(String idToken) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(idToken);

        String email = payload.getEmail();
        if (email == null || !Boolean.TRUE.equals(payload.getEmailVerified())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Google account email is not verified");
        }

        Employee employee = employeeRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN,
                        "This Google account is not registered in the system"));

        String role = resolveRole(employee);
        String token = jwtUtil.generate(new AuthUser(employee.getId(), employee.getEmail(), role));
        String name = employee.getFirstName() + " " + employee.getLastName();
        return new AuthResponse(token, employee.getEmail(), name, role);
    }

    /** Accounts department -> ADMIN, Faculty department -> USER, anything else is rejected. */
    private String resolveRole(Employee employee) {
        String dept = employee.getDepartment().getName();
        if (Roles.ACCOUNTS_DEPARTMENT.equalsIgnoreCase(dept)) {
            return Roles.ADMIN;
        }
        if (Roles.FACULTY_DEPARTMENT.equalsIgnoreCase(dept)) {
            return Roles.USER;
        }
        throw new ApiException(HttpStatus.FORBIDDEN,
                "Your department is not allowed to use this application");
    }
}
