package com.nexora.jobportal.util;

import java.awt.Color;
import java.awt.Component;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JOptionPane;

public final class InputValidator {

    private static final Color ERROR_COLOR =
            new Color(190, 40, 40);

    private InputValidator() {
    }

    public static boolean isRequired(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {

        if (email == null) {
            return false;
        }

        return Pattern.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                email.trim()
        );
    }

    public static boolean isValidPhone(String phone) {

        return phone != null &&
                phone.matches("\\d{10}");
    }

    public static void showFieldError(
            Component parent,
            JComponent field,
            String message) {

        field.setBorder(BorderFactory.createLineBorder(
                ERROR_COLOR, 2));

        field.requestFocusInWindow();

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Validation Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void clearFieldError(JComponent field) {

        field.setBorder(BorderFactory.createLineBorder(
                Theme.DARK_GREY));
    }
}