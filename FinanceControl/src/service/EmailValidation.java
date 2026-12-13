package service;

import java.util.Locale;

public final class EmailValidation {
    private EmailValidation() {
    }

    public static String normalize(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isValid(String email) {
        email = normalize(email);
        if (email.length() > 254) {
            return false;
        }
        int at = email.indexOf('@');
        if (at < 1 || at > 64 || at != email.lastIndexOf('@')) {
            return false;
        }
        String local = email.substring(0, at);
        String domain = email.substring(at + 1);
        if (local.startsWith(".") || local.endsWith(".") || local.contains("..")) {
            return false;
        }
        String allowed = "abcdefghijklmnopqrstuvwxyz0123456789.!#$%&'*+-/=?^_`{|}~";
        for (int i = 0; i < local.length(); i++) {
            if (allowed.indexOf(local.charAt(i)) < 0) {
                return false;
            }
        }
        if (domain.length() == 0 || domain.length() > 253 || domain.indexOf('.') < 1) {
            return false;
        }
        int labelLength = 0;
        char previous = '.';
        for (int i = 0; i < domain.length(); i++) {
            char character = domain.charAt(i);
            if (character == '.') {
                if (labelLength == 0 || previous == '-') {
                    return false;
                }
                labelLength = 0;
            } else {
                boolean letter = character >= 'a' && character <= 'z';
                boolean digit = character >= '0' && character <= '9';
                if ((!letter && !digit && character != '-')
                        || (labelLength == 0 && character == '-')) {
                    return false;
                }
                labelLength++;
                if (labelLength > 63) {
                    return false;
                }
            }
            previous = character;
        }
        return labelLength > 0 && previous != '-';
    }
}
