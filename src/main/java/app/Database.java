package app;

import java.sql.*;

public class Database {
    private static final String URL  = "jdbc:oracle:thin:@//199.212.26.208:1521/SQLD";
    private static final String USER = "COMP214_M25_ers_17";
    private static final String PASS = "password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static long insertApplicant(String fullName, String phone, String edu, java.sql.Date applyDate, double salary) throws SQLException {
        String sql = "INSERT INTO applicant (full_name, contact_number, highest_education, apply_date, salary) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[] { "APPLICANT_ID" })) {

            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, edu);
            ps.setDate(4, applyDate);
            ps.setDouble(5, salary);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    // Now this is a NUMBER, safe to read as long
                    return rs.getLong(1);
                }
            }

            try (PreparedStatement ps2 = con.prepareStatement(
                    "SELECT applicant_id FROM applicant " +
                            "WHERE full_name = ? AND contact_number = ? AND apply_date = ? " +
                            "ORDER BY applicant_id DESC FETCH FIRST 1 ROWS ONLY")) {
                ps2.setString(1, fullName);
                ps2.setString(2, phone);
                ps2.setDate(3, applyDate);
                try (ResultSet rs = ps2.executeQuery()) {
                    if (rs.next()) return rs.getLong(1);
                }
            }

            throw new SQLException("Could not retrieve applicant_id.");
        }
    }


    public static void insertEmploymentApplication(long applicantId) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO employment_application (applicant_id, employment_id, status) VALUES (?, 1, 'SUBMITTED')")) {
            ps.setLong(1, applicantId);
            ps.executeUpdate();
        }
    }
}
