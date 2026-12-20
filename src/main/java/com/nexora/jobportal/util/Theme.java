package com.nexora.jobportal.util;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.BorderFactory;

public final class Theme {

    public static final Color BLACK = new Color(30, 30, 30);
    public static final Color WHITE = Color.WHITE;
    public static final Color GREY = new Color(230, 230, 230);
    public static final Color DARK_GREY = new Color(100, 100, 100);
    public static final Color RED = new Color(190, 40, 40);

    public static final Font TITLE_FONT =
            new Font("Arial", Font.BOLD, 22);

    public static final Font NORMAL_FONT =
            new Font("Arial", Font.PLAIN, 14);

    private Theme() {
    }

    public static void styleButton(JButton button) {
        button.setFont(NORMAL_FONT);
        button.setBackground(BLACK);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(
                10, 20, 10, 20));
    }

    public static void styleLabel(JLabel label) {
        label.setFont(NORMAL_FONT);
        label.setForeground(BLACK);
    }

    public static void styleTextField(JTextField field) {
        field.setFont(NORMAL_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_GREY),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }
}