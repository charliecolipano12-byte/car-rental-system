package com.mycompany.carrentalforms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Staff accounts. The password lives in staff.password, hashed with PBKDF2 exactly
 * like the customer app (see PasswordUtil). A row that still holds a plaintext
 * password is accepted once and re-saved hashed.
 */
public class StaffDAO {

    /** Verified against when the username does not exist, so unknown users cost the same time. */
    private static final String DUMMY_HASH = PasswordUtil.encode("no-such-user".toCharArray());

    /** @return the Staff if username + password are correct, otherwise null. */
    public Staff authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT id, username, full_name, password, role FROM staff WHERE username = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    PasswordUtil.verify(DUMMY_HASH, password);
                    return null;
                }
                String stored = rs.getString("password");
                if (!PasswordUtil.verify(stored, password)) {
                    return null;
                }
                int id = rs.getInt("id");
                if (!PasswordUtil.isHashed(stored)) {
                    upgradeToHash(c, id, password);
                }
                return new Staff(id, rs.getString("username"),
                                 rs.getString("full_name"), rs.getString("role"));
            }
        }
    }

    /** Re-saves a legacy plaintext password hashed, and clears the old unused SHA-256 columns. */
    private static void upgradeToHash(Connection c, int staffId, char[] password) {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE staff SET password = ?, salt = '', password_hash = '' WHERE id = ?")) {
            ps.setString(1, PasswordUtil.encode(password));
            ps.setInt(2, staffId);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Login still succeeds; the upgrade is simply tried again next time.
        }
    }
        // ---------- admin: manage staff accounts ----------

    public java.util.List<Staff> listAll() throws SQLException {
        java.util.List<Staff> list = new java.util.ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id, username, full_name, role FROM staff ORDER BY full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Staff(rs.getInt("id"), rs.getString("username"),
                                   rs.getString("full_name"), rs.getString("role")));
            }
        }
        return list;
    }

    public void add(String username, String fullName, char[] password, String role)
            throws SQLException {
        run("INSERT INTO staff (username, full_name, password, role) VALUES (?, ?, ?, ?)",
            username, fullName, PasswordUtil.encode(password), role);
    }

    public void update(int id, String fullName, String role) throws SQLException {
        run("UPDATE staff SET full_name = ?, role = ? WHERE id = ?", fullName, role, id);
    }

    public void setPassword(int id, char[] password) throws SQLException {
        run("UPDATE staff SET password = ? WHERE id = ?", PasswordUtil.encode(password), id);
    }

    /** @return false if the person handled bookings and was therefore not deleted */
    public boolean delete(int id) throws SQLException {
        return run("DELETE FROM staff WHERE id = ? "
                 + "AND NOT EXISTS (SELECT 1 FROM bookings WHERE handled_by = ?)", id, id) == 1;
    }

    private static int run(String sql, Object... values) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            return ps.executeUpdate();
        }
    }
}
