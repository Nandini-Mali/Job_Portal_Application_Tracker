package com.nexora.jobportal;

import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.nexora.jobportal.config.DatabaseConfig;
import com.nexora.jobportal.ui.MainFrame;

public class Main {

    public static void main(String[] args) {

        Thread.setDefaultUncaughtExceptionHandler(
                (thread, error) -> {

                    error.printStackTrace();

                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(
                                    null,
                                    "Unexpected application error.",
                                    "Application Error",
                                    JOptionPane.ERROR_MESSAGE
                            )
                    );
                }
        );

        try {

            Files.createDirectories(Path.of("data"));

            DatabaseConfig.initializeDatabase();

            SwingUtilities.invokeLater(() -> {

                try {

                    UIManager.setLookAndFeel(
                            UIManager.getSystemLookAndFeelClassName()
                    );

                    MainFrame frame = new MainFrame();

                    frame.setVisible(true);

                } catch (Exception e) {

                    e.printStackTrace();

                    JOptionPane.showMessageDialog(
                            null,
                            "Unable to start application: "
                            + e.getMessage()
                    );
                }
            });

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    null,
                    "Database initialization failed: "
                    + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}