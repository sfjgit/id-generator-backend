package com.sfj.digitalportal.constants;

public enum UserRole {
    SUPER_ADMIN,
    ADMIN,
    HR,
    MANAGER,
    EMPLOYEE;

    public static boolean isValid(String role) {
        if (role == null) {
            return false;
        }
        try {
            UserRole.valueOf(role);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
