package com.formhouse.dao;

import com.formhouse.db.Database;
import com.formhouse.model.AttendanceRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class AttendanceDao {

    private AttendanceDao() {}

    /** Roster for a class on a date. Existing marks are loaded; new rows default PRESENT. */
    public static List<AttendanceRecord> rosterForClass(int classId, String date) {
        List<AttendanceRecord> list = new ArrayList<>();
        String sql = """
            SELECT s.id, s.first_name || ' ' || s.last_name AS full_name, s.admission_no, a.status
            FROM students s
            LEFT JOIN attendance a ON a.student_id = s.id AND a.date = ?
            WHERE s.class_id = ? AND s.status = 'ACTIVE'
            ORDER BY s.last_name, s.first_name
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date);
            ps.setInt(2, classId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String status = rs.getString("status");
                if (status == null) status = "PRESENT";
                list.add(new AttendanceRecord(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("admission_no"),
                        status
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void save(int studentId, String date, String status, int markedBy) {
        String sql = """
            INSERT INTO attendance (student_id, date, status, marked_by)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(student_id, date) DO UPDATE SET
                status = excluded.status,
                marked_by = excluded.marked_by
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, date);
            ps.setString(3, status);
            ps.setInt(4, markedBy);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
