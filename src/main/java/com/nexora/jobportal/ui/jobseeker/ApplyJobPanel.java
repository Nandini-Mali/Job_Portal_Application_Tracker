package com.nexora.jobportal.ui.jobseeker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.service.ApplicationService;
import com.nexora.jobportal.ui.common.AsyncRunner;
import com.nexora.jobportal.ui.common.UiKit;
import com.nexora.jobportal.util.ErrorDialog;
import com.nexora.jobportal.util.Theme;

public class ApplyJobPanel extends JPanel {

    private final ApplicationService applicationService;

    private Job selectedJob;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField resumeField;

    private JTextArea coverNoteArea;

    private JLabel nameError;
    private JLabel emailError;
    private JLabel phoneError;
    private JLabel resumeError;
    private JLabel coverNoteError;

    private JLabel jobTitleLabel;
    private JLabel companyLabel;
    private JLabel locationLabel;

    private JButton submitButton;

    private javax.swing.JProgressBar loadingBar;

    public ApplyJobPanel(ApplicationService applicationService) {

        this.applicationService = applicationService;

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.GREY);
        setBorder(UiKit.pagePadding());

        createHeader();
        createForm();
        createFooter();
    }

    private void createHeader() {

        JLabel titleLabel = new JLabel("Apply for Job");

        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Color.BLACK);

        add(titleLabel, BorderLayout.NORTH);
    }

    private void createForm() {

        JPanel mainPanel = new JPanel(new BorderLayout(12, 15));
        mainPanel.setBackground(Theme.GREY);

        // Job Details
        JPanel jobCard = new JPanel(
                new GridBagLayout()
        );

        jobCard.setBackground(Theme.WHITE);

        jobCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GREY),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        jobTitleLabel = new JLabel("Job Title: Not selected");
        companyLabel = new JLabel("Company: -");
        locationLabel = new JLabel("Location: -");

        jobTitleLabel.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        companyLabel.setFont(Theme.NORMAL_FONT);
        locationLabel.setFont(Theme.NORMAL_FONT);

        jobTitleLabel.setForeground(Color.BLACK);
        companyLabel.setForeground(Color.BLACK);
        locationLabel.setForeground(Color.BLACK);

        GridBagConstraints jobGbc = new GridBagConstraints();

        jobGbc.gridx = 0;
        jobGbc.gridy = 0;
        jobGbc.anchor = GridBagConstraints.WEST;
        jobGbc.insets = new Insets(3, 0, 3, 0);

        jobCard.add(jobTitleLabel, jobGbc);

        jobGbc.gridy++;
        jobCard.add(companyLabel, jobGbc);

        jobGbc.gridy++;
        jobCard.add(locationLabel, jobGbc);

        mainPanel.add(jobCard, BorderLayout.NORTH);

        // Application Form
        JPanel formPanel = new JPanel(
                new GridBagLayout()
        );

        formPanel.setBackground(Theme.WHITE);

        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GREY),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        nameField = createField("Full Name");
        emailField = createField("Email");
        phoneField = createField("Phone");
        resumeField = createField("Resume Link");

        coverNoteArea = new JTextArea(3, 20);
        coverNoteArea.setFont(Theme.NORMAL_FONT);
        coverNoteArea.setForeground(Color.BLACK);
        coverNoteArea.setBackground(Color.WHITE);
        coverNoteArea.setLineWrap(true);
        coverNoteArea.setWrapStyleWord(true);

        coverNoteArea.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                Theme.DARK_GREY
                        ),
                        BorderFactory.createEmptyBorder(
                                6, 8, 6, 8
                        )
                )
        );

        UiKit.describe(
                coverNoteArea,
                "Cover Note",
                "Enter a short cover note"
        );

        nameError = UiKit.errorLabel();
        emailError = UiKit.errorLabel();
        phoneError = UiKit.errorLabel();
        resumeError = UiKit.errorLabel();
        coverNoteError = UiKit.errorLabel();

        int row = 0;

        row = addFieldRow(
                formPanel, row, "Full Name",
                'N', nameField, nameError
        );

        row = addFieldRow(
                formPanel, row, "Email",
                'E', emailField, emailError
        );

        row = addFieldRow(
                formPanel, row, "Phone",
                'P', phoneField, phoneError
        );

        row = addFieldRow(
                formPanel, row, "Resume Link",
                'R', resumeField, resumeError
        );

        addFieldRow(
                formPanel, row, "Cover Note",
                'C', new JScrollPane(coverNoteArea),
                coverNoteError
        );

        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JTextField createField(String name) {

        JTextField field = UiKit.textField(20, name);

        field.setForeground(Color.BLACK);
        field.setBackground(Color.WHITE);

        field.setFont(Theme.NORMAL_FONT);

        return field;
    }

    private int addFieldRow(
            JPanel panel,
            int row,
            String text,
            char mnemonic,
            javax.swing.JComponent field,
            JLabel errorLabel) {

        JLabel label = UiKit.label(
                text + " *",
                mnemonic,
                field
        );

        label.setForeground(Color.BLACK);
        label.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 3, 12);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = row;

        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        panel.add(field, gbc);

        gbc.gridx = 1;
        gbc.gridy = row + 1;

        panel.add(errorLabel, gbc);

        return row + 2;
    }

    private void createFooter() {

        submitButton = UiKit.button(
                "Submit Application",
                'S',
                "Submit your job application"
        );

        submitButton.setPreferredSize(
                new Dimension(190, 40)
        );

        submitButton.setBackground(Color.BLACK);
        submitButton.setForeground(Color.WHITE);

        loadingBar = UiKit.loadingBar();

        JPanel footer = new JPanel(
                new BorderLayout(15, 5)
        );

        footer.setBackground(Theme.GREY);

        footer.add(loadingBar, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Theme.GREY);

        buttonPanel.add(submitButton);

        footer.add(buttonPanel, BorderLayout.CENTER);

        submitButton.addActionListener(
                e -> submitApplication()
        );

        add(footer, BorderLayout.SOUTH);
    }

    public void setJob(Job job) {

        selectedJob = job;

        if (job == null) {

            jobTitleLabel.setText("Job Title: Not selected");
            companyLabel.setText("Company: -");
            locationLabel.setText("Location: -");

            return;
        }

        jobTitleLabel.setText(
                "Job Title: " + job.getTitle()
        );

        companyLabel.setText(
                "Company: " + job.getCompany()
        );

        locationLabel.setText(
                "Location: " + job.getLocation()
        );
    }

    private boolean validateForm() {

        UiKit.Checker checker = new UiKit.Checker();

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String resume = resumeField.getText().trim();
        String cover = coverNoteArea.getText().trim();

        checker.check(
                nameField,
                nameError,
                name.isEmpty()
                        ? "Full name is required."
                        : name.length() > 100
                        ? "Maximum 100 characters allowed."
                        : null
        );

        checker.check(
                emailField,
                emailError,
                !UiKit.isValidEmail(email)
                        ? "Enter a valid email address."
                        : null
        );

        checker.check(
                phoneField,
                phoneError,
                !phone.matches("\\d{10}")
                        ? "Enter a valid 10-digit phone number."
                        : null
        );

        checker.check(
                resumeField,
                resumeError,
                !isValidResume(resume)
                        ? "Enter a PDF/DOCX filename or valid link."
                        : null
        );

        checker.check(
                coverNoteArea,
                coverNoteError,
                cover.length() > 2000
                        ? "Maximum 2000 characters allowed."
                        : null
        );

        return checker.finish();
    }

    private boolean isValidResume(String resume) {

        if (resume == null || resume.isBlank()
                || resume.length() > 500) {
            return false;
        }

        String lower = resume.toLowerCase();

        boolean validFile = lower.endsWith(".pdf")
                || lower.endsWith(".docx");

        boolean validLink = lower.startsWith("https://")
                || lower.startsWith("http://");

        return validFile || validLink;
    }

    private void submitApplication() {

        if (selectedJob == null) {

            ErrorDialog.showWarning(
                    this,
                    "Please select a job first."
            );

            return;
        }

        if (!validateForm()) {
            return;
        }

        String name = UiKit.clean(
                nameField.getText(), 100
        );

        String email = UiKit.clean(
                emailField.getText(), 150
        );

        String phone = UiKit.clean(
                phoneField.getText(), 10
        );

        String resume = UiKit.clean(
                resumeField.getText(), 500
        );

        String cover = UiKit.clean(
                coverNoteArea.getText(), 2000
        );

        Application application = new Application(
                selectedJob.getJobId(),
                name,
                email,
                phone,
                resume,
                cover
        );

        javax.swing.JComponent[] controls = {
                nameField,
                emailField,
                phoneField,
                resumeField,
                coverNoteArea,
                submitButton
        };

        AsyncRunner.run(
                this,
                loadingBar,
                controls,
                () -> applicationService.applyForJob(application),
                result -> {

                    UiKit.track("Application submitted");

                    ErrorDialog.showSuccess(
                            this,
                            "Application submitted successfully!"
                    );

                    clearForm();
                }
        );
    }

    private void clearForm() {

        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        resumeField.setText("");
        coverNoteArea.setText("");

        UiKit.markValid(nameField, nameError);
        UiKit.markValid(emailField, emailError);
        UiKit.markValid(phoneField, phoneError);
        UiKit.markValid(resumeField, resumeError);
        UiKit.markValid(coverNoteArea, coverNoteError);
    }
}
