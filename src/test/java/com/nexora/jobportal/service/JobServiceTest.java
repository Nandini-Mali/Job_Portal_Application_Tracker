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
import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.repository.JobRepository;

class JobServiceTest {

    static {
        System.setProperty("jobportal.db.url",
                "jdbc:h2:mem:jobportal_tests;DB_CLOSE_DELAY=-1");
    }

    private JobService jobService;

    @BeforeEach
    void setUp() throws Exception {

        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("DROP ALL OBJECTS");
        }

        DatabaseConfig.initializeDatabase();

        jobService = new JobService(new JobRepository());
    }

    @Test
    void postJobStoresValidJob() throws Exception {

        long id = jobService.postJob(validJob());

        assertTrue(id > 0);
        assertEquals(1, jobService.getAllOpenJobs().size());
    }

    @Test
    void postJobRejectsMissingTitle() {

        Job job = validJob();
        job.setTitle(" ");

        assertThrows(IllegalArgumentException.class,
                () -> jobService.postJob(job));
    }

    @Test
    void postJobRejectsPastDeadline() {

        Job job = validJob();
        job.setLastDate(LocalDate.now().minusDays(1));

        assertThrows(IllegalArgumentException.class,
                () -> jobService.postJob(job));
    }

    @Test
    void closeJobChangesStatusAndRemovesItFromOpenListings()
            throws Exception {

        long id = jobService.postJob(validJob());

        jobService.closeJob(id);

        assertTrue(jobService.getAllOpenJobs().isEmpty());

        assertEquals("CLOSED",
                jobService.getJobById(id).orElseThrow().getStatus());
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
}