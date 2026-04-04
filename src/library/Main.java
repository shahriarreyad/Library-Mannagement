package library;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Library System");
        frame.setSize(500, 400);
        frame.setLayout(null);
        frame.getContentPane().setBackground(new Color(30, 30, 30));

        JLabel title = new JLabel("Library Management");
        title.setFont(new Font("Poppins", Font.BOLD, 28));
        title.setForeground(new Color(255, 240, 220));
        title.setBounds(150, 30, 300, 40);
        frame.add(title);

        JButton studentLogin = new JButton("Student Login");
        studentLogin.setBounds(150, 100, 200, 40);
        frame.add(studentLogin);

        JButton librarianLogin = new JButton("Librarian Login");
        librarianLogin.setBounds(150, 150, 200, 40);
        frame.add(librarianLogin);

        JButton studentSignup = new JButton("Student Signup");
        studentSignup.setBounds(50, 250, 150, 30);
        frame.add(studentSignup);

        JButton librarianSignup = new JButton("Librarian Signup");
        librarianSignup.setBounds(280, 250, 150, 30);
        frame.add(librarianSignup);

        Color coffee = new Color(108, 78, 55);
        JButton[] buttons = {studentLogin, librarianLogin, studentSignup, librarianSignup};
        for (JButton b : buttons) {
            b.setBackground(coffee);
            b.setForeground(Color.WHITE);
            b.setFont(new Font("Poppins", Font.BOLD, 14));
        }

        studentLogin.addActionListener(e -> {
            frame.dispose();
            new StudentLogin();
        });

        librarianLogin.addActionListener(e -> {
            frame.dispose();
            new LibrarianLogin();
        });

        studentSignup.addActionListener(e -> {
            frame.dispose();
            new StudentSignup();
        });

        librarianSignup.addActionListener(e -> {
            frame.dispose();
            new LibrarianSignup();
        });

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
