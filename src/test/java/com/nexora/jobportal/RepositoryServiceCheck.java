package com.nexora.jobportal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.nexora.jobportal.config.DatabaseConfig;
import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.ApplicationStatus;
import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.service.ApplicationService;
import com.nexora.jobportal.service.JobService;

public class RepositoryServiceCheck {

    public static void main(String[] args) {

        try {
            // 1. Initialize database
            DatabaseConfig.initializeDatabase();
            System.out.println("Database initialized successfully!");

            JobService jobService = new JobService();
            ApplicationService applicationService =
                    new ApplicationService();

            // 2. Create a sample job
            Job job = new Job(
                    "Java Developer",
                    "Tech Solutions",
                    "Pune",
                    "FULL_TIME",
                    new BigDecimal("300000"),
                    new BigDecimal("600000"),
                    LocalDate.now().plusDays(30),
                    "Java developer job opportunity."
            );

            long jobId = jobService.postJob(job);

            System.out.println("Job created successfully!");
            System.out.println("Job ID: " + jobId);

            // 3. Display all open jobs
            System.out.println("\nAvailable Jobs:");

            jobService.getAllOpenJobs().forEach(j ->
                    System.out.println(
                            j.getTitle() + " - " + j.getCompany()
                    )
            );

            // 4. Submit an application
            String email = "test" + UUID.randomUUID()
                    + "@example.com";

            Application application = new Application(
                    jobId,
                    "Test Candidate",
                    email,
                    "9876543210",
                    "resume.pdf",
                    "I am interested in this job."
            );

            long applicationId =
                    applicationService.applyForJob(application);

            System.out.println("\nApplication submitted!");
            System.out.println("Application ID: " + applicationId);

            // 5. View candidate applications
            System.out.println("\nCandidate Applications:");

            applicationService.getApplicationsByEmail(email)
                    .forEach(a ->
                            System.out.println(
                                    a.getCandidateName()
                                    + " - " + a.getStatus()
                            )
                    );

            // 6. View applicants for a job
            System.out.println("\nJob Applicants:");

            applicationService.getApplicantsByJobId(jobId)
                    .forEach(a ->
                            System.out.println(a.getCandidateName())
                    );

            // 7. Update application status
            applicationService.updateApplicationStatus(
                    applicationId,
                    ApplicationStatus.SHORTLISTED
            );

            System.out.println("\nApplication status updated!");

            System.out.println("\nALL TESTS COMPLETED SUCCESSFULLY!");

        } catch (Exception e) {

            System.out.println("TEST FAILED!");
            e.printStackTrace();
        }
    }
}