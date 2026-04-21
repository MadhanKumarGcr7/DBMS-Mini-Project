// ============================================================
//  HostelManagementSystem.java  — v2.0  (Admin Login + Full CRUD)
//  Requires: mysql-connector-j-8.x.x.jar in classpath
//  DB:        hostel_db  (run hostel_db_complete.sql first)
// ============================================================

import hostelroomallocationsystem.Dbconnection;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class HostelManagementSystem extends JFrame {

    // ── Colour Palette ──────────────────────────────────────
    private static final Color BG_DARK      = new Color(18,  18,  35);
    private static final Color BG_PANEL     = new Color(28,  28,  50);
    private static final Color BG_CARD      = new Color(38,  38,  65);
    private static final Color ACCENT       = new Color(99,  102, 241);
    private static final Color ACCENT_HOVER = new Color(129, 132, 255);
    private static final Color SUCCESS      = new Color(34,  197, 94);
    private static final Color DANGER       = new Color(239, 68,  68);
    private static final Color WARNING      = new Color(251, 191, 36);
    private static final Color TEXT_PRIMARY = new Color(240, 240, 255);
    private static final Color TEXT_MUTED   = new Color(148, 148, 180);
    private static final Color BORDER_COLOR = new Color(60,  60,  90);

    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_NORMAL  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);

    // ── Hardcoded admin credentials (replace with DB lookup for production) ──
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "hostel123";

    // ── Main state ──────────────────────────────────────────
    private JPanel     contentPanel;
    private CardLayout cardLayout;
    private JLabel     statusLabel;

    // ── Dashboard stat labels ───────────────────────────────
    private JLabel lblTotalStudents, lblAvailRooms, lblPendingFees, lblPendingComplaints;

    // ── Table models ────────────────────────────────────────
    private DefaultTableModel studentModel;
    private DefaultTableModel roomModel;
    private DefaultTableModel allocModel;
    private DefaultTableModel feeModel;
    private DefaultTableModel complaintModel;

    // ── Search field ────────────────────────────────────────
    private JTextField studentSearch;

    // ════════════════════════════════════════════════════════
    //  ENTRY POINT — show login first
    // ════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(LoginDialog::showLogin);
    }

    // ════════════════════════════════════════════════════════
    //  LOGIN DIALOG
    // ════════════════════════════════════════════════════════
    static class LoginDialog extends JDialog {

        private static final Color BG      = new Color(18, 18, 35);
        private static final Color CARD    = new Color(38, 38, 65);
        private static final Color ACC     = new Color(99, 102, 241);
        private static final Color BORDER  = new Color(60, 60, 90);
        private static final Color FG      = new Color(240, 240, 255);
        private static final Color MUTED   = new Color(148, 148, 180);
        private static final Color DANGER  = new Color(239, 68, 68);

        private JTextField     userField;
        private JPasswordField passField;
        private JLabel         errLabel;

        public static void showLogin() {
            LoginDialog dlg = new LoginDialog();
            dlg.setVisible(true);
        }

        public LoginDialog() {
            super((Frame) null, "Hostel Management — Admin Login", true);
            setSize(420, 520);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setResizable(false);
            buildUI();
        }

        private void buildUI() {
            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(BG);
            setContentPane(root);

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(CARD);
            card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(36, 40, 36, 40)));
            card.setMaximumSize(new Dimension(340, 440));

            // Logo / title
            JLabel logo = new JLabel("🏨", SwingConstants.CENTER);
            logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel title = new JLabel("Hostel MS", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 24));
            title.setForeground(ACC);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel sub = new JLabel("Admin Login Portal", SwingConstants.CENTER);
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            sub.setForeground(MUTED);
            sub.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Username
            JLabel uLbl = leftLabel("Username");
            userField = styledField();

            // Password
            JLabel pLbl = leftLabel("Password");
            passField = new JPasswordField();
            styleField(passField);

            // Error
            errLabel = new JLabel(" ");
            errLabel.setForeground(DANGER);
            errLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            errLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Login button
            JButton loginBtn = new JButton("Login  →");
            loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            loginBtn.setBackground(ACC);
            loginBtn.setForeground(Color.YELLOW);
            loginBtn.setFocusPainted(false);
            loginBtn.setBorder(new EmptyBorder(10, 24, 10, 24));
            loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            loginBtn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { loginBtn.setBackground(new Color(129, 132, 255)); }
                public void mouseExited(MouseEvent e)  { loginBtn.setBackground(ACC); }
            });
            loginBtn.addActionListener(e -> attemptLogin());

            // Allow Enter key
            passField.addActionListener(e -> attemptLogin());
            userField.addActionListener(e -> passField.requestFocus());

            // Assemble card
            card.add(logo);
            card.add(Box.createVerticalStrut(8));
            card.add(title);
            card.add(Box.createVerticalStrut(4));
            card.add(sub);
            card.add(Box.createVerticalStrut(28));
            card.add(uLbl);
            card.add(Box.createVerticalStrut(6));
            card.add(userField);
            card.add(Box.createVerticalStrut(16));
            card.add(pLbl);
            card.add(Box.createVerticalStrut(6));
            card.add(passField);
            card.add(Box.createVerticalStrut(12));
            card.add(errLabel);
            card.add(Box.createVerticalStrut(20));
            card.add(loginBtn);

            root.add(card);
        }

        private void attemptLogin() {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());

            if (u.equals(ADMIN_USER) && p.equals(ADMIN_PASS)) {
                dispose();
                SwingUtilities.invokeLater(HostelManagementSystem::new);
            } else {
                errLabel.setText("❌  Invalid username or password.");
                passField.setText("");
            }
        }

        private JLabel leftLabel(String text) {
            JLabel l = new JLabel(text);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            l.setForeground(MUTED);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            return l;
        }

        private JTextField styledField() {
            JTextField f = new JTextField();
            styleField(f);
            return f;
        }

        private void styleField(JTextField f) {
            f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            f.setBackground(new Color(28, 28, 50));
            f.setForeground(FG);
            f.setCaretColor(FG);
            f.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
    }

    // ════════════════════════════════════════════════════════
    //  MAIN APPLICATION WINDOW
    // ════════════════════════════════════════════════════════
    public HostelManagementSystem() {
        setTitle("🏨 Hostel Management System — Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 720));
        setPreferredSize(new Dimension(1300, 800));
        setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(buildSidebar(),   BorderLayout.WEST);
        add(buildMainArea(),  BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        refreshDashboard();
    }

    // ════════════════════════════════════════════════════════
    //  SIDEBAR
    // ════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(BG_PANEL);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, BORDER_COLOR));

        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(BG_PANEL);
        logoPanel.setBorder(new EmptyBorder(24, 20, 20, 20));
        JLabel logo = new JLabel("🏨  HostelMS");
        logo.setFont(FONT_TITLE);
        logo.setForeground(ACCENT);
        logoPanel.add(logo);
        sidebar.add(logoPanel);

        // Admin badge
        JPanel adminBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 4));
        adminBadge.setBackground(BG_PANEL);
        JLabel adminLbl = new JLabel("👤  Logged in as Admin");
        adminLbl.setFont(FONT_SMALL);
        adminLbl.setForeground(SUCCESS);
        adminBadge.add(adminLbl);
        sidebar.add(adminBadge);

        sidebar.add(sidebarSep());

        String[][] navItems = {
            {"📊  Dashboard",   "DASHBOARD"},
            {"👤  Students",    "STUDENTS"},
            {"🚪  Rooms",       "ROOMS"},
            {"📋  Allocations", "ALLOCATIONS"},
            {"💰  Fees",        "FEES"},
            {"⚠️  Complaints",  "COMPLAINTS"},
        };

        for (String[] item : navItems) sidebar.add(navButton(item[0], item[1]));
        sidebar.add(Box.createVerticalGlue());

        // Logout button
        JButton logoutBtn = new JButton("⏻  Logout");
        logoutBtn.setFont(FONT_SMALL);
        logoutBtn.setForeground(DANGER);
        logoutBtn.setBackground(BG_PANEL);
        logoutBtn.setBorder(new EmptyBorder(10, 22, 10, 22));
        logoutBtn.setHorizontalAlignment(SwingConstants.LEFT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            dispose();
            Dbconnection.closeConnection();
            SwingUtilities.invokeLater(LoginDialog::showLogin);
        });
        sidebar.add(logoutBtn);

        // DB indicator
        JPanel dbPane = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        dbPane.setBackground(BG_PANEL);
        boolean connected = testConnection();
        JLabel dbDot = new JLabel("●");
        dbDot.setForeground(connected ? SUCCESS : DANGER);
        dbDot.setFont(FONT_SMALL);
        JLabel dbLbl = new JLabel(connected ? "DB Connected" : "DB Offline");
        dbLbl.setFont(FONT_SMALL);
        dbLbl.setForeground(TEXT_MUTED);
        dbPane.add(dbDot); dbPane.add(dbLbl);
        sidebar.add(dbPane);

        return sidebar;
    }

    private JPanel sidebarSep() {
        JPanel p = new JPanel();
        p.setBackground(BORDER_COLOR);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return p;
    }

    private JButton navButton(String label, String card) {
        JButton btn = new JButton(label);
        btn.setFont(FONT_NORMAL);
        btn.setForeground(TEXT_MUTED);
        btn.setBackground(BG_PANEL);
        btn.setBorder(new EmptyBorder(12, 22, 12, 22));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(BG_CARD); btn.setForeground(TEXT_PRIMARY); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(BG_PANEL); btn.setForeground(TEXT_MUTED); }
        });
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, card);
            switch (card) {
                case "DASHBOARD":   refreshDashboard(); break;
                case "STUDENTS":    loadStudents(null); break;
                case "ROOMS":       loadRooms(); break;
                case "ALLOCATIONS": loadAllocations(); break;
                case "FEES":        loadFees(); break;
                case "COMPLAINTS":  loadComplaints(); break;
            }
        });
        return btn;
    }

    // ════════════════════════════════════════════════════════
    //  MAIN CONTENT AREA
    // ════════════════════════════════════════════════════════
    private JPanel buildMainArea() {
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_DARK);

        contentPanel.add(buildDashboardPanel(),   "DASHBOARD");
        contentPanel.add(buildStudentsPanel(),    "STUDENTS");
        contentPanel.add(buildRoomsPanel(),       "ROOMS");
        contentPanel.add(buildAllocationsPanel(), "ALLOCATIONS");
        contentPanel.add(buildFeesPanel(),        "FEES");
        contentPanel.add(buildComplaintsPanel(),  "COMPLAINTS");

        cardLayout.show(contentPanel, "DASHBOARD");
        return contentPanel;
    }

    // ════════════════════════════════════════════════════════
    //  STATUS BAR
    // ════════════════════════════════════════════════════════
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 6));
        bar.setBackground(BG_PANEL);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_COLOR));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_MUTED);
        bar.add(statusLabel);
        return bar;
    }

    private void setStatus(String msg) { statusLabel.setText(msg); }

    // ════════════════════════════════════════════════════════
    //  DASHBOARD PANEL
    // ════════════════════════════════════════════════════════
    private JPanel buildDashboardPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 0));
        root.setBorder(new EmptyBorder(28, 28, 28, 28));

        JPanel header = darkPanel(new BorderLayout());
        JLabel title  = new JLabel("Dashboard Overview");
        title.setFont(FONT_TITLE); title.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel("Welcome back, Admin!");
        sub.setFont(FONT_SMALL); sub.setForeground(TEXT_MUTED);
        JPanel headLeft = darkPanel(new GridLayout(2, 1, 0, 2));
        headLeft.add(title); headLeft.add(sub);
        header.add(headLeft, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel statsRow = darkPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setBorder(new EmptyBorder(22, 0, 22, 0));

        lblTotalStudents     = new JLabel("—");
        lblAvailRooms        = new JLabel("—");
        lblPendingFees       = new JLabel("—");
        lblPendingComplaints = new JLabel("—");

        statsRow.add(statCard("👤  Total Students",   lblTotalStudents,     ACCENT));
        statsRow.add(statCard("🚪  Available Rooms",  lblAvailRooms,        SUCCESS));
        statsRow.add(statCard("💰  Pending Fees",      lblPendingFees,       WARNING));
        statsRow.add(statCard("⚠️   Open Complaints",  lblPendingComplaints, DANGER));
        root.add(statsRow, BorderLayout.CENTER);

        JPanel bottom = darkPanel(new BorderLayout());
        JLabel recLbl = new JLabel("Active Allocations");
        recLbl.setFont(FONT_HEADING); recLbl.setForeground(TEXT_PRIMARY);
        recLbl.setBorder(new EmptyBorder(0, 0, 10, 0));
        bottom.add(recLbl, BorderLayout.NORTH);

        String[] cols = {"Student","Course","Room","Type","Floor","Since","Status"};
        DefaultTableModel mdl = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(mdl);
        bottom.add(styledScroll(tbl), BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> {
            String sql = "SELECT s.name,s.course,r.room_number,r.room_type," +
                         "r.floor_number,a.alloc_date,a.status " +
                         "FROM allocation a JOIN student s ON a.student_id=s.student_id " +
                         "JOIN room r ON a.room_id=r.room_id WHERE a.status='Active' ORDER BY r.floor_number";
            try (Statement st = Dbconnection.getConnection().createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next())
                    mdl.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),
                        rs.getString(4),rs.getInt(5),rs.getDate(6),rs.getString(7)});
            } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
        });

        root.add(bottom, BorderLayout.SOUTH);
        return root;
    }

    private void refreshDashboard() {
        try (Statement st = Dbconnection.getConnection().createStatement()) {
            ResultSet r;
            r = st.executeQuery("SELECT COUNT(*) FROM student");
            if (r.next()) lblTotalStudents.setText(String.valueOf(r.getInt(1)));
            r = st.executeQuery("SELECT COUNT(*) FROM room WHERE status='Available'");
            if (r.next()) lblAvailRooms.setText(String.valueOf(r.getInt(1)));
            r = st.executeQuery("SELECT COUNT(*) FROM fee WHERE status!='Paid'");
            if (r.next()) lblPendingFees.setText(String.valueOf(r.getInt(1)));
            r = st.executeQuery("SELECT COUNT(*) FROM complaint WHERE status!='Resolved'");
            if (r.next()) lblPendingComplaints.setText(String.valueOf(r.getInt(1)));
            setStatus("Dashboard refreshed.");
        } catch (SQLException ex) { setStatus("DB Error: " + ex.getMessage()); }
    }

    private JPanel statCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(accent.darker(), 1, true),
            new EmptyBorder(18, 20, 18, 20)));
        JLabel t = new JLabel(title);
        t.setFont(FONT_SMALL); t.setForeground(TEXT_MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accent);
        card.add(t, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ════════════════════════════════════════════════════════
    //  STUDENTS PANEL — Insert / Update / Delete
    // ════════════════════════════════════════════════════════
    private JPanel buildStudentsPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel top = darkPanel(new BorderLayout(10, 0));
        top.add(heading("👤  Student Management"), BorderLayout.WEST);

        JPanel topRight = darkPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        studentSearch = searchField("Search name / email…");
        JButton btnSearch  = accentBtn("Search");
        JButton btnRefresh = ghostBtn("↺ Refresh");
        JButton btnAdd     = accentBtn("＋ Add Student");
        topRight.add(studentSearch); topRight.add(btnSearch);
        topRight.add(btnRefresh);   topRight.add(btnAdd);
        top.add(topRight, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        String[] cols = {"ID","Name","Email","Phone","Gender","Course","Year","Joined"};
        studentModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(studentModel);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(40);
        root.add(styledScroll(tbl), BorderLayout.CENTER);

        JPanel actions = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnEdit = accentBtn("✏  Edit Selected");
        JButton btnDel  = dangerBtn("🗑  Delete Selected");
        actions.add(btnEdit); actions.add(btnDel);
        root.add(actions, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadStudents(null));
        btnSearch.addActionListener(e -> loadStudents(studentSearch.getText().trim()));
        studentSearch.addActionListener(e -> loadStudents(studentSearch.getText().trim()));
        btnAdd.addActionListener(e -> showStudentDialog(tbl, -1));
        btnEdit.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a student row first."); return; }
            showStudentDialog(tbl, row);
        });
        btnDel.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a student row first."); return; }
            int id = (int) studentModel.getValueAt(row, 0);
            if (confirmDel("delete student #" + id))
                deleteRecord("student", "student_id", id, studentModel, row);
        });

        return root;
    }

    private void loadStudents(String keyword) {
        studentModel.setRowCount(0);
        String sql = (keyword == null || keyword.isEmpty())
            ? "SELECT student_id,name,email,phone,gender,course,year_of_study,join_date FROM student ORDER BY student_id"
            : "SELECT student_id,name,email,phone,gender,course,year_of_study,join_date FROM student WHERE name LIKE ? OR email LIKE ? ORDER BY student_id";
        try {
            PreparedStatement ps = Dbconnection.getConnection().prepareStatement(sql);
            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                studentModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),
                    rs.getString(4),rs.getString(5),rs.getString(6),rs.getInt(7),rs.getDate(8)});
            setStatus("Students loaded: " + studentModel.getRowCount());
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    /**
     * Shared Add / Edit dialog for students.
     * @param tbl  the table (used to read selected row data when editing)
     * @param row  -1 = Add mode,  >=0 = Edit mode
     */
    private void showStudentDialog(JTable tbl, int row) {
        boolean isEdit = (row >= 0);
        JDialog dlg = dialog(isEdit ? "Edit Student" : "Add New Student", 500, 500);

        JPanel form = formPanel();
        JTextField fName   = formField(form, "Full Name *");
        JTextField fEmail  = formField(form, "Email *");
        JTextField fPhone  = formField(form, "Phone");
        JComboBox<String> fGender = formCombo(form, "Gender *", new String[]{"Male","Female","Other"});
        JTextField fCourse = formField(form, "Course");
        JTextField fYear   = formField(form, "Year of Study");

        // Pre-fill if editing
        if (isEdit) {
            fName.setText(String.valueOf(studentModel.getValueAt(row, 1)));
            fEmail.setText(String.valueOf(studentModel.getValueAt(row, 2)));
            fPhone.setText(String.valueOf(studentModel.getValueAt(row, 3)));
            fGender.setSelectedItem(studentModel.getValueAt(row, 4));
            fCourse.setText(String.valueOf(studentModel.getValueAt(row, 5)));
            fYear.setText(String.valueOf(studentModel.getValueAt(row, 6)));
        }

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton save   = accentBtn(isEdit ? "Update" : "Save");
        JButton cancel = ghostBtn("Cancel");
        btnRow.add(cancel); btnRow.add(save);

        dlg.setLayout(new BorderLayout(0, 10));
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.getRootPane().setBorder(new EmptyBorder(18, 18, 18, 18));

        save.addActionListener(e -> {
            String name  = fName.getText().trim();
            String email = fEmail.getText().trim();
            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Name and Email are required."); return;
            }
            int year = 0;
            try { year = Integer.parseInt(fYear.getText().trim()); } catch (Exception ignored) {}

            if (isEdit) {
                int id = (int) studentModel.getValueAt(row, 0);
                String sql = "UPDATE student SET name=?,email=?,phone=?,gender=?,course=?,year_of_study=? WHERE student_id=?";
                try (PreparedStatement ps = Dbconnection.getConnection().prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, fPhone.getText().trim());
                    ps.setString(4, (String) fGender.getSelectedItem());
                    ps.setString(5, fCourse.getText().trim());
                    ps.setInt(6, year);
                    ps.setInt(7, id);
                    ps.executeUpdate();
                    setStatus("Student #" + id + " updated.");
                    loadStudents(null); refreshDashboard(); dlg.dispose();
                } catch (SQLException ex) { JOptionPane.showMessageDialog(dlg, "Update failed: " + ex.getMessage()); }
            } else {
                boolean ok = Dbconnection.registerStudent(name, email, fPhone.getText().trim(),
                    (String) fGender.getSelectedItem(), fCourse.getText().trim(), year);
                if (ok) { setStatus("Student registered."); loadStudents(null); refreshDashboard(); dlg.dispose(); }
                else JOptionPane.showMessageDialog(dlg, "Failed — email may already exist.");
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    // ════════════════════════════════════════════════════════
    //  ROOMS PANEL — Insert / Update / Delete
    // ════════════════════════════════════════════════════════
    private JPanel buildRoomsPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel top = darkPanel(new BorderLayout());
        top.add(heading("🚪  Room Management"), BorderLayout.WEST);
        JPanel topRight = darkPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefresh = ghostBtn("↺ Refresh");
        JButton btnAvail   = accentBtn("Available Only");
        JButton btnAdd     = accentBtn("＋ Add Room");
        topRight.add(btnRefresh); topRight.add(btnAvail); topRight.add(btnAdd);
        top.add(topRight, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        String[] cols = {"ID","Room No","Type","Capacity","Occupied","Free Beds","Status","Fee/Month","Floor"};
        roomModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(roomModel);
        tbl.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                String s = String.valueOf(v);
                setForeground(s.equals("Available") ? SUCCESS : s.equals("Full") ? DANGER : WARNING);
                setBackground(sel ? ACCENT.darker() : BG_CARD); return this;
            }
        });
        root.add(styledScroll(tbl), BorderLayout.CENTER);

        JPanel actions = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnEdit = accentBtn("✏  Edit Selected");
        JButton btnDel  = dangerBtn("🗑  Delete Selected");
        actions.add(btnEdit); actions.add(btnDel);
        root.add(actions, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadRooms());
        btnAvail.addActionListener(e -> loadRoomsFiltered("Available"));
        btnAdd.addActionListener(e -> showRoomDialog(tbl, -1));
        btnEdit.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a room row first."); return; }
            showRoomDialog(tbl, row);
        });
        btnDel.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a room row first."); return; }
            int id = (int) roomModel.getValueAt(row, 0);
            if (confirmDel("delete room #" + id))
                deleteRecord("room", "room_id", id, roomModel, row);
        });

        return root;
    }

    private void loadRooms() {
        roomModel.setRowCount(0);
        String sql = "SELECT room_id,room_number,room_type,capacity,current_occupancy," +
                     "(capacity-current_occupancy),status,fee_per_month,floor_number " +
                     "FROM room ORDER BY floor_number,room_number";
        try (Statement st = Dbconnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                roomModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),
                    rs.getInt(4),rs.getInt(5),rs.getInt(6),rs.getString(7),
                    "₹"+rs.getBigDecimal(8),rs.getInt(9)});
            setStatus("Rooms loaded: " + roomModel.getRowCount());
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    private void loadRoomsFiltered(String status) {
        roomModel.setRowCount(0);
        String sql = "SELECT room_id,room_number,room_type,capacity,current_occupancy," +
                     "(capacity-current_occupancy),status,fee_per_month,floor_number " +
                     "FROM room WHERE status=? ORDER BY floor_number,room_number";
        try (PreparedStatement ps = Dbconnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                roomModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),
                    rs.getInt(4),rs.getInt(5),rs.getInt(6),rs.getString(7),
                    "₹"+rs.getBigDecimal(8),rs.getInt(9)});
            setStatus("Filtered rooms: " + roomModel.getRowCount());
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    /** Shared Add / Edit dialog for rooms */
    private void showRoomDialog(JTable tbl, int row) {
        boolean isEdit = (row >= 0);
        JDialog dlg = dialog(isEdit ? "Edit Room" : "Add New Room", 440, 440);
        JPanel form = formPanel();
        JTextField fNum   = formField(form, "Room Number *");
        JComboBox<String> fType  = formCombo(form, "Type *",   new String[]{"Single","Double","Triple"});
        JComboBox<String> fStatus = formCombo(form, "Status *", new String[]{"Available","Full","Maintenance"});
        JTextField fFee   = formField(form, "Fee per Month (₹) *");
        JTextField fFloor = formField(form, "Floor Number *");

        if (isEdit) {
            fNum.setText(String.valueOf(roomModel.getValueAt(row, 1)));
            fType.setSelectedItem(roomModel.getValueAt(row, 2));
            fStatus.setSelectedItem(roomModel.getValueAt(row, 6));
            String fee = String.valueOf(roomModel.getValueAt(row, 7)).replace("₹","");
            fFee.setText(fee);
            fFloor.setText(String.valueOf(roomModel.getValueAt(row, 8)));
        }

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton save   = accentBtn(isEdit ? "Update" : "Save");
        JButton cancel = ghostBtn("Cancel");
        btnRow.add(cancel); btnRow.add(save);
        dlg.setLayout(new BorderLayout(0, 10));
        dlg.add(form, BorderLayout.CENTER); dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.getRootPane().setBorder(new EmptyBorder(18, 18, 18, 18));

        save.addActionListener(e -> {
            String num   = fNum.getText().trim();
            String feeStr = fFee.getText().trim();
            String flrStr = fFloor.getText().trim();
            if (num.isEmpty() || feeStr.isEmpty() || flrStr.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Room Number, Fee and Floor are required."); return;
            }
            try {
                double fee  = Double.parseDouble(feeStr);
                int    floor = Integer.parseInt(flrStr);
                String type  = (String) fType.getSelectedItem();
                String statusVal = (String) fStatus.getSelectedItem();
                int cap = type.equals("Single") ? 1 : type.equals("Double") ? 2 : 3;

                if (isEdit) {
                    int id = (int) roomModel.getValueAt(row, 0);
                    String sql = "UPDATE room SET room_number=?,room_type=?,capacity=?,status=?,fee_per_month=?,floor_number=? WHERE room_id=?";
                    try (PreparedStatement ps = Dbconnection.getConnection().prepareStatement(sql)) {
                        ps.setString(1, num); ps.setString(2, type); ps.setInt(3, cap);
                        ps.setString(4, statusVal); ps.setDouble(5, fee); ps.setInt(6, floor); ps.setInt(7, id);
                        ps.executeUpdate();
                        setStatus("Room #" + id + " updated."); loadRooms(); refreshDashboard(); dlg.dispose();
                    }
                } else {
                    String sql = "INSERT INTO room (room_number,room_type,capacity,current_occupancy,status,fee_per_month,floor_number) VALUES (?,?,?,0,'Available',?,?)";
                    try (PreparedStatement ps = Dbconnection.getConnection().prepareStatement(sql)) {
                        ps.setString(1, num); ps.setString(2, type); ps.setInt(3, cap);
                        ps.setDouble(4, fee); ps.setInt(5, floor);
                        ps.executeUpdate();
                        setStatus("Room added."); loadRooms(); refreshDashboard(); dlg.dispose();
                    }
                }
            } catch (NumberFormatException ex2) {
                JOptionPane.showMessageDialog(dlg, "Fee and Floor must be numeric.");
            } catch (SQLException ex2) {
                JOptionPane.showMessageDialog(dlg, "DB Error: " + ex2.getMessage());
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    // ════════════════════════════════════════════════════════
    //  ALLOCATIONS PANEL
    // ════════════════════════════════════════════════════════
    private JPanel buildAllocationsPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel top = darkPanel(new BorderLayout());
        top.add(heading("📋  Room Allocations"), BorderLayout.WEST);
        JPanel topRight = darkPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefresh = ghostBtn("↺ Refresh");
        JButton btnAlloc   = accentBtn("＋ Allocate Room");
        JButton btnVacate  = dangerBtn("Vacate Selected");
        topRight.add(btnRefresh); topRight.add(btnVacate); topRight.add(btnAlloc);
        top.add(topRight, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        String[] cols = {"Alloc ID","Student","Course","Room","Type","Floor","Date","Status"};
        allocModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(allocModel);
        root.add(styledScroll(tbl), BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadAllocations());
        btnAlloc.addActionListener(e -> showAllocateDialog());
        btnVacate.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select an allocation row."); return; }
            int allocId = (int) allocModel.getValueAt(row, 0);
            String status = (String) allocModel.getValueAt(row, 7);
            if (!status.equals("Active")) { JOptionPane.showMessageDialog(this, "Already vacated."); return; }
            if (confirmDel("vacate this allocation")) vacateAllocation(allocId);
        });

        return root;
    }

    private void loadAllocations() {
        allocModel.setRowCount(0);
        String sql = "SELECT a.allocation_id,s.name,s.course,r.room_number,r.room_type," +
                     "r.floor_number,a.alloc_date,a.status " +
                     "FROM allocation a JOIN student s ON a.student_id=s.student_id " +
                     "JOIN room r ON a.room_id=r.room_id ORDER BY a.status DESC,r.floor_number";
        try (Statement st = Dbconnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                allocModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),
                    rs.getString(4),rs.getString(5),rs.getInt(6),rs.getDate(7),rs.getString(8)});
            setStatus("Allocations loaded: " + allocModel.getRowCount());
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    private void showAllocateDialog() {
        JDialog dlg = dialog("Allocate Room to Student", 460, 320);
        JPanel form = formPanel();

        JComboBox<String> fStudent = new JComboBox<>();
        fStudent.setBackground(BG_CARD); fStudent.setForeground(TEXT_PRIMARY);
        java.util.Map<String,Integer> studentMap = new java.util.LinkedHashMap<>();
        try (Statement st = Dbconnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT student_id,name FROM student ORDER BY name")) {
            while (rs.next()) {
                String key = rs.getString(2) + " (" + rs.getInt(1) + ")";
                studentMap.put(key, rs.getInt(1)); fStudent.addItem(key);
            }
        } catch (SQLException ex) { setStatus("Error loading students."); }

        JComboBox<String> fRoom = new JComboBox<>();
        fRoom.setBackground(BG_CARD); fRoom.setForeground(TEXT_PRIMARY);
        java.util.Map<String,Integer> roomMap = new java.util.LinkedHashMap<>();
        try (Statement st = Dbconnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT room_id,room_number,room_type,(capacity-current_occupancy) AS free,fee_per_month " +
                 "FROM room WHERE status='Available' ORDER BY floor_number")) {
            while (rs.next()) {
                String key = "Room " + rs.getString(2) + " (" + rs.getString(3) + ") — " + rs.getInt(4) + " free — ₹" + rs.getBigDecimal(5);
                roomMap.put(key, rs.getInt(1)); fRoom.addItem(key);
            }
        } catch (SQLException ex) { setStatus("Error loading rooms."); }

        addFormRow(form, "Student",         fStudent);
        addFormRow(form, "Available Room",   fRoom);

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton save   = accentBtn("Allocate");
        JButton cancel = ghostBtn("Cancel");
        btnRow.add(cancel); btnRow.add(save);
        dlg.setLayout(new BorderLayout(0, 10));
        dlg.add(form, BorderLayout.CENTER); dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.getRootPane().setBorder(new EmptyBorder(18, 18, 18, 18));

        save.addActionListener(e -> {
            if (fStudent.getItemCount() == 0 || fRoom.getItemCount() == 0) {
                JOptionPane.showMessageDialog(dlg, "No students or available rooms found."); return;
            }
            int studentId = studentMap.get(fStudent.getSelectedItem());
            int roomId    = roomMap.get(fRoom.getSelectedItem());
            String result = Dbconnection.allocateRoom(studentId, roomId);
            JOptionPane.showMessageDialog(dlg, result);
            if (result.startsWith("SUCCESS")) { loadAllocations(); refreshDashboard(); dlg.dispose(); }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    private void vacateAllocation(int allocId) {
        String sql = "{CALL sp_vacate_room(?, ?)}";
        try (CallableStatement cs = Dbconnection.getConnection().prepareCall(sql)) {
            cs.setInt(1, allocId);
            cs.registerOutParameter(2, Types.VARCHAR);
            cs.execute();
            JOptionPane.showMessageDialog(this, cs.getString(2));
            loadAllocations(); refreshDashboard();
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    // ════════════════════════════════════════════════════════
    //  FEES PANEL
    // ════════════════════════════════════════════════════════
    private JPanel buildFeesPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel top = darkPanel(new BorderLayout());
        top.add(heading("💰  Fee Management"), BorderLayout.WEST);
        JPanel topRight = darkPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnAll     = ghostBtn("All Fees");
        JButton btnPending = accentBtn("Pending / Overdue");
        JButton btnPay     = accentBtn("✔ Mark Paid");
        JButton btnGen     = dangerBtn("Generate Monthly Fees");
        topRight.add(btnAll); topRight.add(btnPending); topRight.add(btnPay); topRight.add(btnGen);
        top.add(topRight, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        String[] cols = {"Fee ID","Student","Room","Amount","Due Date","Paid Date","Mode","Status","Remarks"};
        feeModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(feeModel);
        tbl.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                String val = String.valueOf(v);
                setForeground(val.equals("Paid") ? SUCCESS : val.equals("Overdue") ? DANGER : WARNING);
                setBackground(s ? ACCENT.darker() : BG_CARD); return this;
            }
        });
        root.add(styledScroll(tbl), BorderLayout.CENTER);

        btnAll.addActionListener(e -> loadFees());
        btnPending.addActionListener(e -> loadPendingFees());
        btnPay.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a fee row."); return; }
            Object rawId = feeModel.getValueAt(row, 0);
            if (rawId.equals("—")) { JOptionPane.showMessageDialog(this, "Cannot identify fee ID."); return; }
            int feeId = (int) rawId;
            String[] modes = {"Cash","Online","Cheque"};
            String mode = (String) JOptionPane.showInputDialog(this,
                "Payment mode:", "Mark Paid", JOptionPane.PLAIN_MESSAGE, null, modes, "Cash");
            if (mode != null) {
                boolean ok = Dbconnection.markFeePaid(feeId, mode);
                setStatus(ok ? "Fee marked as paid." : "Update failed.");
                loadFees(); refreshDashboard();
            }
        });
        btnGen.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,
                "Generate monthly fee records for all active students?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (CallableStatement cs = Dbconnection.getConnection().prepareCall("{CALL sp_generate_monthly_fees()}")) {
                    cs.execute(); setStatus("Monthly fees generated."); loadFees(); refreshDashboard();
                } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
            }
        });

        return root;
    }

    private void loadFees() {
        feeModel.setRowCount(0);
        String sql = "SELECT f.fee_id,s.name,r.room_number,f.amount,f.due_date," +
                     "f.paid_date,f.payment_mode,f.status," +
                     "CASE WHEN f.status='Paid' THEN 'No dues' " +
                     "WHEN f.due_date < CURDATE() AND f.status='Unpaid' THEN CONCAT(DATEDIFF(CURDATE(),f.due_date),' days overdue') " +
                     "ELSE 'Due soon' END AS remarks " +
                     "FROM fee f JOIN student s ON f.student_id=s.student_id " +
                     "JOIN allocation a ON f.allocation_id=a.allocation_id " +
                     "JOIN room r ON a.room_id=r.room_id ORDER BY f.due_date DESC";
        try (Statement st = Dbconnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                feeModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),
                    "₹"+rs.getBigDecimal(4),rs.getDate(5),rs.getDate(6),
                    rs.getString(7),rs.getString(8),rs.getString(9)});
            setStatus("Fees loaded: " + feeModel.getRowCount());
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    private void loadPendingFees() {
        feeModel.setRowCount(0);
        try (ResultSet rs = Dbconnection.getPendingFees()) {
            if (rs == null) return;
            while (rs.next())
                feeModel.addRow(new Object[]{"—",rs.getString("student_name"),
                    rs.getString("room_number"),"₹"+rs.getBigDecimal("amount"),
                    rs.getDate("due_date"),rs.getDate("paid_date"),
                    rs.getString("payment_mode"),rs.getString("fee_status"),rs.getString("remarks")});
            setStatus("Pending fees: " + feeModel.getRowCount());
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    // ════════════════════════════════════════════════════════
    //  COMPLAINTS PANEL
    // ════════════════════════════════════════════════════════
    private JPanel buildComplaintsPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel top = darkPanel(new BorderLayout());
        top.add(heading("⚠️  Complaint Tracker"), BorderLayout.WEST);
        JPanel topRight = darkPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefresh = ghostBtn("↺ Refresh");
        JButton btnNew     = accentBtn("＋ Raise Complaint");
        JButton btnResolve = accentBtn("✔ Mark Resolved");
        JButton btnDelete  = dangerBtn("🗑 Delete Selected");
        topRight.add(btnRefresh); topRight.add(btnResolve); topRight.add(btnNew); topRight.add(btnDelete);
        top.add(topRight, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        String[] cols = {"ID","Student","Room","Warden","Category","Priority","Status","Raised","Turnaround","Description"};
        complaintModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(complaintModel);
        // Status colour
        tbl.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                String val = String.valueOf(v);
                setForeground(val.equals("Resolved") ? SUCCESS : val.equals("In Progress") ? WARNING : DANGER);
                setBackground(s ? ACCENT.darker() : BG_CARD); return this;
            }
        });
        // Priority colour
        tbl.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                String val = String.valueOf(v);
                setForeground(val.equals("High") ? DANGER : val.equals("Medium") ? WARNING : SUCCESS);
                setBackground(s ? ACCENT.darker() : BG_CARD); return this;
            }
        });
        root.add(styledScroll(tbl), BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadComplaints());
        btnNew.addActionListener(e -> showRaiseComplaintDialog());
        btnResolve.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a complaint row."); return; }
            int cid = (int) complaintModel.getValueAt(row, 0);
            try (PreparedStatement ps = Dbconnection.getConnection().prepareStatement(
                    "UPDATE complaint SET status='Resolved', resolved_date=CURDATE() WHERE complaint_id=?")) {
                ps.setInt(1, cid); ps.executeUpdate();
                setStatus("Complaint resolved."); loadComplaints(); refreshDashboard();
            } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
        });
        btnDelete.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a complaint row."); return; }
            int cid = (int) complaintModel.getValueAt(row, 0);
            if (confirmDel("delete complaint #" + cid))
                deleteRecord("complaint", "complaint_id", cid, complaintModel, row);
        });

        return root;
    }

    private void loadComplaints() {
        complaintModel.setRowCount(0);
        String sql = "SELECT c.complaint_id,s.name,r.room_number,w.name,c.category,c.priority," +
                     "c.status,c.raised_date," +
                     "CASE WHEN c.status='Resolved' THEN CONCAT(DATEDIFF(c.resolved_date,c.raised_date),' days') " +
                     "ELSE CONCAT(DATEDIFF(CURDATE(),c.raised_date),' days open') END, " +
                     "c.description " +
                     "FROM complaint c JOIN student s ON c.student_id=s.student_id " +
                     "JOIN room r ON c.room_id=r.room_id " +
                     "LEFT JOIN warden w ON c.warden_id=w.warden_id " +
                     "ORDER BY FIELD(c.priority,'High','Medium','Low'),c.raised_date DESC";
        try (Statement st = Dbconnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                complaintModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),
                    rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7),
                    rs.getDate(8),rs.getString(9),rs.getString(10)});
            setStatus("Complaints loaded: " + complaintModel.getRowCount());
        } catch (SQLException ex) { setStatus("Error: " + ex.getMessage()); }
    }

    private void showRaiseComplaintDialog() {
        JDialog dlg = dialog("Raise Complaint", 480, 500);
        JPanel form = formPanel();

        JComboBox<String> fStudent = new JComboBox<>();
        fStudent.setBackground(BG_CARD); fStudent.setForeground(TEXT_PRIMARY);
        java.util.Map<String,int[]> sMap = new java.util.LinkedHashMap<>();
        try (Statement st = Dbconnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT s.student_id,s.name,a.room_id FROM student s " +
                 "JOIN allocation a ON s.student_id=a.student_id WHERE a.status='Active'")) {
            while (rs.next()) {
                String key = rs.getString(2) + " (" + rs.getInt(1) + ")";
                sMap.put(key, new int[]{rs.getInt(1), rs.getInt(3)});
                fStudent.addItem(key);
            }
        } catch (SQLException ex) { /* silent */ }

        JComboBox<String> fCat = formCombo(form, "Category", new String[]{"Electrical","Plumbing","Furniture","Cleanliness","Other"});
        JComboBox<String> fPri = formCombo(form, "Priority",  new String[]{"High","Medium","Low"});
        addFormRow(form, "Student", fStudent);
        JTextArea fDesc = new JTextArea(4, 20);
        fDesc.setBackground(BG_CARD); fDesc.setForeground(TEXT_PRIMARY);
        fDesc.setFont(FONT_NORMAL); fDesc.setLineWrap(true); fDesc.setWrapStyleWord(true);
        fDesc.setBorder(new LineBorder(BORDER_COLOR));
        JScrollPane descScroll = new JScrollPane(fDesc);
        addFormRow(form, "Description", descScroll);

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton save   = accentBtn("Submit");
        JButton cancel = ghostBtn("Cancel");
        btnRow.add(cancel); btnRow.add(save);
        dlg.setLayout(new BorderLayout(0, 10));
        dlg.add(form, BorderLayout.CENTER); dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.getRootPane().setBorder(new EmptyBorder(18, 18, 18, 18));

        save.addActionListener(e -> {
            if (fStudent.getItemCount() == 0) { JOptionPane.showMessageDialog(dlg, "No active allocations."); return; }
            int[] ids = sMap.get(fStudent.getSelectedItem());
            boolean ok = Dbconnection.raiseComplaint(ids[0], ids[1],
                fDesc.getText().trim(), (String) fCat.getSelectedItem(), (String) fPri.getSelectedItem());
            if (ok) { setStatus("Complaint raised."); loadComplaints(); refreshDashboard(); dlg.dispose(); }
            else JOptionPane.showMessageDialog(dlg, "Failed to raise complaint.");
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    // ════════════════════════════════════════════════════════
    //  UTILITY / BUILDER HELPERS
    // ════════════════════════════════════════════════════════
    private JPanel darkPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm); p.setBackground(BG_DARK); return p;
    }

    private JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 18));
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    private JButton accentBtn(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_NORMAL); b.setForeground(Color.WHITE);
        b.setBackground(ACCENT); b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ b.setBackground(ACCENT_HOVER); }
            public void mouseExited(MouseEvent e) { b.setBackground(ACCENT); }
        });
        return b;
    }

    private JButton ghostBtn(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_NORMAL); b.setForeground(TEXT_MUTED);
        b.setBackground(BG_CARD); b.setBorder(new CompoundBorder(
            new LineBorder(BORDER_COLOR,1,true), new EmptyBorder(7,14,7,14)));
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton dangerBtn(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_NORMAL); b.setForeground(Color.WHITE);
        b.setBackground(DANGER); b.setBorder(new EmptyBorder(8,16,8,16));
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JTextField searchField(String placeholder) {
        JTextField f = new JTextField(18);
        f.setBackground(BG_CARD); f.setForeground(TEXT_MUTED);
        f.setCaretColor(TEXT_PRIMARY); f.setFont(FONT_NORMAL);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER_COLOR,1,true), new EmptyBorder(6,10,6,10)));
        f.setText(placeholder);
        f.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){ if(f.getText().equals(placeholder)){ f.setText(""); f.setForeground(TEXT_PRIMARY); }}
            public void focusLost(FocusEvent e) { if(f.getText().isEmpty()){ f.setText(placeholder); f.setForeground(TEXT_MUTED); }}
        });
        return f;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(BG_CARD); t.setForeground(TEXT_PRIMARY);
        t.setSelectionBackground(ACCENT); t.setSelectionForeground(Color.WHITE);
        t.setGridColor(BORDER_COLOR); t.setRowHeight(30);
        t.setFont(FONT_NORMAL); t.setShowGrid(true);
        t.setIntercellSpacing(new Dimension(1,1));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JTableHeader header = t.getTableHeader();
        header.setBackground(BG_PANEL); header.setForeground(ACCENT);
        header.setFont(FONT_HEADING); header.setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                if (!sel) setBackground(row%2==0 ? BG_CARD : BG_PANEL);
                setForeground(sel ? Color.WHITE : TEXT_PRIMARY);
                setBorder(new EmptyBorder(0,8,0,8));
                return this;
            }
        });
        return t;
    }

    private JScrollPane styledScroll(JTable tbl) {
        JScrollPane sp = new JScrollPane(tbl);
        sp.setBackground(BG_CARD); sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(new LineBorder(BORDER_COLOR,1,true));
        return sp;
    }

    private JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_DARK); return p;
    }

    private JTextField formField(JPanel form, String label) {
        JTextField f = new JTextField(22);
        f.setBackground(BG_CARD); f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY); f.setFont(FONT_NORMAL);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER_COLOR,1,true), new EmptyBorder(6,8,6,8)));
        addFormRow(form, label, f);
        return f;
    }

    private JComboBox<String> formCombo(JPanel form, String label, String[] opts) {
        JComboBox<String> cb = new JComboBox<>(opts);
        cb.setBackground(BG_CARD); cb.setForeground(TEXT_PRIMARY); cb.setFont(FONT_NORMAL);
        addFormRow(form, label, cb);
        return cb;
    }

    private void addFormRow(JPanel form, String label, JComponent comp) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,6,6,6); g.anchor = GridBagConstraints.WEST;
        int row = form.getComponentCount() / 2;
        g.gridx=0; g.gridy=row; g.weightx=0;
        JLabel lbl = new JLabel(label+":"); lbl.setFont(FONT_NORMAL); lbl.setForeground(TEXT_MUTED);
        form.add(lbl, g);
        g.gridx=1; g.weightx=1; g.fill=GridBagConstraints.HORIZONTAL;
        form.add(comp, g);
    }

    private JDialog dialog(String title, int w, int h) {
        JDialog dlg = new JDialog(this, title, true);
        dlg.setSize(w, h); dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_DARK);
        return dlg;
    }

    private boolean testConnection() {
        try { return Dbconnection.getConnection() != null && !Dbconnection.getConnection().isClosed(); }
        catch (SQLException e) { return false; }
    }

    private boolean confirmDel(String what) {
        return JOptionPane.showConfirmDialog(this,
            "Are you sure you want to " + what + "?",
            "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void deleteRecord(String table, String pkCol, int id,
                              DefaultTableModel model, int row) {
        String sql = "DELETE FROM " + table + " WHERE " + pkCol + "=?";
        try (PreparedStatement ps = Dbconnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id); ps.executeUpdate();
            model.removeRow(row); setStatus("Deleted record #" + id);
            refreshDashboard();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed:\n" + ex.getMessage());
        }
    }
}