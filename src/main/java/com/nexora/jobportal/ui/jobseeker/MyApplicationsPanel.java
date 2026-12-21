package com.nexora.jobportal.ui.jobseeker;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.service.ApplicationService;
import com.nexora.jobportal.service.JobService;
import com.nexora.jobportal.ui.common.AsyncRunner;
import com.nexora.jobportal.ui.common.TablePanel;
import com.nexora.jobportal.ui.common.UiKit;
import com.nexora.jobportal.util.InputValidator;
import com.nexora.jobportal.util.Theme;

public class MyApplicationsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final transient ApplicationService applicationService;
    private final transient JobService jobService;

    private final JTextField email =
            UiKit.textField(24, "Your email");

    private final JLabel emailError = UiKit.errorLabel();

    private final JButton find =
            UiKit.button("Find", 'D', "Find your applications");

    private final JProgressBar bar = UiKit.loadingBar();

    private final TablePanel table = new TablePanel(
            "My applications",
            "Job", "Company", "Applied on", "Status"
    );

    public MyApplicationsPanel(
            ApplicationService applicationService,
            JobService jobService) {

        this.applicationService = applicationService;
        this.jobService = jobService;

        setLayout(new BorderLayout(0, UiKit.PAD_M));
        setBackground(Theme.WHITE);
        setBorder(UiKit.pagePadding());

        JPanel row = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        row.setBackground(Theme.WHITE);

        row.add(UiKit.label("Your email:", 'E', email));
        row.add(email);
        row.add(find);
        row.add(bar);

        JPanel top = new JPanel(new BorderLayout());

        top.setBackground(Theme.WHITE);
        top.add(row, BorderLayout.NORTH);
        top.add(emailError, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);

        table.showEmpty(
                "Enter your email to see your applications"
        );

        find.addActionListener(e -> load());
        email.addActionListener(e -> load());
    }

    private void load() {

        final String query =
                UiKit.clean(email.getText(), 150);

        UiKit.Checker checker = new UiKit.Checker();

        checker.check(
                email,
                emailError,
                !InputValidator.isRequired(query)
                        ? "Email is required."
                        : !InputValidator.isValidEmail(query)
                                ? "Enter a valid email address."
                                : null
        );

        if (!checker.finish()) {
            return;
        }

        AsyncRunner.run(this, bar,
                new JComponent[] {find, email}, () -> {

            List<Object[]> rows = new ArrayList<>();

            List<Application> applications =
                    applicationService.getApplicationsByEmail(query);

            for (Application app : applications) {

                Optional<Job> optionalJob =
                        jobService.getJobById(app.getJobId());

                String title = "Job closed";
                String company = "-";
                boolean closed = true;

                if (optionalJob.isPresent()) {

                    Job job = optionalJob.get();

                    title = job.getTitle();
                    company = job.getCompany();

                    closed = !"OPEN".equalsIgnoreCase(
                            job.getStatus()
                    );
                }

                String status = app.getStatus().name();

                if (closed) {
                    status += " (Job closed)";
                }

                String applied =
                        app.getAppliedAt() == null
                                ? "-"
                                : app.getAppliedAt().format(DATE_FORMAT);

                rows.add(new Object[] {
                        title,
                        company,
                        applied,
                        status
                });
            }

            return rows;

        }, rows -> {

            table.setRows(
                    rows,
                    "No applications found for this email"
            );
        });
    }
}