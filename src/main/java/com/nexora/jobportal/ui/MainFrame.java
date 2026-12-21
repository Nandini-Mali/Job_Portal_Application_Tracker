package com.nexora.jobportal.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import com.nexora.jobportal.repository.ApplicationRepository;
import com.nexora.jobportal.repository.JobRepository;
import com.nexora.jobportal.service.ApplicationService;
import com.nexora.jobportal.service.JobService;
import com.nexora.jobportal.ui.common.RolePanel;
import com.nexora.jobportal.ui.jobseeker.ApplyJobPanel;
import com.nexora.jobportal.ui.jobseeker.JobListingsPanel;
import com.nexora.jobportal.ui.jobseeker.MyApplicationsPanel;
import com.nexora.jobportal.ui.recruiter.ApplicantsPanel;
import com.nexora.jobportal.ui.recruiter.PostJobPanel;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    private final JobService jobService;
    private final ApplicationService applicationService;

    private static final Color DARK = new Color(30, 30, 30);
    private static final Color WHITE = Color.WHITE;
    private static final Color LIGHT_GREY = new Color(245, 245, 245);
    private static final Color TEXT_GREY = new Color(105, 105, 105);

    private JPanel dashboard;

    public MainFrame() {

        jobService = new JobService(new JobRepository());

        applicationService = new ApplicationService(
                new ApplicationRepository(),
                new JobRepository()
        );

        setTitle("Job Portal and Application Tracker");
        setSize(1150, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createWelcomeScreen(), "WELCOME");
        mainPanel.add(new RolePanel(this::openDashboard), "ROLE");

        add(mainPanel);

        cardLayout.show(mainPanel, "WELCOME");
    }

    private JPanel createWelcomeScreen() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT_GREY);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 20, 15, 20);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(WHITE);

        contentPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 225, 225), 1
                        ),
                        BorderFactory.createEmptyBorder(55, 75, 55, 75)
                )
        );

        GridBagConstraints contentGbc = new GridBagConstraints();

        contentGbc.gridx = 0;
        contentGbc.anchor = GridBagConstraints.CENTER;
        contentGbc.insets = new Insets(15, 10, 15, 10);

        JLabel badge = new JLabel(
                "WELCOME TO YOUR CAREER JOURNEY"
        );

        badge.setFont(new Font("Arial", Font.BOLD, 13));
        badge.setForeground(TEXT_GREY);

        contentPanel.add(badge, contentGbc);

        contentGbc.gridy = 1;

        JLabel title = new JLabel(
                "<html><center>JOB PORTAL<br>"
                + "AND APPLICATION TRACKER</center></html>",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setForeground(DARK);

        contentPanel.add(title, contentGbc);

        contentGbc.gridy = 2;

        JLabel subtitle = new JLabel(
                "<html><center>Discover opportunities.<br>"
                + "Apply for jobs. Track your career journey.</center></html>",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 17));
        subtitle.setForeground(TEXT_GREY);

        contentPanel.add(subtitle, contentGbc);

        contentGbc.gridy = 3;

        JButton startButton = createButton("GET STARTED");

        startButton.addActionListener(e ->
                cardLayout.show(mainPanel, "ROLE")
        );

        contentPanel.add(startButton, contentGbc);

        panel.add(contentPanel, gbc);

        return panel;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(DARK);
        button.setForeground(WHITE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setPreferredSize(new Dimension(190, 48));

        button.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        return button;
    }

    public void openDashboard(String role) {

        if ("BACK".equals(role)) {
            cardLayout.show(mainPanel, "WELCOME");
            return;
        }

        if (dashboard != null) {
            mainPanel.remove(dashboard);
            dashboard = null;
        }

        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.setBackground(WHITE);
        tabs.setForeground(DARK);

        if (RolePanel.JOB_SEEKER.equals(role)) {

            ApplyJobPanel applyPanel =
                    new ApplyJobPanel(applicationService);

            JobListingsPanel listingsPanel =
                    new JobListingsPanel(jobService, selectedJob -> {

                applyPanel.setJob(selectedJob);

                JDialog dialog = new JDialog(
                        this,
                        "Apply for Job",
                        true
                );

                dialog.setDefaultCloseOperation(
                        JDialog.DISPOSE_ON_CLOSE
                );

                dialog.setSize(650, 600);
                dialog.setLocationRelativeTo(this);

                dialog.setContentPane(applyPanel);
                dialog.setVisible(true);
            });

            tabs.addTab("Job Listings", listingsPanel);

            tabs.addTab(
                    "My Applications",
                    new MyApplicationsPanel(
                            applicationService,
                            jobService
                    )
            );

        } else if (RolePanel.RECRUITER.equals(role)) {

            PostJobPanel postJobPanel =
                    new PostJobPanel(jobService);

            ApplicantsPanel applicantsPanel =
                    new ApplicantsPanel(
                            jobService,
                            applicationService
                    );

            tabs.addTab("Post Job", postJobPanel);
            tabs.addTab("Applicants", applicantsPanel);

            applicantsPanel.reloadJobs();

        } else {
            return;
        }

        dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(WHITE);

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(DARK);

        header.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel roleLabel = new JLabel(
                "JOB PORTAL  |  " + role
        );

        roleLabel.setForeground(WHITE);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JButton changeRole = createButton("CHANGE ROLE");

        changeRole.addActionListener(e ->
                cardLayout.show(mainPanel, "ROLE")
        );

        header.add(roleLabel, BorderLayout.WEST);
        header.add(changeRole, BorderLayout.EAST);

        dashboard.add(header, BorderLayout.NORTH);
        dashboard.add(tabs, BorderLayout.CENTER);

        mainPanel.add(dashboard, "DASHBOARD");

        cardLayout.show(mainPanel, "DASHBOARD");
    }
}