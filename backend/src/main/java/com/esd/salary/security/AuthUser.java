package com.esd.salary.security;

/** The logged-in user, rebuilt from the JWT on every request. */
public record AuthUser(Integer employeeId, String email, String role) {
}
