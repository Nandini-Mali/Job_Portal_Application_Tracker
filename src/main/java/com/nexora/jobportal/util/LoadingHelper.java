package com.nexora.jobportal.util;

import javax.swing.JButton;
import javax.swing.JComponent;
import java.awt.Cursor;

public final class LoadingHelper {

    private LoadingHelper() {
    }

    public static void startLoading(
            JComponent component, JButton button) {

        component.setCursor(
                Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        if (button != null) {
            button.setEnabled(false);
            button.setText("Please wait...");
        }
    }

    public static void stopLoading(
            JComponent component, JButton button,
            String originalText) {

        component.setCursor(
                Cursor.getDefaultCursor());

        if (button != null) {
            button.setEnabled(true);
            button.setText(originalText);
        }
    }
}