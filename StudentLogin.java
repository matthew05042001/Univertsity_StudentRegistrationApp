package app.ui;

import app.dao.StudentDAO;
import app.models.Student;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class StudentLogin extends JFrame {

    private JTextField txtExternal;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnBack;

    public StudentLogin() {
        setTitle("Student Login");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        txtExternal = new JTextField();
        txtPassword = new JPasswordField();
        btnLogin = new JButton("Login");
        btnBack = new JButton("Back");

        // --- Layout ---
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("External ID:"));
        panel.add(txtExternal);
        panel.add(new JLabel("Password:"));
        panel.add(txtPassword);

        panel.add(new JLabel("")); // filler cell
        panel.add(btnLogin);
        panel.add(new JLabel("")); // filler cell
        panel.add(btnBack);

        add(panel);

        // --- Action Listeners ---
        btnLogin.addActionListener(e -> authenticate());
        btnBack.addActionListener(e -> goBack());
    }

    private void authenticate() {
        String externalId = txtExternal.getText().trim();
        String password = new String(txtPassword.getPassword());

        try {
            Student s = StudentDAO.login(externalId, password);
            if (s != null) {
                JOptionPane.showMessageDialog(this, "Welcome " + s.getName());
                new StudentDashboard(s).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void goBack() {
        new StudentRegistrationApp().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentLogin().setVisible(true));
    }
}
