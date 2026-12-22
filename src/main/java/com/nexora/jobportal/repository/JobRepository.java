package com.nexora.jobportal.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.nexora.jobportal.config.DatabaseConfig;
import com.nexora.jobportal.model.Job;

public class JobRepository {

    public long save(Job job) throws SQLException {

        String sql = """
                INSERT INTO jobs
                (title, company, location, job_type,
                 salary_min, salary_max, last_date,
                 description, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, job.getTitle());
            ps.setString(2, job.getCompany());
            ps.setString(3, job.getLocation());
            ps.setString(4, job.getJobType());
            ps.setBigDecimal(5, job.getSalaryMin());
            ps.setBigDecimal(6, job.getSalaryMax());
            ps.setObject(7, job.getLastDate());
            ps.setString(8, job.getDescription());
            ps.setString(9, "OPEN");

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Job creation failed.");
    }

    public List<Job> findAllOpenJobs()
            throws SQLException {

        String sql = """
                SELECT * FROM jobs
                WHERE status = 'OPEN'
                AND last_date >= CURRENT_DATE
                ORDER BY job_id DESC
                """;

        List<Job> jobs = new ArrayList<>();

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                jobs.add(mapJob(rs));
            }
        }

        return jobs;
    }

    public List<Job> searchJobs(String keyword)
            throws SQLException {

        String sql = """
                SELECT * FROM jobs
                WHERE status = 'OPEN'
                AND last_date >= CURRENT_DATE
                AND (
                    LOWER(title) LIKE ?
                    OR LOWER(location) LIKE ?
                )
                ORDER BY job_id DESC
                """;

        List<Job> jobs = new ArrayList<>();

        String searchValue =
                "%" + keyword.toLowerCase() + "%";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, searchValue);
            ps.setString(2, searchValue);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapJob(rs));
                }
            }
        }

        return jobs;
    }

    public Optional<Job> findById(long jobId)
            throws SQLException {

        String sql =
                "SELECT * FROM jobs WHERE job_id = ?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, jobId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapJob(rs));
                }
            }
        }

        return Optional.empty();
    }

    public boolean updateStatus(
            long jobId,
            String status) throws SQLException {

        String sql = """
                UPDATE jobs
                SET status = ?
                WHERE job_id = ?
                """;

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setLong(2, jobId);

            return ps.executeUpdate() > 0;
        }
    }

    private Job mapJob(ResultSet rs)
            throws SQLException {

        Job job = new Job();

        job.setJobId(rs.getLong("job_id"));
        job.setTitle(rs.getString("title"));
        job.setCompany(rs.getString("company"));
        job.setLocation(rs.getString("location"));
        job.setJobType(rs.getString("job_type"));
        job.setSalaryMin(rs.getBigDecimal("salary_min"));
        job.setSalaryMax(rs.getBigDecimal("salary_max"));

        job.setLastDate(
                rs.getObject(
                        "last_date",
                        java.time.LocalDate.class
                )
        );

        job.setDescription(rs.getString("description"));
        job.setStatus(rs.getString("status"));

        return job;
    }
}
