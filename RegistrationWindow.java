// RegistrationWindow.java
package app.ui;

import app.dao.*;
import app.models.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;





public class RegistrationWindow extends JFrame {
    
    private JPasswordField txtPassword;
    private JTextField txtName, txtExternal, txtProgram;
    private JButton btnAddFirst, btnDropFirst, btnAddSecond, btnDropSecond, btnSave, btnBack;
    private JTable tblFirstSem, tblSecondSem, tblAddedCourses;
    private DefaultTableModel firstSemModel, secondSemModel, addedModel;
    private List<Course> tempCourses = new ArrayList<>();
    private String studentType;
    private int studentId = 0;
    private JLabel lblTotalUnits;
    private int totalUnits = 0;

    public RegistrationWindow(String studentType) {
        this.studentType = studentType;
        setTitle(studentType + " Registration");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        txtName = new JTextField();
        txtExternal = new JTextField();
        txtProgram = new JTextField();
        txtPassword = new JPasswordField();
        lblTotalUnits = new JLabel("Total Units: 0");

        btnSave = new JButton("Save Registration");
        btnBack = new JButton("Back");

        setupLayout();
        loadCourses();

        btnAddFirst.addActionListener(e -> addFirstSemCourse());
        btnDropFirst.addActionListener(e -> dropFirstSemCourse());
        btnAddSecond.addActionListener(e -> addSecondSemCourse());
        btnDropSecond.addActionListener(e -> dropSecondSemCourse());
        btnSave.addActionListener(e -> saveRegistration());
        btnBack.addActionListener(e -> {
            new StudentRegistrationApp().setVisible(true);
            dispose();
        });
    }

