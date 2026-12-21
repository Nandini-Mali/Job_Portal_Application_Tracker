package com.nexora.jobportal.util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

public final class Theme {

    // Application Colors

    public static final Color BLACK = new Color(30, 30, 30);
    public static final Color WHITE = Color.WHITE;
    public static final Color GREY = new Color(230, 230, 230);
    public static final Color DARK_GREY = new Color(100, 100, 100);
    public static final Color RED = new Color(190, 40, 40);

    // Fonts

    public static final Font TITLE_FONT =
            new Font("Arial", Font.BOLD, 24);

    public static final Font NORMAL_FONT =
            new Font("Arial", Font.PLAIN, 14);

    public static final Font BUTTON_FONT =
            new Font("Arial", Font.BOLD, 13);

    private Theme() {
        // Prevent object creation
    }

    // Black Background and White Text Buttons

    public static void styleButton(JButton button) {

        button.setFont(BUTTON_FONT);

        button.setBackground(BLACK);
        button.setForeground(WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        11, 22, 11, 22
                )
        );
    }

    // Label Styling

    public static void styleLabel(JLabel label) {

        label.setFont(NORMAL_FONT);
        label.setForeground(BLACK);
    }

    // Text Field Styling

    public static void styleTextField(JTextField field) {

        field.setFont(NORMAL_FONT);
        field.setForeground(BLACK);
        field.setBackground(WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(DARK_GREY),
                        BorderFactory.createEmptyBorder(
                                6, 8, 6, 8
                        )
                )
        );
    }
}