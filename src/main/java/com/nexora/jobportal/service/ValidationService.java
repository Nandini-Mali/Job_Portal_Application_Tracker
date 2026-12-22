package com.nexora.jobportal.service;

import java.math.BigDecimal;

import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.Job;

public class ValidationService {

    private ValidationService() {
    }

    public static void validateJob(Job job) {

        if (job == null) {
            throw new IllegalArgumentException("Job details are required.");
        }

        if (isBlank(job.getTitle())) {
            throw new IllegalArgumentException("Job title is required.");
        }

        if (job.getTitle().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Job title must not exceed 150 characters.");
        }

        if (isBlank(job.getCompany())) {
            throw new IllegalArgumentException("Company name is required.");
        }

        if (job.getCompany().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Company name must not exceed 150 characters.");
        }

        if (isBlank(job.getLocation())) {
            throw new IllegalArgumentException("Job location is required.");
        }

        if (isBlank(job.getJobType())) {
            throw new IllegalArgumentException("Job type is required.");
        }

        if (job.getSalaryMin() == null || job.getSalaryMax() == null) {
            throw new IllegalArgumentException("Salary details are required.");
        }

        if (job.getSalaryMin().compareTo(BigDecimal.ZERO) < 0
                || job.getSalaryMax().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Salary cannot be negative.");
        }

        if (job.getSalaryMin().compareTo(job.getSalaryMax()) > 0) {
            throw new IllegalArgumentException(
                    "Minimum salary cannot exceed maximum salary.");
        }

        if (job.getLastDate() == null) {
            throw new IllegalArgumentException(
                    "Application deadline is required.");
        }

        if (isBlank(job.getDescription())) {
            throw new IllegalArgumentException("Job description is required.");
        }

        if (job.getDescription().trim().length() > 5000) {
            throw new IllegalArgumentException(
                    "Job description must not exceed 5000 characters.");
        }
    }

    public static void validateApplication(Application application) {

        if (application == null) {
            throw new IllegalArgumentException(
                    "Application details are required.");
        }

        if (application.getJobId() <= 0) {
            throw new IllegalArgumentException("Invalid job ID.");
        }

        if (isBlank(application.getCandidateName())) {
            throw new IllegalArgumentException("Candidate name is required.");
        }

        if (application.getCandidateName().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Candidate name must not exceed 100 characters.");
        }

        validateEmail(application.getEmail());

        if (application.getPhone() == null
                || !application.getPhone().trim().matches("\\d{10}")) {
            throw new IllegalArgumentException(
                    "Enter a valid 10-digit phone number.");
        }

        if (isBlank(application.getResume())) {
            throw new IllegalArgumentException(
                    "Resume filename or link is required.");
        }

        if (application.getResume().trim().length() > 500) {
            throw new IllegalArgumentException(
                    "Resume filename or link is too long.");
        }

        if (application.getCoverNote() != null
                && application.getCoverNote().length() > 2000) {
            throw new IllegalArgumentException(
                    "Cover note must not exceed 2000 characters.");
        }
    }

    public static void validateEmail(String email) {

        if (email == null
                || !email.trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}