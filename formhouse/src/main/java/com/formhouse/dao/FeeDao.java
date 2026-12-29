package com.formhouse.dao;

import com.formhouse.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class FeeDao {

    private FeeDao() {}

    public static final class FeeRow {
        public final int feeId;
        public final String studentName;
        public final String className;
        public final int term;
        public final String year;
        public final double amountDue;
        public final double amountPaid;
        public final String status;

        public FeeRow(int feeId, String studentName, String className, int term,
                      String year, double amountDue, double amountPaid, String status) {
            this.feeId = feeId;
            this.studentName = studentName;
            this.className = className;
            this.term = term;
            this.year = year;
            this.amountDue = amountDue;
            this.amountPaid = amountPaid;
            this.status = status;
        }
    }

    /** Create bills for every active student for the given term/year using fee_structures. */
    public static int generateBills(int term, String year) {
        String sql = """
            INSERT OR IGNORE INTO fees (student_id, term, academic_year, amount_due, amount_paid, status)
            SELECT s.id, ?, ?, fs.amount, 0, 'UNPAID'
            FROM students s
            JOIN classes c ON c.id = s.class_id
            JOIN fee_structures fs ON fs.level_label = c.level_label AND fs.term = ?
            WHERE s.status = 'ACTIVE'
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, term);
            ps.setString(2, year);
            ps.setInt(3, term);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static List<FeeRow> list(int term, String year) {
        List<FeeRow> list = new ArrayList<>();
        String sql = """
            SELECT f.id, s.first_name || ' ' || s.last_name AS full_name, c.name AS class_name,
                   f.term, f.academic_year, f.amount_due, f.amount_paid, f.status
            FROM fees f
            JOIN students s ON s.id = f.student_id
            LEFT JOIN classes c ON c.id = s.class_id
            WHERE f.term = ? AND f.academic_year = ?
            ORDER BY c.level_order, s.last_name
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, term);
            ps.setString(2, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new FeeRow(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("class_name"),
                        rs.getInt("term"),
                        rs.getString("academic_year"),
                        rs.getDouble("amount_due"),
                        rs.getDouble("amount_paid"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void recordPayment(int feeId, double amount, int receivedBy) {
        String paySql = "INSERT INTO fee_payments (fee_id, amount, received_by) VALUES (?, ?, ?)";
        String updSql = """
            UPDATE fees SET
                amount_paid = amount_paid + ?,
                status = CASE
                    WHEN amount_paid + ? >= amount_due THEN 'PAID'
                    WHEN amount_paid + ? > 0 THEN 'PARTIAL'
                    ELSE 'UNPAID'
                END
            WHERE id = ?
            """;
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pay = conn.prepareStatement(paySql);
                 PreparedStatement upd = conn.prepareStatement(updSql)) {
                pay.setInt(1, feeId);
                pay.setDouble(2, amount);
                pay.setInt(3, receivedBy);
                pay.executeUpdate();

                upd.setDouble(1, amount);
                upd.setDouble(2, amount);
                upd.setDouble(3, amount);
                upd.setInt(4, feeId);
                upd.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static double totalUnpaid(int term, String year) {
        String sql = """
            SELECT COALESCE(SUM(amount_due - amount_paid), 0)
            FROM fees WHERE term = ? AND academic_year = ? AND status != 'PAID'
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, term);
            ps.setString(2, year);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
