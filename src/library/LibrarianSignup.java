package library;

import javax.swing.*;
import java.awt.*;
import java.sql.PreparedStatement;

public class LibrarianSignup extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField, confirmPasswordField;

    public LibrarianSignup() {
        setTitle("Librarian Signup");
        setSize(400, 350);
        setLayout(null);
        getContentPane().setBackground(new Color(30, 30, 30));

        JLabel heading = new JLabel("Librarian Registration");
        heading.setFont(new Font("Poppins", Font.BOLD, 22));
        heading.setForeground(new Color(255, 230, 200));
        heading.setBounds(100, 20, 300, 30);
        add(heading);

        int y = 80;
        JLabel usernameLabel = label("Username", 50, y);
        usernameField = field(180, y); y += 50;

        JLabel passLabel = label("Password", 50, y);
        passwordField = new JPasswordField(); passwordField.setBounds(180, y, 160, 25); y += 50;

        JLabel confirmPassLabel = label("Confirm Password", 50, y);
        confirmPasswordField = new JPasswordField(); confirmPasswordField.setBounds(180, y, 160, 25); y += 50;

        add(usernameLabel); add(usernameField);
        add(passLabel); add(passwordField);
        add(confirmPassLabel); add(confirmPasswordField);

        JButton submitBtn = new JButton("Register");
        submitBtn.setBounds(140, y, 120, 30);
        submitBtn.setBackground(new Color(108, 78, 55));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Poppins", Font.BOLD, 14));
        add(submitBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(10, 270, 80, 25);
        backBtn.setBackground(Color.DARK_GRAY);
        backBtn.setForeground(Color.WHITE);
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new Main();
        });

        submitBtn.addActionListener(e -> registerLibrarian());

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
        tf.setBounds(x, y, 160, 25);
        return tf;
    }

    void registerLibrarian() {
        String username = usernameField.getText();
        String pass = new String(passwordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!pass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Conn c = new Conn();
            String query = "INSERT INTO LIBRARIANS (username, password) VALUES (?, ?)";
            PreparedStatement ps = c.c.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, pass);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Librarian Registered Successfully");
            dispose();
            new LibrarianLogin();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Username might already exist or DB error.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
