
package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AdminDAO {

    // 1. Register a new admin
    public boolean registerAdmin(Admin admin) throws SQLException {

        String sql = "INSERT INTO admins (name, email, password) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, admin.getName());
            ps.setString(2, admin.getEmail());
            ps.setString(3, admin.getPassword());

            int rows = ps.executeUpdate();

            if (rows > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        admin.setAdminId(rs.getInt(1));
                    }
                }

                return true;
            }
        }

        return false;
    }

    // 2. Check whether admin email already exists
    public boolean emailExists(String email) throws SQLException {

        String sql = "SELECT admin_id FROM admins WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 3. Find an admin using email
    public Admin findAdminByEmail(String email) throws SQLException {

        String sql = "SELECT admin_id, name, email, password FROM admins WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Admin(
                            rs.getInt("admin_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password")
                    );
                }
            }
        }

        return null;
    }

    // 4. Update an admin password
    public boolean updatePassword(int adminId, String newPassword)
            throws SQLException {

        String sql = "UPDATE admins SET password = ? WHERE admin_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, newPassword);
            ps.setInt(2, adminId);

            return ps.executeUpdate() > 0;
        }
    }
}
