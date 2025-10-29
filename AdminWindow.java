package app.ui;

import app.dao.StudentCourseDAO;
import app.dao.StudentDAO;
import app.models.Course;
import app.models.Student;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AdminWindow extends JFrame {

    private JTable tblStudents;
    private DefaultTableModel studentModel;
    private JComboBox<String> cmbStudentType;
    private JButton btnBack;

    public AdminWindow() {
        setTitle("Admin - Student Registrations");
        setSize(900, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // --- Filter Combo ---
        cmbStudentType = new JComboBox<>(new String[]{"All", "Regular", "Irregular"});
        cmbStudentType.addActionListener(e -> loadStudents());
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Filter by Student Type:"));
        topPanel.add(cmbStudentType);

        // --- Students Table ---
        studentModel = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Status", "View Courses", "Approve Semester", "Delete Student"}, 0
        ) {
            public boolean isCellEditable(int row, int col) {
                return col >= 3; // buttons editable
            }
        };
        tblStudents = new JTable(studentModel);

        // --- Renderers and Editors ---
        tblStudents.getColumn("View Courses").setCellRenderer(new ButtonRenderer());
        tblStudents.getColumn("View Courses").setCellEditor(new ViewCoursesEditor());

        tblStudents.getColumn("Approve Semester").setCellRenderer(new ButtonRenderer());
        tblStudents.getColumn("Approve Semester").setCellEditor(new ApproveSemesterEditor());

        tblStudents.getColumn("Delete Student").setCellRenderer(new ButtonRenderer());
        tblStudents.getColumn("Delete Student").setCellEditor(new DeleteStudentEditor());

        JScrollPane scrollPane = new JScrollPane(tblStudents);

        // --- Back Button ---
        btnBack = new JButton("Back");
        btnBack.addActionListener(e -> {
            new StudentRegistrationApp().setVisible(true);
            dispose();
        });
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnBack);

        // --- Layout ---
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadStudents();
    }

    private void loadStudents() {
        try {
            studentModel.setRowCount(0);
            String filter = (String) cmbStudentType.getSelectedItem();
            if ("All".equals(filter)) filter = null;

            List<Student> students = StudentDAO.getAllStudents(filter);
            for (Student s : students) {
                studentModel.addRow(new Object[]{
                        s.getExternalId(),
                        s.getName(),
                        s.getStatus(),
                        "View Courses",
                        "Approve Semester",
                        "Delete"
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading students");
        }
    }

    // --- Button Renderer ---
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() { setOpaque(true); }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // --- View Courses Editor ---
    class ViewCoursesEditor extends DefaultCellEditor {
        private final JButton button = new JButton();
        private String studentId;
        private String studentName;

        public ViewCoursesEditor() {
            super(new JCheckBox());
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int col) {
            studentId = table.getValueAt(row, 0).toString();
            studentName = table.getValueAt(row, 1).toString();
            button.setText("View Courses");
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            showStudentCourses(studentId, studentName);
            return "View Courses";
        }
    }

    // --- Approve Semester Editor ---
    class ApproveSemesterEditor extends DefaultCellEditor {
        private final JButton button = new JButton();
        private String studentId;

        public ApproveSemesterEditor() {
            super(new JCheckBox());
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int col) {
            studentId = table.getValueAt(row, 0).toString();
            button.setText("Approve Semester");
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            int confirm = JOptionPane.showConfirmDialog(button,
                    "Approve all courses for this student?", "Confirm Approval",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    StudentCourseDAO.approveAllCourses(studentId);
                    JOptionPane.showMessageDialog(button, "All courses approved!");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(button, "Error approving courses!");
                }
            }
            return "Approve Semester";
        }
    }

    // --- Delete Student Editor ---
    class DeleteStudentEditor extends DefaultCellEditor {
        private final JButton button = new JButton();
        private String studentId;

        public DeleteStudentEditor() {
            super(new JCheckBox());
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int col) {
            studentId = table.getValueAt(row, 0).toString();
            button.setText("Delete");
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            int confirm = JOptionPane.showConfirmDialog(button,
                    "Are you sure you want to delete this student?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    StudentCourseDAO.deleteCoursesByStudent(studentId);
                    StudentDAO.deleteStudent(studentId);
                    JOptionPane.showMessageDialog(button, "Student deleted successfully!");
                    SwingUtilities.invokeLater(AdminWindow.this::loadStudents);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(button, "Error deleting student!");
                }
            }
            return "Delete";
        }
    }

     
 private void showStudentCourses(String externalId, String name) {
    try {
        List<Course> courses = StudentCourseDAO.getCoursesByStudent(externalId);
        if (courses == null) courses = List.of();

        // Table model: Code, Name, Lec Units, Lab Units, Total Units, Semester, Approved
        DefaultTableModel courseModel = new DefaultTableModel(
                new String[]{"Code", "Name", "Lec Units", "Lab Units", "Total Units", "Semester", "Approved"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // read-only
            }
        };

        int totalUnits = 0;
        for (Course c : courses) {
            courseModel.addRow(new Object[]{
                    c.getCode(),
                    c.getName(),
                    c.getLecUnits(),
                    c.getLabUnits(),
                    c.getTotalUnits(),
                    c.getSemester(),
                    c.isApproved() ? "Approved" : "Pending"
            });
            totalUnits += c.getTotalUnits();
        }

        JTable tblCourses = new JTable(courseModel);
        tblCourses.setFillsViewportHeight(true);
        tblCourses.setAutoCreateRowSorter(true);

        // Required units
        int requiredUnits = 24;
        int unitsNeeded = Math.max(0, requiredUnits - totalUnits);
        String status = totalUnits >= requiredUnits ? "Approved" : "Pending";

        // Panel to show table + info
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(tblCourses), BorderLayout.CENTER);

        // Info label
        JLabel lblInfo = new JLabel(
                "Total Units: " + totalUnits +
                " | Required Units: " + requiredUnits +
                " | Units Needed: " + unitsNeeded +
                " | Semester Status: " + status
        );
        lblInfo.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(lblInfo, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel,
                "Courses of " + name, JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading courses for student " + name);
    }
}



}
