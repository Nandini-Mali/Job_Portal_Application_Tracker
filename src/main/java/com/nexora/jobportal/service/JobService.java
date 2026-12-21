package com.nexora.jobportal.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.nexora.jobportal.model.Job;
import com.nexora.jobportal.repository.JobRepository;

public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // Post a new job
    public long postJob(Job job) throws SQLException {

        if (job == null) {
            throw new IllegalArgumentException("Job details are required.");
        }

        ValidationService.validateJob(job);

        if (job.getLastDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Application deadline cannot be in the past.");
        }

        job.setStatus("OPEN");

        return jobRepository.save(job);
    }

    // Get all available jobs
    public List<Job> getAllOpenJobs() throws SQLException {
        return jobRepository.findAllOpenJobs();
    }

    // Search jobs
    public List<Job> searchJobs(String keyword) throws SQLException {

        if (keyword == null || keyword.isBlank()) {
            return getAllOpenJobs();
        }

        return jobRepository.searchJobs(keyword.trim());
    }

    // Get job by ID
    public Optional<Job> getJobById(long jobId) throws SQLException {

        if (jobId <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        return jobRepository.findById(jobId);
    }

    // Close a job
    public void closeJob(long jobId) throws SQLException {

        if (jobId <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        boolean updated = jobRepository.updateStatus(jobId, "CLOSED");

        if (!updated) {
            throw new IllegalArgumentException("Job not found.");
        }
    }
}