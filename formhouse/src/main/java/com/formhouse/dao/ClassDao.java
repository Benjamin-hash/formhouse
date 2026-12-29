package com.formhouse.dao;

import com.formhouse.db.Database;
import com.formhouse.model.SchoolClass;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class ClassDao {

    private ClassDao() {}

    public static List<SchoolClass> getAll() {
        List<SchoolClass> list = new ArrayList<>();
        String sql = """
            SELECT id, name, stage, level_label, section, level_order, homeroom_teacher_id
            FROM classes
            ORDER BY level_order, section
            """;
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int hr = rs.getInt("homeroom_teacher_id");
                list.add(new SchoolClass(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("stage"),
                        rs.getString("level_label"),
                        rs.getString("section"),
                        rs.getInt("level_order"),
                        rs.wasNull() ? null : hr
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
