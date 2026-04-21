// ============================================================
//  DBConnection.java — JDBC Helper for Hostel Management System
//  Add mysql-connector-j-8.x.x.jar to your NetBeans project libraries
// ============================================================
package hostelroomallocationsystem;
import java.sql.*;
import javax.swing.JOptionPane;

public class Dbconnection {

    // ── Connection settings ──────────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/hostel_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "dbms"; // change this

    private static Connection connection = null;

    // ── Get (or create) connection ───────────────────────────
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Database connected successfully!");
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "MySQL Driver not found!\nAdd mysql-connector jar to Libraries.",
                "Driver Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Connection failed: " + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
        return connection;
    }

    // ── Close connection ─────────────────────────────────────
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔌 Connection closed.");
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════
    //  EXAMPLE METHODS — copy these into your form classes
    // ════════════════════════════════════════════════════════

    // ── 1. Register a new student ────────────────────────────
    public static boolean registerStudent(String name, String email, String phone,
                                          String gender, String course, int year) {
        String sql = "INSERT INTO student (name, email, phone, gender, course, year_of_study) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, gender);
            ps.setString(5, course);
            ps.setInt(6, year);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("registerStudent error: " + e.getMessage());
            return false;
        }
    }

    // ── 2. Get all available rooms ───────────────────────────
    public static ResultSet getAvailableRooms() {
        String sql = "SELECT room_id, room_number, room_type, " +
                     "(capacity - current_occupancy) AS beds_free, " +
                     "fee_per_month, floor_number " +
                     "FROM room WHERE status = 'Available' ORDER BY floor_number";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            System.out.println("getAvailableRooms error: " + e.getMessage());
            return null;
        }
    }

    // ── 3. Allocate room using stored procedure ──────────────
    public static String allocateRoom(int studentId, int roomId) {
        String sql = "{CALL sp_allocate_room(?, ?, ?)}";
        try (CallableStatement cs = getConnection().prepareCall(sql)) {
            cs.setInt(1, studentId);
            cs.setInt(2, roomId);
            cs.registerOutParameter(3, Types.VARCHAR);
            cs.execute();
            return cs.getString(3); // "SUCCESS: ..." or "ERROR: ..."
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    // ── 4. Search student by name ────────────────────────────
    public static ResultSet searchStudent(String keyword) {
        String sql = "SELECT s.student_id, s.name, s.course, r.room_number, " +
                     "a.status AS alloc_status " +
                     "FROM student s " +
                     "LEFT JOIN allocation a ON s.student_id = a.student_id AND a.status = 'Active' " +
                     "LEFT JOIN room r ON a.room_id = r.room_id " +
                     "WHERE s.name LIKE ? OR s.email LIKE ?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            return ps.executeQuery();
        } catch (SQLException e) {
            System.out.println("searchStudent error: " + e.getMessage());
            return null;
        }
    }

    // ── 5. Get pending fees ──────────────────────────────────
    public static ResultSet getPendingFees() {
        String sql = "SELECT * FROM vw_fee_report WHERE fee_status != 'Paid'";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            System.out.println("getPendingFees error: " + e.getMessage());
            return null;
        }
    }

    // ── 6. Mark fee as paid ──────────────────────────────────
    public static boolean markFeePaid(int feeId, String paymentMode) {
        String sql = "UPDATE fee SET status = 'Paid', paid_date = CURDATE(), " +
                     "payment_mode = ? WHERE fee_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, paymentMode);
            ps.setInt(2, feeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("markFeePaid error: " + e.getMessage());
            return false;
        }
    }

    // ── 7. Raise a complaint ─────────────────────────────────
    public static boolean raiseComplaint(int studentId, int roomId,
                                         String description, String category, String priority) {
        String sql = "INSERT INTO complaint (student_id, room_id, description, category, priority) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, roomId);
            ps.setString(3, description);
            ps.setString(4, category);
            ps.setString(5, priority);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("raiseComplaint error: " + e.getMessage());
            return false;
        }
    }

    // ── 8. Load a view into JTable (example usage) ───────────
    /*
        HOW TO USE IN A JFRAME FORM:
        ─────────────────────────────
        ResultSet rs = DBConnection.getAvailableRooms();
        jTable1.setModel(DbUtils.resultSetToTableModel(rs));
        // Requires rs2xml.jar — add to Libraries (free download)

        OR manually:
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("room_id"),
                rs.getString("room_number"),
                rs.getString("room_type"),
                rs.getInt("beds_free"),
                rs.getDouble("fee_per_month")
            });
        }
    */

    // ── Quick connection test (run this first!) ──────────────
    public static void main(String[] args) {
        Connection conn = Dbconnection.getConnection();
        if (conn != null) {
            System.out.println("✅ Connection test passed!");
            closeConnection();
        } else {
            System.out.println("❌ Connection test failed.");
        }
    }
}