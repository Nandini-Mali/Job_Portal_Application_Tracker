package com.nexora.jobportal.model;

import java.time.LocalDateTime;

public class Application {

    private long applicationId;
    private long jobId;
    private String candidateName;
    private String email;
    private String phone;
    private String resume;
    private String coverNote;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;

    public Application() {
    }

    public Application(long jobId, String candidateName,
                       String email, String phone,
                       String resume, String coverNote) {

        this.jobId = jobId;
        this.candidateName = candidateName;
        this.email = email;
        this.phone = phone;
        this.resume = resume;
        this.coverNote = coverNote;
        this.status = ApplicationStatus.APPLIED;
        this.appliedAt = LocalDateTime.now();
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public long getJobId() {
        return jobId;
    }

    public void setJobId(long jobId) {
        this.jobId = jobId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public String getCoverNote() {
        return coverNote;
    }

    public void setCoverNote(String coverNote) {
        this.coverNote = coverNote;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }
}