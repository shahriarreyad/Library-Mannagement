package library;

import javax.swing.*;
import java.awt.*;
import java.sql.PreparedStatement;

public class StudentSignup extends JFrame {
    JTextField nameField, idField, emailField, usernameField;
    JPasswordField passwordField, confirmPasswordField;

    public StudentSignup() {
        setTitle("Student Signup");
        setSize(450, 500);
        setLayout(null);
        getContentPane().setBackground(new Color(30, 30, 30));

        JLabel heading = new JLabel("Student Registration");
        heading.setFont(new Font("Poppins", Font.BOLD, 22));
        heading.setForeground(new Color(255, 230, 200));
        heading.setBounds(100, 20, 300, 30);
        add(heading);

        int y = 70, gap = 50;

        JLabel nameLabel = label("Full Name", 50, y);
        nameField = field(200, y); y += gap;

        JLabel idLabel = label("Student ID", 50, y);
        idField = field(200, y); y += gap;

        JLabel emailLabel = label("Email", 50, y);
        emailField = field(200, y); y += gap;

        JLabel usernameLabel = label("Username", 50, y);
        usernameField = field(200, y); y += gap;

        JLabel passLabel = label("Password", 50, y);
        passwordField = new JPasswordField(); passwordField.setBounds(200, y, 180, 25); y += gap;

        JLabel confirmPassLabel = label("Confirm Password", 50, y);
        confirmPasswordField = new JPasswordField(); confirmPasswordField.setBounds(200, y, 180, 25); y += gap;

        add(nameLabel); add(nameField);
        add(idLabel); add(idField);
        add(emailLabel); add(emailField);
        add(usernameLabel); add(usernameField);
        add(passLabel); add(passwordField);
        add(confirmPassLabel); add(confirmPasswordField);

        JButton submitBtn = new JButton("Register");
        submitBtn.setBounds(150, y + 20, 130, 35);
        submitBtn.setBackground(new Color(108, 78, 55));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Poppins", Font.BOLD, 14));
        add(submitBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(10, 420, 80, 25);
        backBtn.setBackground(Color.DARK_GRAY);
        backBtn.setForeground(Color.WHITE);
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new Main();
        });

        submitBtn.addActionListener(e -> registerStudent());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    JLabel label(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 140, 25);
        l.setForeground(new Color(220, 200, 180));
        return l;
    }

    JTextField field(int x, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(x, y, 180, 25);
        return tf;
    }

    void registerStudent() {
        String name = nameField.getText();
        String studentId = idField.getText();
        String email = emailField.getText();
        String username = usernameField.getText();
        String pass = new String(passwordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || studentId.isEmpty() || email.isEmpty() || username.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!pass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Conn c = new Conn();
            String query = "INSERT INTO STUDENTS (name, student_id, email, username, password) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = c.c.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, studentId);
            ps.setString(3, email);
            ps.setString(4, username);
            ps.setString(5, pass);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Registered Successfully");
            dispose();
            new StudentLogin();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Username might already exist or DB error.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
