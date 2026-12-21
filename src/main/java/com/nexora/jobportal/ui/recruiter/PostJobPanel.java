package com.nexora.jobportal.ui.recruiter;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.model.JobType;
import com.nexora.jobportal.service.JobService;
import com.nexora.jobportal.ui.common.AsyncRunner;
import com.nexora.jobportal.ui.common.UiKit;
import com.nexora.jobportal.util.ErrorDialog;
import com.nexora.jobportal.util.Theme;

public class PostJobPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String SELECT_TYPE = "Select type";

    private final transient JobService jobService;
    private final JTextField title = UiKit.textField(24, "Job title");
    private final JTextField company = UiKit.textField(24, "Company");
    private final JTextField location = UiKit.textField(24, "Location");
    private final JComboBox<Object> type = new JComboBox<>();
    private final JTextField salaryMin = UiKit.textField(12, "Minimum salary");
    private final JTextField salaryMax = UiKit.textField(12, "Maximum salary");
    private final JTextField lastDate = UiKit.textField(12, "Last date to apply, yyyy-mm-dd");
    private final JTextArea description = new JTextArea(4, 24);
    private final JLabel titleError = UiKit.errorLabel();
    private final JLabel companyError = UiKit.errorLabel();
    private final JLabel locationError = UiKit.errorLabel();
    private final JLabel typeError = UiKit.errorLabel();
    private final JLabel minError = UiKit.errorLabel();
    private final JLabel maxError = UiKit.errorLabel();
    private final JLabel dateError = UiKit.errorLabel();
    private final JLabel descriptionError = UiKit.errorLabel();
    private final JButton post = UiKit.button("Post Job", 'P', "Post this job");
    private final JProgressBar bar = UiKit.loadingBar();

    public PostJobPanel(JobService jobService) {
        this.jobService = jobService;
        setLayout(new BorderLayout());
        setBackground(Theme.WHITE);
        setBorder(UiKit.pagePadding());

        type.addItem(SELECT_TYPE);
        for (JobType t : JobType.values()) {
            type.addItem(t);
        }
        UiKit.styleCombo(type, "Job type");
        description.setFont(Theme.NORMAL_FONT);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBorder(BorderFactory.createLineBorder(Theme.DARK_GREY));
        UiKit.describe(description, "Description", "Job description");

        JPanel form = UiKit.formPanel();
        int row = 0;
        row = UiKit.addRow(form, row, UiKit.label("Title:", 'T', title), title, titleError);
        row = UiKit.addRow(form, row, UiKit.label("Company:", 'C', company), company, companyError);
        row = UiKit.addRow(form, row, UiKit.label("Location:", 'L', location), location, locationError);
        row = UiKit.addRow(form, row, UiKit.label("Job type:", 'Y', type), type, typeError);
        row = UiKit.addRow(form, row, UiKit.label("Salary minimum:", 'M', salaryMin), salaryMin, minError);
        row = UiKit.addRow(form, row, UiKit.label("Salary maximum:", 'X', salaryMax), salaryMax, maxError);
        row = UiKit.addRow(form, row, UiKit.label("Last date (yyyy-mm-dd):", 'D', lastDate),
                lastDate, dateError);
        UiKit.addRow(form, row, UiKit.label("Description:", 'E', description),
                new JScrollPane(description), descriptionError);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setBackground(Theme.WHITE);
        buttons.add(post);
        buttons.add(bar);

        JPanel center = new JPanel(new BorderLayout(0, UiKit.PAD_M));
        center.setBackground(Theme.WHITE);
        center.add(form, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);
        add(center, BorderLayout.NORTH);

        post.addActionListener(e -> submit());
    }

    private void submit() {
        final String titleText = UiKit.clean(title.getText(), 150);
        final String companyText = UiKit.clean(company.getText(), 100);
        final String locationText = UiKit.clean(location.getText(), 100);
        final String descriptionText = UiKit.clean(description.getText(), 2000);
        Object selected = type.getSelectedItem();
        final JobType jobType = selected instanceof JobType ? (JobType) selected : null;

        BigDecimal min = parseSalary(salaryMin.getText());
        BigDecimal max = parseSalary(salaryMax.getText());
        LocalDate date = parseDate(lastDate.getText());

        UiKit.Checker checker = new UiKit.Checker();
        checker.check(title, titleError, titleText.isEmpty() ? "Title is required." : null);
        checker.check(company, companyError, companyText.isEmpty() ? "Company is required." : null);
        checker.check(location, locationError, locationText.isEmpty() ? "Location is required." : null);
        checker.check(type, typeError, jobType == null ? "Select a job type." : null);
        checker.check(salaryMin, minError, salaryMessage(salaryMin.getText(), min));
        checker.check(salaryMax, maxError, salaryMessage(salaryMax.getText(), max));
        if (min != null && max != null && min.signum() >= 0 && min.compareTo(max) > 0) {
            checker.check(salaryMin, minError, "Minimum cannot exceed maximum.");
            checker.check(salaryMax, maxError, "Maximum must be at least the minimum.");
        }
        checker.check(lastDate, dateError, dateMessage(lastDate.getText(), date));
        checker.check(description, descriptionError,
                descriptionText.isEmpty() ? "Description is required." : null);
        if (!checker.finish()) {
            return;
        }

        final Job job = new Job(titleText, companyText, locationText, jobType.name(), min, max, date,
                descriptionText);
        AsyncRunner.run(this, bar, new JComponent[] {post}, () -> jobService.postJob(job), id -> {
            UiKit.track("posted a job");
            ErrorDialog.showSuccess(this, "Job posted.");
            clearForm();
        });
    }

    private static BigDecimal parseSalary(String text) {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String salaryMessage(String raw, BigDecimal value) {
        if (raw.trim().isEmpty()) {
            return "Salary is required.";
        }
        if (value == null) {
            return "Enter a number.";
        }
        return value.signum() < 0 ? "Salary cannot be negative." : null;
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String dateMessage(String raw, LocalDate date) {
        if (raw.trim().isEmpty()) {
            return "Last date is required.";
        }
        if (date == null) {
            return "Use the format yyyy-mm-dd.";
        }
        return date.isBefore(LocalDate.now()) ? "Last date cannot be in the past." : null;
    }

    private void clearForm() {
        title.setText("");
        company.setText("");
        location.setText("");
        salaryMin.setText("");
        salaryMax.setText("");
        lastDate.setText("");
        description.setText("");
        type.setSelectedIndex(0);
        UiKit.markValid(title, titleError);
        UiKit.markValid(company, companyError);
        UiKit.markValid(location, locationError);
        UiKit.markValid(type, typeError);
        UiKit.markValid(salaryMin, minError);
        UiKit.markValid(salaryMax, maxError);
        UiKit.markValid(lastDate, dateError);
        UiKit.markValid(description, descriptionError);
    }
}