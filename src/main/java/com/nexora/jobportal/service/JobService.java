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
        if (jobRepository == null) {
            throw new IllegalArgumentException(
                    "Job repository is required.");
        }

        this.jobRepository = jobRepository;
    }

    public long postJob(Job job) throws SQLException {

        ValidationService.validateJob(job);

        if (job.getLastDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Application deadline cannot be in the past.");
        }

        job.setTitle(job.getTitle().trim());
        job.setCompany(job.getCompany().trim());
        job.setLocation(job.getLocation().trim());
        job.setJobType(job.getJobType().trim());
        job.setDescription(job.getDescription().trim());
        job.setStatus("OPEN");

        return jobRepository.save(job);
    }

    public List<Job> getAllOpenJobs() throws SQLException {
        return jobRepository.findAllOpenJobs();
    }

    public List<Job> searchJobs(String keyword) throws SQLException {

        if (keyword == null || keyword.isBlank()) {
            return getAllOpenJobs();
        }

        return jobRepository.searchJobs(keyword.trim());
    }

    public Optional<Job> getJobById(long jobId) throws SQLException {

        if (jobId <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        return jobRepository.findById(jobId);
    }

    public void closeJob(long jobId) throws SQLException {

        if (jobId <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        Optional<Job> job = jobRepository.findById(jobId);

        if (job.isEmpty()) {
            throw new IllegalArgumentException("Job not found.");
        }

        if ("CLOSED".equalsIgnoreCase(job.get().getStatus())) {
            throw new IllegalArgumentException("Job is already closed.");
        }

        boolean updated = jobRepository.updateStatus(jobId, "CLOSED");

        if (!updated) {
            throw new IllegalArgumentException("Unable to close job.");
        }
    }
}