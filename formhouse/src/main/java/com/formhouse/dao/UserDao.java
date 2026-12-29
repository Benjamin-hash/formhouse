package com.formhouse.dao;

import com.formhouse.db.Database;
import com.formhouse.model.User;
import com.formhouse.util.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class UserDao {

    private UserDao() {}

    public static User findByCredentials(String username, String password) {
        String sql = "SELECT id, username, password_hash, role, teacher_id FROM users WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String hash = rs.getString("password_hash");
                if (PasswordUtils.matches(password, hash)) {
                    int tid = rs.getInt("teacher_id");
                    Integer teacherId = rs.wasNull() ? null : tid;
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("role"),
                            teacherId
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
