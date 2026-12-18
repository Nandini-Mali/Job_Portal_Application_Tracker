package com.nexora.jobportal.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.ApplicationStatus;
import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.repository.ApplicationRepository;
import com.nexora.jobportal.repository.JobRepository;

public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    public ApplicationService() {
        this.applicationRepository = new ApplicationRepository();
        this.jobRepository = new JobRepository();
    }

    // Submit a job application
    public long applyForJob(Application application) throws SQLException {

        if (application == null) {
            throw new IllegalArgumentException(
                    "Application details are required.");
        }

        ValidationService.validateApplication(application);

        Optional<Job> optionalJob =
                jobRepository.findById(application.getJobId());

        if (optionalJob.isEmpty()) {
            throw new IllegalArgumentException("Job not found.");
        }

        Job job = optionalJob.get();

        if (!"OPEN".equalsIgnoreCase(job.getStatus())) {
            throw new IllegalArgumentException("This job is closed.");
        }

        if (job.getLastDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Application deadline has passed.");
        }

        application.setStatus(ApplicationStatus.APPLIED);

        try {
            return applicationRepository.save(application);
        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "You have already applied for this job.");
            }

            throw e;
        }
    }

    // View candidate applications
    public List<Application> getApplicationsByEmail(String email)
            throws SQLException {

        ValidationService.validateEmail(email);

        return applicationRepository.findByEmail(email.trim());
    }

    // View applicants for a job
    public List<Application> getApplicantsByJobId(long jobId)
            throws SQLException {

        if (jobId <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        return applicationRepository.findByJobId(jobId);
    }

    // Update application status
    public void updateApplicationStatus(
            long applicationId, ApplicationStatus newStatus)
            throws SQLException {

        if (applicationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid application ID.");
        }

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Application status is required.");
        }

        if (newStatus == ApplicationStatus.APPLIED) {
            throw new IllegalArgumentException(
                    "Cannot change an application back to APPLIED.");
        }

        boolean updated = applicationRepository.updateStatus(
                applicationId, newStatus);

        if (!updated) {
            throw new IllegalArgumentException(
                    "Application not found.");
        }
    }
}