package com.sfj.digitalportal.constants;

public enum UserStatus {
    ACTIVE,
    INACTIVE,
    LOCKED,
    DISABLED;

    public static boolean isValid(String status) {
        if (status == null) {
            return false;
        }
        try {
            UserStatus.valueOf(status);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
