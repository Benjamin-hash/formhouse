package com.formhouse.dao;

import com.formhouse.db.Database;
import com.formhouse.model.GradeRecord;
import com.formhouse.service.GradeCalculator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class GradeDao {

    private GradeDao() {}

    public static List<GradeRecord> forClassSubject(int classId, int subjectId, int term, String year) {
        List<GradeRecord> list = new ArrayList<>();
        String sql = """
            SELECT s.id, s.first_name || ' ' || s.last_name AS full_name,
                   g.class_score, g.exam_score
            FROM students s
            LEFT JOIN grades g
              ON g.student_id = s.id
             AND g.subject_id = ?
             AND g.term = ?
             AND g.academic_year = ?
            WHERE s.class_id = ? AND s.status = 'ACTIVE'
            ORDER BY s.last_name, s.first_name
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.setInt(2, term);
            ps.setString(3, year);
            ps.setInt(4, classId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double c = rs.getDouble("class_score");
                if (rs.wasNull()) c = 0;
                double e = rs.getDouble("exam_score");
                if (rs.wasNull()) e = 0;
                list.add(new GradeRecord(rs.getInt("id"), rs.getString("full_name"), c, e));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void save(int studentId, int subjectId, int term, String year,
                            double classScore, double examScore, int enteredBy) {
        double total = GradeCalculator.total(classScore, examScore);
        String sql = """
            INSERT INTO grades (student_id, subject_id, term, academic_year,
                                class_score, exam_score, total_score, entered_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(student_id, subject_id, term, academic_year) DO UPDATE SET
                class_score = excluded.class_score,
                exam_score = excluded.exam_score,
                total_score = excluded.total_score,
                entered_by = excluded.entered_by
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.setInt(3, term);
            ps.setString(4, year);
            ps.setDouble(5, classScore);
            ps.setDouble(6, examScore);
            ps.setDouble(7, total);
            ps.setInt(8, enteredBy);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
