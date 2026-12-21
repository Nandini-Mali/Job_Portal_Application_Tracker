package com.nexora.jobportal.ui.recruiter;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.ApplicationStatus;
import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.service.ApplicationService;
import com.nexora.jobportal.service.JobService;
import com.nexora.jobportal.ui.common.AsyncRunner;
import com.nexora.jobportal.ui.common.TablePanel;
import com.nexora.jobportal.ui.common.UiKit;
import com.nexora.jobportal.util.ErrorDialog;
import com.nexora.jobportal.util.Theme;

public class ApplicantsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String ALL_STATUSES = "All statuses";

    private static final String CHOOSE_HINT =
            "Choose a job and click View Applicants";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final transient JobService jobService;
    private final transient ApplicationService applicationService;

    private final JComboBox<Job> jobBox = new JComboBox<>();

    private final JComboBox<Object> statusFilter =
            new JComboBox<>();

    private final JButton view =
            UiKit.button("View Applicants", 'V',
                    "View applicants for the selected job");

    private final JButton update =
            UiKit.button("Update Status", 'U',
                    "Update selected applicant status");

    private final JButton close =
            UiKit.button("Close Job", 'C',
                    "Close selected job");

    private final JProgressBar bar = UiKit.loadingBar();

    private final TablePanel table = new TablePanel(
            "Applicants",
            "Name",
            "Email",
            "Phone",
            "Resume",
            "Status",
            "Applied on"
    );

    private transient List<Application> current =
            new ArrayList<>();

    public ApplicantsPanel(
            JobService jobService,
            ApplicationService applicationService) {

        this.jobService = jobService;
        this.applicationService = applicationService;

        setLayout(new BorderLayout(0, UiKit.PAD_M));
        setBackground(Theme.WHITE);
        setBorder(UiKit.pagePadding());

        statusFilter.addItem(ALL_STATUSES);

        for (ApplicationStatus status : ApplicationStatus.values()) {
            statusFilter.addItem(status);
        }

        UiKit.styleCombo(statusFilter, "Status filter");
        UiKit.styleCombo(jobBox, "Job");

        jobBox.setRenderer(new DefaultListCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean focused) {

                Component component =
                        super.getListCellRendererComponent(
                                list,
                                value,
                                index,
                                selected,
                                focused
                        );

                if (value instanceof Job) {

                    Job job = (Job) value;

                    setText(
                            job.getTitle()
                            + " - "
                            + job.getCompany()
                    );
                }

                return component;
            }
        });

        JPanel top = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        top.setBackground(Theme.WHITE);

        top.add(UiKit.label("Job:", 'B', jobBox));
        top.add(jobBox);

        top.add(UiKit.label("Status:", 'S', statusFilter));
        top.add(statusFilter);

        top.add(view);

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        bottom.setBackground(Theme.WHITE);

        bottom.add(bar);
        bottom.add(update);
        bottom.add(close);

        add(top, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        table.showEmpty(CHOOSE_HINT);

        view.addActionListener(e -> loadApplicants());

        update.addActionListener(e -> updateStatus());

        close.addActionListener(e -> closeJob());

        statusFilter.addActionListener(e -> {

            if (jobBox.getSelectedItem() != null) {
                loadApplicants();
            }
        });

        jobBox.addActionListener(e -> {

            current.clear();
            table.showEmpty(CHOOSE_HINT);
        });
    }

    public void reloadJobs() {

        AsyncRunner.run(
                this,
                bar,
                controls(),
                jobService::getAllOpenJobs,
                jobs -> {

                    jobBox.removeAllItems();

                    for (Job job : jobs) {
                        jobBox.addItem(job);
                    }

                    current.clear();

                    table.showEmpty(
                            jobs.isEmpty()
                                    ? "No open jobs. Post a job first."
                                    : CHOOSE_HINT
                    );
                }
        );
    }

    private Job selectedJob() {

        Job job = (Job) jobBox.getSelectedItem();

        if (job == null) {
            ErrorDialog.showWarning(
                    this,
                    "Select a job first."
            );
        }

        return job;
    }

    private void loadApplicants() {

        Job job = selectedJob();

        if (job == null) {
            return;
        }

        final long jobId = job.getJobId();

        Object selected = statusFilter.getSelectedItem();

        final ApplicationStatus filter =
                selected instanceof ApplicationStatus
                        ? (ApplicationStatus) selected
                        : null;

        AsyncRunner.run(
                this,
                bar,
                controls(),
                () -> {

                    List<Application> all =
                            applicationService.getApplicantsByJobId(
                                    jobId
                            );

                    if (filter == null) {
                        return all;
                    }

                    List<Application> filtered =
                            new ArrayList<>();

                    for (Application app : all) {

                        if (app.getStatus() == filter) {
                            filtered.add(app);
                        }
                    }

                    return filtered;
                },
                result -> {

                    current = result;

                    List<Object[]> rows = new ArrayList<>();

                    for (Application app : result) {

                        String applied =
                                app.getAppliedAt() == null
                                        ? "-"
                                        : app.getAppliedAt().format(
                                                DATE_FORMAT
                                        );

                        rows.add(new Object[] {
                                app.getCandidateName(),
                                app.getEmail(),
                                app.getPhone(),
                                app.getResume(),
                                app.getStatus(),
                                applied
                        });
                    }

                    table.setRows(
                            rows,
                            filter == null
                                    ? "No applications yet"
                                    : "No applicants with this status"
                    );
                }
        );
    }

    private void updateStatus() {

        int row = table.selectedRow();

        if (row < 0 || row >= current.size()) {

            ErrorDialog.showWarning(
                    this,
                    "Select an applicant first."
            );

            return;
        }

        final Application application = current.get(row);

        Object choice = JOptionPane.showInputDialog(
                this,
                "New status for "
                        + application.getCandidateName() + ":",
                "Update Status",
                JOptionPane.PLAIN_MESSAGE,
                null,
                ApplicationStatus.values(),
                application.getStatus()
        );

        if (!(choice instanceof ApplicationStatus)) {
            return;
        }

        final ApplicationStatus next =
                (ApplicationStatus) choice;

        if (next == application.getStatus()) {

            ErrorDialog.showWarning(
                    this,
                    "The application already has this status."
            );

            return;
        }

        AsyncRunner.run(
                this,
                bar,
                controls(),
                () -> {

                    applicationService.updateApplicationStatus(
                            application.getApplicationId(),
                            next
                    );

                    return Boolean.TRUE;
                },
                done -> {

                    UiKit.track("updated an application status");

                    loadApplicants();
                }
        );
    }

    private void closeJob() {

        Job job = selectedJob();

        if (job == null) {
            return;
        }

        final long jobId = job.getJobId();

        if (!ErrorDialog.confirm(
                this,
                "Close \"" + job.getTitle()
                + "\"? Existing applications will be kept."
        )) {
            return;
        }

        AsyncRunner.run(
                this,
                bar,
                controls(),
                () -> {

                    jobService.closeJob(jobId);

                    return Boolean.TRUE;
                },
                done -> {

                    UiKit.track("closed a job");

                    current.clear();

                    reloadJobs();
                }
        );
    }

    private JComponent[] controls() {

        return new JComponent[] {
                view,
                update,
                close,
                jobBox,
                statusFilter
        };
    }
}