package com.nexora.jobportal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JOptionPane;

import com.nexora.jobportal.config.DatabaseConfig;

public class Main {

    public static void main(String[] args) {

        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();

            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(
                    null,
                    "An unexpected error occurred. Please try again.",
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
                )
            );
        });

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );

                DatabaseConfig.initializeDatabase();

                JOptionPane.showMessageDialog(
                    null,
                    "Database connected successfully!",
                    "Job Portal",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Application startup failed: " + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
