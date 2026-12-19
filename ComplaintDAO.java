package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComplaintDAO {

    public static boolean addComplaint(
            String studentId,
            String roomNo,
            String department,
            String title,
            String description,
            String date) {

        String sql =
                "INSERT INTO complaints " +
                "(student_id, room_no, department, title, description, status, created_at) " +
                "VALUES (?, ?, ?, ?, ?, 'Pending', ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, roomNo);
            ps.setString(3, department);
            ps.setString(4, title);
            ps.setString(5, description);
            ps.setString(6, date);

            int rows = ps.executeUpdate();

            System.out.println("Complaint inserted. Rows affected: " + rows);

            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Map<String, String>> getStudentComplaints(
            String studentId) {

        List<Map<String, String>> list = new ArrayList<>();

        String sql =
                "SELECT id, title, department, created_at, status " +
                "FROM complaints WHERE student_id=? ORDER BY id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Map<String, String> row = new HashMap<>();

                row.put("id", rs.getString("id"));
                row.put("title", rs.getString("title"));
                row.put("department", rs.getString("department"));
                row.put("date", rs.getString("created_at"));
                row.put("status", rs.getString("status"));

                list.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static Map<String, Integer> getDashboardCounts(
            String studentId) {

        Map<String, Integer> counts = new HashMap<>();

        counts.put("total", 0);
        counts.put("pending", 0);
        counts.put("resolved", 0);

        String sql =
                "SELECT " +
                "COUNT(*) AS total, " +
                "COALESCE(SUM(CASE WHEN status='Pending' THEN 1 ELSE 0 END),0) AS pending, " +
                "COALESCE(SUM(CASE WHEN status='Approved' THEN 1 ELSE 0 END),0) AS approved " +
                "FROM complaints WHERE student_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                counts.put("total", rs.getInt("total"));
                counts.put("pending", rs.getInt("pending"));
                counts.put("resolved", rs.getInt("approved"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return counts;
    }

    public static List<Map<String, String>> getAllComplaints() {

        List<Map<String, String>> list = new ArrayList<>();

        String sql =
                "SELECT id, student_id, room_no, department, " +
                "title, description, status, created_at " +
                "FROM complaints ORDER BY id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, String> row = new HashMap<>();

                row.put("id", rs.getString("id"));
                row.put("student_id", rs.getString("student_id"));
                row.put("room_no", rs.getString("room_no"));
                row.put("department", rs.getString("department"));
                row.put("title", rs.getString("title"));
                row.put("description", rs.getString("description"));
                row.put("status", rs.getString("status"));
                row.put("date", rs.getString("created_at"));

                list.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static boolean updateStatus(int id, String status) {

        String sql =
                "UPDATE complaints SET status=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            System.out.println("Status updated. Rows affected: " + rows);

            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}