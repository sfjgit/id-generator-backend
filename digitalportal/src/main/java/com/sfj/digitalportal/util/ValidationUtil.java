package com.sfj.digitalportal.util;

import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern ROLE_PATTERN = Pattern.compile("^[A-Z_]{2,20}$");

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidRole(String role) {
        return role != null && ROLE_PATTERN.matcher(role).matches();
    }

    public static boolean isValidStatus(String status) {
        return status != null && (status.equals("ACTIVE") || status.equals("INACTIVE") || status.equals("LOCKED") || status.equals("DISABLED"));
    }

    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        return input.replaceAll("[<>\"']", "");
    }

    public static boolean isSqlInjectionAttempt(String input) {
        if (input == null) {
            return false;
        }
        String lowerInput = input.toLowerCase();
        return lowerInput.contains("drop ") || 
               lowerInput.contains("delete ") || 
               lowerInput.contains("truncate ") ||
               lowerInput.contains("insert ") ||
               lowerInput.contains("update ") ||
               lowerInput.contains("--") ||
               lowerInput.contains("/*") ||
               lowerInput.contains("*/") ||
               lowerInput.contains("xp_") ||
               lowerInput.contains("exec(");
    }
}
