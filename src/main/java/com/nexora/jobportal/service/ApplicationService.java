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

        if (applicationRepository == null || jobRepository == null) {
            throw new IllegalArgumentException(
                    "Repositories are required.");
        }

        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    public long applyForJob(Application application) throws SQLException {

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

        if (job.getLastDate() == null
                || job.getLastDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Application deadline has passed.");
        }

        application.setCandidateName(
                application.getCandidateName().trim());

        application.setEmail(application.getEmail().trim().toLowerCase());

        application.setPhone(application.getPhone().trim());

        application.setResume(application.getResume().trim());

        application.setStatus(ApplicationStatus.APPLIED);

        try {
            return applicationRepository.save(application);

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "You have already applied for this job.", e);
            }

            throw e;
        }
    }

    public List<Application> getApplicationsByEmail(String email)
            throws SQLException {

        ValidationService.validateEmail(email);

        return applicationRepository.findByEmail(
                email.trim().toLowerCase());
    }

    public List<Application> getApplicantsByJobId(long jobId)
            throws SQLException {

        if (jobId <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        Optional<Job> job = jobRepository.findById(jobId);

        if (job.isEmpty()) {
            throw new IllegalArgumentException("Job not found.");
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

        boolean updated = applicationRepository.updateStatus(
                applicationId, newStatus);

        if (!updated) {
            throw new IllegalArgumentException(
                    "Unable to update application status.");
        }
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
            default:
                return false;
        }
    }
}