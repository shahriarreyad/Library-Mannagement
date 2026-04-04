package library;

import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;

public class LibrarianLogin extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;

    public LibrarianLogin() {
        setTitle("Librarian Login");
        setSize(400, 300);
        setLayout(null);
        getContentPane().setBackground(new Color(30, 30, 30));

        JLabel heading = new JLabel("Librarian Login");
        heading.setFont(new Font("Poppins", Font.BOLD, 22));
        heading.setForeground(new Color(255, 230, 200));
        heading.setBounds(120, 20, 200, 30);
        add(heading);

        JLabel userLabel = label("Username", 50, 80);
        usernameField = field(180, 80);

        JLabel passLabel = label("Password", 50, 130);
        passwordField = new JPasswordField(); passwordField.setBounds(180, 130, 160, 25);

        add(userLabel); add(usernameField);
        add(passLabel); add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(140, 190, 120, 30);
        loginBtn.setBackground(new Color(108, 78, 55));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Poppins", Font.BOLD, 14));
        add(loginBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(10, 230, 80, 25);
        backBtn.setBackground(Color.DARK_GRAY);
        backBtn.setForeground(Color.WHITE);
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new Main();
        });

        loginBtn.addActionListener(e -> authenticate());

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

    void authenticate() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Conn c = new Conn();
            String query = "SELECT * FROM LIBRARIANS WHERE username = ? AND password = ?";
            java.sql.PreparedStatement ps = c.c.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                dispose();
                new LibrarianDashboard(username);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB error!", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
