package com.nexora.jobportal.ui.common;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

import com.nexora.jobportal.util.AnalyticsLogger;
import com.nexora.jobportal.util.Theme;

public final class UiKit {

    public static final int PAD_M = 16;
    public static final int PAD_L = 32;
    private static final String ORIGINAL_BORDER = "originalBorder";
    private static final String BLANK = " ";

    private UiKit() {
    }

    public static Border pagePadding() {
        return new EmptyBorder(PAD_M, PAD_L, PAD_M, PAD_L);
    }

    public static JLabel label(String text, char mnemonic, JComponent target) {
        JLabel label = new JLabel(text);
        Theme.styleLabel(label);
        label.setDisplayedMnemonic(mnemonic);
        label.setLabelFor(target);
        return label;
    }

    public static void describe(JComponent c, String name, String tip) {
        c.setToolTipText(tip);
        c.getAccessibleContext().setAccessibleName(name);
        c.getAccessibleContext().setAccessibleDescription(tip);
    }

    public static JButton button(String text, char mnemonic, String tip) {
        JButton b = new JButton(text);
        Theme.styleButton(b);
        b.setOpaque(true);
        b.setMnemonic(mnemonic);
        describe(b, text, tip + " (Alt+" + mnemonic + ")");
        return b;
    }

    public static JTextField textField(int columns, String name) {
        JTextField f = new JTextField(columns);
        Theme.styleTextField(f);
        describe(f, name, name);
        return f;
    }

    public static void styleCombo(JComboBox<?> combo, String name) {
        combo.setFont(Theme.NORMAL_FONT);
        describe(combo, name, name);
    }

    public static JLabel errorLabel() {
        JLabel l = new JLabel(BLANK);
        l.setFont(Theme.NORMAL_FONT.deriveFont(12f));
        l.setForeground(Theme.RED);
        return l;
    }

    public static JProgressBar loadingBar() {
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setVisible(false);
        bar.setForeground(Theme.BLACK);
        bar.setPreferredSize(new Dimension(120, 12));
        describe(bar, "Loading", "Loading, please wait");
        return bar;
    }

    /** Adds label, field and error label as one form block. Returns the next free row. */
    public static int addRow(JPanel form, int row, JLabel label, JComponent field, JLabel error) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(2, 0, 2, 16);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = row;
        form.add(label, g);
        g.gridx = 1;
        form.add(field, g);
        g.gridy = row + 1;
        form.add(error, g);
        return row + 2;
    }

    public static JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.WHITE);
        return p;
    }

    public static void markInvalid(JComponent field, JLabel error, String message) {
        if (field.getClientProperty(ORIGINAL_BORDER) == null) {
            field.putClientProperty(ORIGINAL_BORDER, field.getBorder());
        }
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.RED, 2),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        error.setText(message);
    }

    public static void markValid(JComponent field, JLabel error) {
        Object original = field.getClientProperty(ORIGINAL_BORDER);
        if (original instanceof Border) {
            field.setBorder((Border) original);
        }
        error.setText(BLANK);
    }

    /** Strips tags and control characters, trims and limits the length. */
    public static String clean(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        String s = text.replaceAll("(?is)<script.*?</script>", "")
                .replaceAll("<[^>]*>", "")
                .replaceAll("\\p{Cntrl}", " ")
                .trim();
        return s.length() > maxLength ? s.substring(0, maxLength) : s;
    }

    public static void track(String action) {
        AnalyticsLogger.logActivity("[Analytics] User interacted with Job Portal and Application Tracker - "
                + action);
    }

    /** Collects inline errors and moves focus to the first invalid field. */
    public static final class Checker {

        private JComponent first;

        public void check(JComponent field, JLabel error, String message) {
            if (message == null) {
                markValid(field, error);
            } else {
                markInvalid(field, error, message);
                if (first == null) {
                    first = field;
                }
            }
        }

        public boolean finish() {
            if (first != null) {
                first.requestFocusInWindow();
                return false;
            }
            return true;
        }
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );
    }
}