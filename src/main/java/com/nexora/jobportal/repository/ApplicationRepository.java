package com.nexora.jobportal.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.nexora.jobportal.config.DatabaseConfig;
import com.nexora.jobportal.model.Application;
import com.nexora.jobportal.model.ApplicationStatus;

public class ApplicationRepository {

    public long save(Application application)
            throws SQLException {

        String sql = """
                INSERT INTO applications
                (job_id, candidate_name, email, phone,
                 resume, cover_note, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, application.getJobId());
            ps.setString(2, application.getCandidateName());
            ps.setString(3, application.getEmail());
            ps.setString(4, application.getPhone());
            ps.setString(5, application.getResume());
            ps.setString(6, application.getCoverNote());

            ps.setString(
                    7,
                    ApplicationStatus.APPLIED.name()
            );

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException(
                "Application submission failed."
        );
    }

    public Optional<Application> findById(
            long applicationId) throws SQLException {

        String sql = """
                SELECT * FROM applications
                WHERE application_id = ?
                """;

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, applicationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapApplication(rs));
                }
            }
        }

        return Optional.empty();
    }

    public List<Application> findByEmail(String email)
            throws SQLException {

        String sql = """
                SELECT * FROM applications
                WHERE LOWER(email) = LOWER(?)
                ORDER BY applied_at DESC
                """;

        List<Application> applications =
                new ArrayList<>();

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapApplication(rs));
                }
            }
        }

        return applications;
    }

    public List<Application> findByJobId(long jobId)
            throws SQLException {

        String sql = """
                SELECT * FROM applications
                WHERE job_id = ?
                ORDER BY applied_at DESC
                """;

        List<Application> applications =
                new ArrayList<>();

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, jobId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapApplication(rs));
                }
            }
        }

        return applications;
    }

    public boolean updateStatus(
            long applicationId,
            ApplicationStatus status) throws SQLException {

        String sql = """
                UPDATE applications
                SET status = ?
                WHERE application_id = ?
                """;

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, applicationId);

            return ps.executeUpdate() > 0;
        }
    }

    private Application mapApplication(ResultSet rs)
            throws SQLException {

        Application application = new Application();

        application.setApplicationId(
                rs.getLong("application_id")
        );

        application.setJobId(
                rs.getLong("job_id")
        );

        application.setCandidateName(
                rs.getString("candidate_name")
        );

        application.setEmail(
                rs.getString("email")
        );

        application.setPhone(
                rs.getString("phone")
        );

        application.setResume(
                rs.getString("resume")
        );

        application.setCoverNote(
                rs.getString("cover_note")
        );

        application.setStatus(
                ApplicationStatus.valueOf(
                        rs.getString("status")
                )
        );

        Timestamp timestamp =
                rs.getTimestamp("applied_at");

        if (timestamp != null) {
            application.setAppliedAt(
                    timestamp.toLocalDateTime()
            );
        }

        return application;
    }
}
