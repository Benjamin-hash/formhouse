package com.formhouse.dao;

import com.formhouse.db.Database;
import com.formhouse.model.Student;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class StudentDao {

    private StudentDao() {}

    public static List<Student> getActive() {
        List<Student> list = new ArrayList<>();
        String sql = """
            SELECT s.id, s.admission_no, s.first_name, s.last_name, s.gender, s.date_of_birth,
                   s.class_id, c.name AS class_name, s.status
            FROM students s
            LEFT JOIN classes c ON c.id = s.class_id
            WHERE s.status = 'ACTIVE'
            ORDER BY c.level_order, s.last_name, s.first_name
            """;
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int cid = rs.getInt("class_id");
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("admission_no"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("gender"),
                        rs.getString("date_of_birth"),
                        rs.wasNull() ? null : cid,
                        rs.getString("class_name"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static int countActive() {
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM students WHERE status = 'ACTIVE'")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
