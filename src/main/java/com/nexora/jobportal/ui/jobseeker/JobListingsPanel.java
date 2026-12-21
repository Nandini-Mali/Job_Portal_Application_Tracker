package com.nexora.jobportal.ui.jobseeker;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.model.JobType;
import com.nexora.jobportal.service.JobService;
import com.nexora.jobportal.ui.common.AsyncRunner;
import com.nexora.jobportal.ui.common.TablePanel;
import com.nexora.jobportal.ui.common.UiKit;
import com.nexora.jobportal.util.ErrorDialog;
import com.nexora.jobportal.util.Theme;

public class JobListingsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String ALL_TYPES = "All types";

    private final JobService jobService;

    private final Consumer<Job> onApply;

    private final JTextField search =
            UiKit.textField(
                    20,
                    "Search jobs by title or location"
            );

    private final JComboBox<Object> typeFilter =
            new JComboBox<>();

    private final JButton searchButton =
            UiKit.button(
                    "Search",
                    'E',
                    "Search jobs"
            );

    private final JButton applyButton =
            UiKit.button(
                    "Apply",
                    'A',
                    "Apply for selected job"
            );

    private final JProgressBar loadingBar =
            UiKit.loadingBar();

    private final TablePanel table =
            new TablePanel(
                    "Open Jobs",
                    "Title",
                    "Company",
                    "Location",
                    "Job Type",
                    "Salary",
                    "Last Date"
            );

    private List<Job> currentJobs = new ArrayList<>();

    public JobListingsPanel(
            JobService jobService,
            Consumer<Job> onApply) {

        this.jobService = jobService;
        this.onApply = onApply;

        setLayout(new BorderLayout(0, UiKit.PAD_M));

        setBackground(Theme.WHITE);
        setBorder(UiKit.pagePadding());

        createSearchPanel();
        createBottomPanel();

        add(table, BorderLayout.CENTER);

        reload();
    }

    // Search and Filter Panel
    private void createSearchPanel() {

        JPanel topPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        10,
                        5
                )
        );

        topPanel.setBackground(Theme.WHITE);

        typeFilter.addItem(ALL_TYPES);

        for (JobType type : JobType.values()) {
            typeFilter.addItem(type);
        }

        UiKit.styleCombo(
                typeFilter,
                "Filter jobs by job type"
        );

        topPanel.add(
                UiKit.label(
                        "Search:",
                        'S',
                        search
                )
        );

        topPanel.add(search);

        topPanel.add(
                UiKit.label(
                        "Job Type:",
                        'T',
                        typeFilter
                )
        );

        topPanel.add(typeFilter);

        topPanel.add(searchButton);

        add(topPanel, BorderLayout.NORTH);

        searchButton.addActionListener(
                e -> reload()
        );

        search.addActionListener(
                e -> reload()
        );

        typeFilter.addActionListener(
                e -> reload()
        );
    }

    // Bottom Panel
    private void createBottomPanel() {

        JPanel bottomPanel = new JPanel(
                new BorderLayout(10, 0)
        );

        bottomPanel.setBackground(Theme.WHITE);

        bottomPanel.add(
                loadingBar,
                BorderLayout.WEST
        );

        bottomPanel.add(
                applyButton,
                BorderLayout.EAST
        );

        applyButton.addActionListener(
                e -> applySelected()
        );

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Load and Search Jobs
    public void reload() {

        final String keyword =
                UiKit.clean(
                        search.getText(),
                        100
                );

        Object selected =
                typeFilter.getSelectedItem();

        final JobType selectedType =
                selected instanceof JobType
                        ? (JobType) selected
                        : null;

        AsyncRunner.run(
                this,
                loadingBar,
                controls(),

                () -> {

                    List<Job> jobs =
                            jobService.searchJobs(keyword);

                    List<Job> filteredJobs =
                            new ArrayList<>();

                    for (Job job : jobs) {

                        if (selectedType == null
                                || same(
                                        job.getJobType(),
                                        selectedType.name()
                                )) {

                            filteredJobs.add(job);
                        }
                    }

                    return filteredJobs;
                },

                result -> {

                    currentJobs = result;

                    displayJobs(result);
                }
        );
    }

    // Display Jobs in Table
    private void displayJobs(List<Job> jobs) {

        List<Object[]> rows = new ArrayList<>();

        for (Job job : jobs) {

            rows.add(
                    new Object[] {

                            safe(job.getTitle()),

                            safe(job.getCompany()),

                            safe(job.getLocation()),

                            safe(job.getJobType()),

                            formatSalary(
                                    job.getSalaryMin(),
                                    job.getSalaryMax()
                            ),

                            job.getLastDate() == null
                                    ? "-"
                                    : job.getLastDate().toString()
                    }
            );
        }

        String emptyMessage;

        if (jobs.isEmpty()
                && !search.getText().trim().isEmpty()) {

            emptyMessage =
                    "Try a different keyword.";

        } else if (jobs.isEmpty()
                && typeFilter.getSelectedItem() != null
                && !ALL_TYPES.equals(
                        typeFilter.getSelectedItem().toString()
                )) {

            emptyMessage =
                    "No jobs available for this job type.";

        } else {

            emptyMessage =
                    "No open jobs available.";
        }

        table.setRows(
                rows,
                emptyMessage
        );
    }

    // Format Salary
    private String formatSalary(
            BigDecimal minimum,
            BigDecimal maximum) {

        String min = minimum == null
                ? "0"
                : minimum.toPlainString();

        String max = maximum == null
                ? "0"
                : maximum.toPlainString();

        return min + " - " + max;
    }

    // Handle Null Values
    private String safe(String value) {

        return value == null || value.isBlank()
                ? "-"
                : value;
    }

    // Apply Selected Job
    private void applySelected() {

        int selectedRow = table.selectedRow();

        if (selectedRow < 0
                || selectedRow >= currentJobs.size()) {

            ErrorDialog.showWarning(
                    this,
                    "Please select a job before clicking Apply."
            );

            return;
        }

        Job selectedJob =
                currentJobs.get(selectedRow);

        if (selectedJob == null) {

            ErrorDialog.showWarning(
                    this,
                    "Selected job is no longer available."
            );

            reload();

            return;
        }

        if (selectedJob.getStatus() == null
                || !"OPEN".equalsIgnoreCase(
                        selectedJob.getStatus()
                )) {

            ErrorDialog.showWarning(
                    this,
                    "This job is closed and cannot accept applications."
            );

            reload();

            return;
        }

        LocalDate deadline = selectedJob.getLastDate();

        if (deadline != null
                && deadline.isBefore(LocalDate.now())) {

            ErrorDialog.showWarning(
                    this,
                    "Application deadline has passed."
            );

            reload();

            return;
        }

        if (onApply != null) {

            UiKit.track("Selected job to apply");

            onApply.accept(selectedJob);

        } else {

            ErrorDialog.showError(
                    this,
                    "Apply screen is not available."
            );
        }
    }

    // Controls Disabled During Loading
    private JComponent[] controls() {

        return new JComponent[] {

                search,
                searchButton,
                typeFilter,
                applyButton
        };
    }

    // Compare Job Type
    private boolean same(
            String first,
            String second) {

        return normalize(first).equals(
                normalize(second)
        );
    }

    private String normalize(String value) {

        return value == null
                ? ""
                : value.toLowerCase()
                        .replaceAll("[^a-z]", "");
    }
}
