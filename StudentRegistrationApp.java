package app.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import java.awt.*;

public class StudentRegistrationApp extends JFrame {

    private JButton btnStudent, btnAdmin;
    private JButton btnRegister, btnView, btnRegular, btnIrregular, btnBack1, btnBack2;
    private JLabel lblInstruction;
    private JPanel mainPanel, studentActionPanel, studentTypePanel;

    public StudentRegistrationApp() {
        // === Apply FlatLaf Dark Theme ===
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());

            UIManager.put("defaultFont", new Font("Quicksand", Font.PLAIN, 14));

            // Smooth rounded UI
            UIManager.put("Component.arc", 15);
            UIManager.put("Button.arc", 20);
            UIManager.put("Component.focusWidth", 1);

            // ⚡ Custom color theme (Black + Yellow)
            Color yellow = new Color(0xFFBE00);
            Color darkYellow = new Color(0xE6AB00);

            UIManager.put("Button.background", yellow);
            UIManager.put("Button.foreground", Color.BLACK);
            UIManager.put("Button.hoverBackground", darkYellow);
            UIManager.put("Button.pressedBackground", darkYellow);

            UIManager.put("Panel.background", new Color(0x050505));
            UIManager.put("Label.foreground", Color.WHITE);

        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf: " + ex.getMessage());
        }

        setTitle("Student Registration App");
        setSize(400, 500); // Increased height for bigger hat
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
     
        
        // === Header Panel (Bulb + Labels) ===
JPanel headerPanel = new JPanel();
headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
headerPanel.setBackground(new Color(0x050505));

// Load static image
ImageIcon hatIcon = new ImageIcon(getClass().getResource("/resources/icons/bulb.png"));

// Scale image smoothly
Image img = hatIcon.getImage();
Image scaledImg = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH);
hatIcon = new ImageIcon(scaledImg);

// Bulb label
JLabel lblBulb = new JLabel(hatIcon, JLabel.CENTER);
lblBulb.setAlignmentX(Component.CENTER_ALIGNMENT);
lblBulb.setBorder(BorderFactory.createEmptyBorder(40, 0, 10, 0)); // More space above the bulb

// "Course Registration" label (prominent, directly below the bulb)
JLabel lblCourse = new JLabel("Course Registration", JLabel.CENTER);
lblCourse.setFont(new Font("Segoe UI", Font.BOLD, 20)); // Bigger and bolder
lblCourse.setForeground(new Color(0xFFBE00));
lblCourse.setAlignmentX(Component.CENTER_ALIGNMENT);
lblCourse.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

// "Select your role" label (closer to buttons)
lblInstruction = new JLabel("Select your role:", JLabel.CENTER);
lblInstruction.setFont(new Font("Segoe UI", Font.PLAIN, 14));
lblInstruction.setForeground(new Color(0xFFBE00));
lblInstruction.setAlignmentX(Component.CENTER_ALIGNMENT);
lblInstruction.setBorder(BorderFactory.createEmptyBorder(2, 0, 5, 0)); // Less space below

// Add to header panel
headerPanel.add(lblBulb);
headerPanel.add(lblCourse);
headerPanel.add(lblInstruction);


        // === Role Buttons ===
        btnStudent = new JButton("Student");
        btnAdmin = new JButton("Admin");

        mainPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        mainPanel.add(btnStudent);
        mainPanel.add(btnAdmin);

        // === Student Action Buttons ===
        btnRegister = new JButton("Register");
        btnView = new JButton("View");
        btnBack1 = new JButton("Back");

        studentActionPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        studentActionPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        studentActionPanel.add(btnRegister);
        studentActionPanel.add(btnView);
        studentActionPanel.add(btnBack1);
        studentActionPanel.setVisible(false);

        // === Student Type Buttons ===
        btnRegular = new JButton("Regular");
        btnIrregular = new JButton("Irregular");
        btnBack2 = new JButton("Back");

        studentTypePanel = new JPanel(new GridLayout(3, 1, 10, 10));
        studentTypePanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        studentTypePanel.add(btnRegular);
        studentTypePanel.add(btnIrregular);
        studentTypePanel.add(btnBack2);
        studentTypePanel.setVisible(false);

        // === Center Panels (Card Layout) ===
        JPanel centerPanel = new JPanel(new CardLayout());
        centerPanel.add(mainPanel, "MAIN");
        centerPanel.add(studentActionPanel, "STUDENT_ACTION");
        centerPanel.add(studentTypePanel, "STUDENT_TYPE");

        // === Layout ===
        setLayout(new BorderLayout(10, 10));
        add(headerPanel, BorderLayout.NORTH); // <-- use header panel with big hat
        add(centerPanel, BorderLayout.CENTER);

        // === Button Actions ===
        btnStudent.addActionListener(e -> {
            mainPanel.setVisible(false);
            studentActionPanel.setVisible(true);
            lblInstruction.setText("Select an action:");
        });

        btnAdmin.addActionListener(e -> {
            JPasswordField pf = new JPasswordField();
            int okCxl = JOptionPane.showConfirmDialog(
                    this, pf, "Enter Admin Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (okCxl == JOptionPane.OK_OPTION) {
                String password = new String(pf.getPassword());
                if (password.equals("123")) {
                    new AdminWindow().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect password!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnRegister.addActionListener(e -> {
            studentActionPanel.setVisible(false);
            studentTypePanel.setVisible(true);
            lblInstruction.setText("Select your student type:");
        });

        btnView.addActionListener(e -> {
            new StudentLogin().setVisible(true);
            dispose();
        });

        btnRegular.addActionListener(e -> {
            new RegistrationWindow("Regular").setVisible(true);
            dispose();
        });

        btnIrregular.addActionListener(e -> {
            new RegistrationWindow("Irregular").setVisible(true);
            dispose();
        });

        btnBack1.addActionListener(e -> {
            studentActionPanel.setVisible(false);
            mainPanel.setVisible(true);
            lblInstruction.setText("Select your role:");
        });

        btnBack2.addActionListener(e -> {
            studentTypePanel.setVisible(false);
            studentActionPanel.setVisible(true);
            lblInstruction.setText("Select an action:");
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StudentRegistrationApp().setVisible(true);
        });
    }
}
