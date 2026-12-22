package com.nexora.jobportal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.nexora.jobportal.config.DatabaseConfig;
import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.ApplicationStatus;
import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.repository.ApplicationRepository;
import com.nexora.jobportal.repository.JobRepository;

class ApplicationServiceTest {

    static {
        System.setProperty("jobportal.db.url",
                "jdbc:h2:mem:jobportal_tests;DB_CLOSE_DELAY=-1");
    }

    private JobService jobService;
    private ApplicationService applicationService;

    @BeforeEach
    void setUp() throws Exception {

        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("DROP ALL OBJECTS");
        }

        DatabaseConfig.initializeDatabase();

        JobRepository jobRepository = new JobRepository();

        jobService = new JobService(jobRepository);

        applicationService = new ApplicationService(
                new ApplicationRepository(),
                jobRepository
        );
    }

    @Test
    void applyForJobStoresApplication() throws Exception {

        long jobId = jobService.postJob(validJob());

        long applicationId = applicationService.applyForJob(
                validApplication(jobId));

        assertTrue(applicationId > 0);

        assertEquals(1,
                applicationService
                        .getApplicationsByEmail("candidate@example.com")
                        .size());
    }

    @Test
    void duplicateApplicationIsRejected() throws Exception {

        long jobId = jobService.postJob(validJob());

        applicationService.applyForJob(validApplication(jobId));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        validApplication(jobId)));
    }

    @Test
    void applicationForClosedJobIsRejected() throws Exception {

        long jobId = jobService.postJob(validJob());

        jobService.closeJob(jobId);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        validApplication(jobId)));
    }

    @Test
    void statusTransitionRulesAreEnforced() throws Exception {

        long jobId = jobService.postJob(validJob());

        long applicationId = applicationService.applyForJob(
                validApplication(jobId));

        applicationService.updateApplicationStatus(
                applicationId,
                ApplicationStatus.SHORTLISTED);

        assertEquals(
                ApplicationStatus.SHORTLISTED,
                applicationService
                        .getApplicantsByJobId(jobId)
                        .get(0)
                        .getStatus()
        );

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.updateApplicationStatus(
                        applicationId,
                        ApplicationStatus.OFFERED));
    }

    @Test
    void invalidEmailIsRejected() {

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.getApplicationsByEmail(
                        "not-an-email"));
    }

    private Job validJob() {

        return new Job(
                "Java Developer",
                "Example Ltd",
                "Pune",
                "FULL_TIME",
                new BigDecimal("300000"),
                new BigDecimal("500000"),
                LocalDate.now().plusDays(30),
                "Java and SQL skills required."
        );
    }

    private Application validApplication(long jobId) {

        return new Application(
                jobId,
                "Test Candidate",
                "candidate@example.com",
                "9876543210",
                "resume.pdf",
                "Interested in this role."
        );
    }
}