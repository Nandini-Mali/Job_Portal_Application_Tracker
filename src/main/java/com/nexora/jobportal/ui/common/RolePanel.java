package com.nexora.jobportal.ui.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class RolePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String JOB_SEEKER = "JOB SEEKER";
    public static final String RECRUITER = "RECRUITER";

    private static final Color DARK = new Color(30, 30, 30);
    private static final Color WHITE = Color.WHITE;
    private static final Color BACKGROUND = new Color(245, 245, 245);
    private static final Color GREY = new Color(105, 105, 105);
    private static final Color BORDER = new Color(220, 220, 220);

    public RolePanel(Consumer<String> roleSelected) {

        setLayout(new BorderLayout(20, 30));
        setBackground(BACKGROUND);

        // Heading
        JLabel heading = new JLabel(
                "CHOOSE YOUR ROLE",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(DARK);

        JLabel subtitle = new JLabel(
                "Select how you want to continue",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(GREY);

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 8));
        headingPanel.setBackground(BACKGROUND);

        headingPanel.setBorder(
                BorderFactory.createEmptyBorder(65, 20, 15, 20)
        );

        headingPanel.add(heading);
        headingPanel.add(subtitle);

        add(headingPanel, BorderLayout.NORTH);

        // Cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 35, 20));
        cardsPanel.setBackground(BACKGROUND);

        cardsPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 110, 75, 110)
        );

        JPanel seekerCard = createRoleCard(
                "JOB SEEKER",
                "<html><center>Explore job opportunities<br>"
                + "Apply for jobs<br>"
                + "Track your applications</center></html>",
                () -> roleSelected.accept(JOB_SEEKER)
        );

        JPanel recruiterCard = createRoleCard(
                "RECRUITER",
                "<html><center>Post job opportunities<br>"
                + "Manage applicants<br>"
                + "Update application status</center></html>",
                () -> roleSelected.accept(RECRUITER)
        );

        cardsPanel.add(seekerCard);
        cardsPanel.add(recruiterCard);

        add(cardsPanel, BorderLayout.CENTER);
     // Back Button
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(BACKGROUND);
        bottomPanel.setBorder(
                BorderFactory.createEmptyBorder(0, 110, 25, 110)
        );

        JButton backButton = new JButton("← BACK");

        backButton.setFont(new Font("Arial", Font.BOLD, 13));
        backButton.setForeground(DARK);
        backButton.setBackground(WHITE);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backButton.addActionListener(e -> roleSelected.accept("BACK"));

        bottomPanel.add(backButton, BorderLayout.WEST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createRoleCard(
            String title,
            String description,
            Runnable action
    ) {

        JPanel card = new JPanel(new BorderLayout(15, 20));

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1),
                        BorderFactory.createEmptyBorder(35, 25, 35, 25)
                )
        );

        // Title
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));
        titleLabel.setForeground(DARK);

        // Description
        JLabel descriptionLabel = new JLabel(
                description,
                SwingConstants.CENTER
        );

        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        descriptionLabel.setForeground(GREY);

        // Button
        JButton selectButton = new JButton("CONTINUE");

        selectButton.setFont(new Font("Arial", Font.BOLD, 13));
        selectButton.setBackground(DARK);
        selectButton.setForeground(WHITE);

        selectButton.setFocusPainted(false);
        selectButton.setBorderPainted(false);
        selectButton.setOpaque(true);

        selectButton.setPreferredSize(new Dimension(160, 46));
        selectButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        selectButton.addActionListener(e -> action.run());

        // Button hover effect
        selectButton.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                selectButton.setBackground(new Color(75, 75, 75));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                selectButton.setBackground(DARK);
            }
        });

        // Card hover effect
        card.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        new Color(140, 140, 140), 2
                                ),
                                BorderFactory.createEmptyBorder(
                                        34, 24, 34, 24
                                )
                        )
                );
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(BORDER, 1),
                                BorderFactory.createEmptyBorder(
                                        35, 25, 35, 25
                                )
                        )
                );
            }
        });

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(descriptionLabel, BorderLayout.CENTER);
        card.add(selectButton, BorderLayout.SOUTH);

        return card;
    }
}