package com.nexora.jobportal.service;

import java.sql.SQLException;
import java.time.LocalDate;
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

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository) {

        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    public long applyForJob(Application application)
            throws SQLException {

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
            throw new IllegalArgumentException(
                    "This job is closed.");
        }

        if (job.getLastDate().isBefore(LocalDate.now())) {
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

    public List<Application> getApplicationsByEmail(String email)
            throws SQLException {

        ValidationService.validateEmail(email);

        return applicationRepository.findByEmail(email.trim());
    }

    public List<Application> getApplicantsByJobId(long jobId)
            throws SQLException {

        if (jobId <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        return applicationRepository.findByJobId(jobId);
    }

    public void updateApplicationStatus(
            long applicationId,
            ApplicationStatus newStatus) throws SQLException {

        if (applicationId <= 0 || newStatus == null) {
            throw new IllegalArgumentException(
                    "Invalid application details.");
        }

        Optional<Application> optionalApplication =
                applicationRepository.findById(applicationId);

        if (optionalApplication.isEmpty()) {
            throw new IllegalArgumentException(
                    "Application not found.");
        }

        Application application = optionalApplication.get();

        ApplicationStatus currentStatus = application.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid status transition: "
                    + currentStatus + " to " + newStatus);
        }

        applicationRepository.updateStatus(
                applicationId, newStatus);
    }

    public boolean isValidTransition(
            ApplicationStatus current,
            ApplicationStatus next) {

        if (current == null || next == null || current == next) {
            return false;
        }

        switch (current) {

            case APPLIED:
                return next == ApplicationStatus.SHORTLISTED
                        || next == ApplicationStatus.REJECTED;

            case SHORTLISTED:
                return next == ApplicationStatus.INTERVIEW
                        || next == ApplicationStatus.REJECTED;

            case INTERVIEW:
                return next == ApplicationStatus.OFFERED
                        || next == ApplicationStatus.REJECTED;

            case OFFERED:
            case REJECTED:
                return false;

            default:
                return false;
        }
    }
}