    private void setupLayout() {
        // --- Top panel for student info ---
        JPanel topPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        topPanel.add(new JLabel("Name:"));
        topPanel.add(txtName);
        topPanel.add(new JLabel("Student ID/External ID:"));
        topPanel.add(txtExternal);
        topPanel.add(new JLabel("Program:"));
        topPanel.add(txtProgram);
        topPanel.add(new JLabel("Password:"));
        topPanel.add(txtPassword);
        topPanel.add(new JLabel(""));
        topPanel.add(lblTotalUnits);

        add(topPanel, BorderLayout.NORTH);

        // --- 1st Semester Table ---
        if(studentType.equalsIgnoreCase("Regular")) {
            firstSemModel = new DefaultTableModel(new String[]{"Code","Name","Units"}, 0);
        } else {
            firstSemModel = new DefaultTableModel(new String[]{"Code","Name","Units","Completed"}, 0) {
                public Class<?> getColumnClass(int col) {
                    return col == 3 ? Boolean.class : String.class;
                }
            };
        }
        tblFirstSem = new JTable(firstSemModel);

        btnAddFirst = new JButton(studentType.equalsIgnoreCase("Regular") ? "Add" : "Add 1st Sem →");
        btnDropFirst = new JButton(studentType.equalsIgnoreCase("Regular") ? "Drop" : "← Drop 1st Sem");

        JPanel firstPanel = new JPanel(new BorderLayout());
        if (studentType.equalsIgnoreCase("Regular")) {
            firstPanel.setBorder(BorderFactory.createTitledBorder("Recommended Courses"));
        } else {
            firstPanel.setBorder(BorderFactory.createTitledBorder("1st Semester Courses"));
        }

        firstPanel.add(new JScrollPane(tblFirstSem), BorderLayout.CENTER);

        JPanel firstBtnPanel = new JPanel();
        firstBtnPanel.add(btnAddFirst);
        firstBtnPanel.add(btnDropFirst);
        firstPanel.add(firstBtnPanel, BorderLayout.SOUTH);

        // --- 2nd Semester Table ---
        secondSemModel = new DefaultTableModel(new String[]{"Code","Name","Units","Prerequisite"}, 0);
        tblSecondSem = new JTable(secondSemModel);

        btnAddSecond = new JButton("Add 2nd Sem →");
        btnDropSecond = new JButton("← Drop 2nd Sem");

        JPanel secondPanel = new JPanel(new BorderLayout());
        secondPanel.setBorder(BorderFactory.createTitledBorder("2nd Semester Courses"));
        secondPanel.add(new JScrollPane(tblSecondSem), BorderLayout.CENTER);

        JPanel secondBtnPanel = new JPanel();
        secondBtnPanel.add(btnAddSecond);
        secondBtnPanel.add(btnDropSecond);
        secondPanel.add(secondBtnPanel, BorderLayout.SOUTH);

        // --- Left panel stacking semesters ---
        int rows = studentType.equalsIgnoreCase("Regular") ? 1 : 2;
        JPanel semesterPanel = new JPanel(new GridLayout(rows, 1, 5, 5));
        semesterPanel.add(firstPanel);
        if(studentType.equalsIgnoreCase("Irregular")) {
            semesterPanel.add(secondPanel);
        }

        // --- Combined Courses Added Table ---
        addedModel = new DefaultTableModel(new String[]{"Code","Name","Units","Semester"}, 0);
        tblAddedCourses = new JTable(addedModel);
        JPanel addedPanel = new JPanel(new BorderLayout());
        addedPanel.setBorder(BorderFactory.createTitledBorder("Courses Added"));
        addedPanel.add(new JScrollPane(tblAddedCourses), BorderLayout.CENTER);

        // --- Center panel ---
        JPanel centerPanel = new JPanel(new BorderLayout(5,5));
        centerPanel.add(semesterPanel, BorderLayout.WEST);
        centerPanel.add(addedPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // --- Bottom panel ---
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnSave);
        bottomPanel.add(btnBack);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadCourses() {
        try {
            List<Course> all = CourseDAO.getAllCourses();
            firstSemModel.setRowCount(0);
            secondSemModel.setRowCount(0);

            for (Course c : all) {
                if (c.getSemester().equalsIgnoreCase("1st Semester")) {
                    if(studentType.equalsIgnoreCase("Regular")) {
                        firstSemModel.addRow(new Object[]{c.getCode(), c.getName(), c.getTotalUnits()});
                    } else {
                        firstSemModel.addRow(new Object[]{c.getCode(), c.getName(), c.getTotalUnits(), false});
                    }
                } else if (c.getSemester().equalsIgnoreCase("2nd Semester")) {
                    if(studentType.equalsIgnoreCase("Irregular")) {
                        secondSemModel.addRow(new Object[]{c.getCode(), c.getName(), c.getTotalUnits(), c.getPrerequisites()});
                    }
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void addFirstSemCourse() {
        int row = tblFirstSem.getSelectedRow();
        if(row == -1) { JOptionPane.showMessageDialog(this, "Select a course"); return; }

        String code = (String) firstSemModel.getValueAt(row,0);
        String name = (String) firstSemModel.getValueAt(row,1);
        int units = (Integer) firstSemModel.getValueAt(row,2);

        for(Course c : tempCourses) if(c.getCode().equals(code)) { 
            JOptionPane.showMessageDialog(this, "Course already added"); 
            return; 
        }

        if(totalUnits + units > 24) { JOptionPane.showMessageDialog(this, "Cannot exceed 24 total units"); return; }

        Course c = new Course(0, code, name, units, 0, units, "", "1st Semester");
        tempCourses.add(c);
        addedModel.addRow(new Object[]{code, name, units, "1st Semester"});

        totalUnits += units;
        lblTotalUnits.setText("Total Units: " + totalUnits);
    }

    private void dropFirstSemCourse() {
        int row = tblFirstSem.getSelectedRow();
        if(row == -1) { JOptionPane.showMessageDialog(this,"Select a course to drop"); return; }

        String code = (String) firstSemModel.getValueAt(row,0);
        tempCourses.removeIf(c -> c.getCode().equals(code));

        for(int i=0;i<addedModel.getRowCount();i++) {
            if(addedModel.getValueAt(i,0).equals(code)) {
                totalUnits -= (Integer) addedModel.getValueAt(i,2);
                addedModel.removeRow(i);
                break;
            }
        }

        lblTotalUnits.setText("Total Units: "+totalUnits);
    }

    private void addSecondSemCourse() {
        int row = tblSecondSem.getSelectedRow();
        if(row == -1) { JOptionPane.showMessageDialog(this,"Select a 2nd semester course"); return; }

        String code = (String) secondSemModel.getValueAt(row,0);
        String name = (String) secondSemModel.getValueAt(row,1);
        int units = (Integer) secondSemModel.getValueAt(row,2);
        String prereq = (String) secondSemModel.getValueAt(row,3);

        if(prereq != null && !prereq.isEmpty()) {
            boolean completed = false;
            for(int i=0;i<tblFirstSem.getRowCount();i++) {
                if(tblFirstSem.getValueAt(i,0).equals(prereq) && (Boolean)tblFirstSem.getValueAt(i,3)) {
                    completed = true; break;
                }
            }
            if(!completed) {
                JOptionPane.showMessageDialog(this,"Prerequisite not completed: "+prereq);
                return;
            }
        }

        for(Course c : tempCourses) if(c.getCode().equals(code)) { 
            JOptionPane.showMessageDialog(this,"Course already added"); return; 
        }

        if(totalUnits + units > 24) { JOptionPane.showMessageDialog(this,"Cannot exceed 24 total units"); return; }

        Course c = new Course(0, code, name, units,0,units, prereq, "2nd Semester");
        tempCourses.add(c);
        addedModel.addRow(new Object[]{code,name,units,"2nd Semester"});
        totalUnits += units;
        lblTotalUnits.setText("Total Units: "+totalUnits);
    }

    private void dropSecondSemCourse() {
        int row = tblSecondSem.getSelectedRow();
        if(row == -1) { JOptionPane.showMessageDialog(this,"Select a course to drop"); return; }

        String code = (String) secondSemModel.getValueAt(row,0);
        tempCourses.removeIf(c -> c.getCode().equals(code));

        for(int i=0;i<addedModel.getRowCount();i++) {
            if(addedModel.getValueAt(i,0).equals(code)) {
                totalUnits -= (Integer) addedModel.getValueAt(i,2);
                addedModel.removeRow(i);
                break;
            }
        }

        lblTotalUnits.setText("Total Units: "+totalUnits);
    }

   private void saveRegistration() {
    if (txtName.getText().isEmpty() || txtExternal.getText().isEmpty() || new String(txtPassword.getPassword()).isEmpty()) {
        JOptionPane.showMessageDialog(this, "Student info and password required");
        return;
    }

    if (tempCourses.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No courses added for registration");
        return;
    }

    try {
        // --- Check for duplicate external ID across all students ---
        if (studentId == 0 && StudentDAO.isExternalIdTaken(txtExternal.getText().trim())) {
            JOptionPane.showMessageDialog(this, "This Student ID already exists! Use a different ID.");
            return;
        }

        // ✅ Create new student only if not yet registered
        if (studentId == 0) {
            String password = new String(txtPassword.getPassword()); // <-- Added line

            Student s = new Student(
                txtExternal.getText().trim(),
                txtName.getText().trim(),
                txtProgram.getText().trim(),
                studentType,
                password // <-- Added here
            );

            studentId = StudentDAO.addStudent(s);
        }

        List<Course> validCourses = new ArrayList<>();
        for (Course c : tempCourses) {
            Course dbCourse = CourseDAO.getCourseByCode(c.getCode());
            if (dbCourse != null) validCourses.add(dbCourse);
            else JOptionPane.showMessageDialog(this, "Course not found in database: " + c.getCode());
        }

        if (!validCourses.isEmpty()) {
            StudentCourseDAO.addCourses(studentId, validCourses);
            JOptionPane.showMessageDialog(this, "Registration saved successfully");

            tempCourses.clear();
            addedModel.setRowCount(0);
            totalUnits = 0;
            lblTotalUnits.setText("Total Units: 0");
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error saving registration: " + ex.getMessage());
    }
}
   
   


}
