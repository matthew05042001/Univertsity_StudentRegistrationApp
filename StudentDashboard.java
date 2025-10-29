package app.ui;

import app.dao.StudentCourseDAO;
import app.models.Course;
import app.models.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StudentDashboard extends JFrame {

    private JTable tblCourses;
    private JLabel lblName, lblProgram, lblUnits, lblRemaining, lblStatus;
    private DefaultTableModel model;
    private JButton btnBack;
    private Student student;

    public StudentDashboard(Student student) {
        this.student = student;

        setTitle("Student Dashboard - " + student.getName());
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // --- Header ---
        JPanel header = new JPanel(new GridLayout(2, 2, 10, 5));
        lblName = new JLabel("Name: " + student.getName());
        lblProgram = new JLabel("Program: " + student.getProgram());
        lblUnits = new JLabel("Total Units: 0");
        lblRemaining = new JLabel("Remaining Units: 24");

        header.add(lblName);
        header.add(lblProgram);
        header.add(lblUnits);
        header.add(lblRemaining);

        // --- Table setup ---
        model = new DefaultTableModel(new String[]{"Course Code", "Course Name", "Units", "Status"}, 0);
        tblCourses = new JTable(model);
        JScrollPane scroll = new JScrollPane(tblCourses);

        // --- Footer ---
        lblStatus = new JLabel("Status: Loading...");
        btnBack = new JButton("Logout");
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(lblStatus, BorderLayout.CENTER);
        footer.add(btnBack, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        btnBack.addActionListener(e -> goBack());

        // --- Load student data ---
        loadCourses();
    }

    private void loadCourses() {
        try {
            // ✅ Fixed: now use externalId instead of studentId (matches your DAO)
            List<Course> courses = StudentCourseDAO.getCoursesByStudent(student.getExternalId());
            int totalUnits = 0;

            model.setRowCount(0);
            for (Course c : courses) {
                String status = c.isApproved() ? "Approved" : "Pending";
                model.addRow(new Object[]{
                        c.getCode(),
                        c.getName(),
                        c.getTotalUnits(),
                        status
                });
                totalUnits += c.getTotalUnits();
            }

            lblUnits.setText("Total Units: " + totalUnits);
            int remaining = 24 - totalUnits;
            lblRemaining.setText("Remaining Units: " + Math.max(remaining, 0));

            lblStatus.setText(courses.isEmpty() ? "No courses found." : "Registration loaded.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading courses: " + ex.getMessage());
        }
    }

    private void goBack() {
        new StudentLogin().setVisible(true);
        dispose();
    }
}
