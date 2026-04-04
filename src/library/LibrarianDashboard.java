package library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.util.Vector;

public class LibrarianDashboard extends JFrame {
    String username;
    JTable studentsTable, booksTable, borrowTable;
    DefaultTableModel studentsModel, booksModel, borrowModel;

    public LibrarianDashboard(String username) {
        this.username = username;
        setTitle("Librarian Dashboard");
        setSize(1000, 650);
        setLayout(null);
        getContentPane().setBackground(new Color(30, 30, 30));

        JLabel welcomeLabel = new JLabel("Welcome Librarian: " + username);
        welcomeLabel.setFont(new Font("Poppins", Font.BOLD, 22));
        welcomeLabel.setForeground(new Color(255, 230, 200));
        welcomeLabel.setBounds(20, 10, 400, 30);
        add(welcomeLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(860, 15, 100, 30);
        logoutBtn.setBackground(new Color(108, 78, 55));
        logoutBtn.setForeground(Color.WHITE);
        add(logoutBtn);

        logoutBtn.addActionListener(e -> {
            dispose();
            new Main();
        });

        // Students Table
        studentsModel = new DefaultTableModel();
        studentsModel.setColumnIdentifiers(new String[]{"Student ID", "Name", "Email", "Username"});
        studentsTable = new JTable(studentsModel);
        JScrollPane studentsScroll = new JScrollPane(studentsTable);
        studentsScroll.setBounds(20, 50, 450, 200);
        add(studentsScroll);

        // Books Table
        booksModel = new DefaultTableModel();
        booksModel.setColumnIdentifiers(new String[]{"Book ID", "Title", "Author", "Available"});
        booksTable = new JTable(booksModel);
        JScrollPane booksScroll = new JScrollPane(booksTable);
        booksScroll.setBounds(520, 50, 450, 200);
        add(booksScroll);

        JButton removeBookBtn = new JButton("Remove Selected Book");
        removeBookBtn.setBounds(650, 260, 180, 30);
        removeBookBtn.setBackground(new Color(108, 78, 55));
        removeBookBtn.setForeground(Color.WHITE);
        add(removeBookBtn);

        // Add New Book UI components
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(520, 300, 40, 25);
        add(titleLabel);

        JTextField titleField = new JTextField();
        titleField.setBounds(570, 300, 180, 25);
        add(titleField);

        JLabel authorLabel = new JLabel("Author:");
        authorLabel.setForeground(Color.WHITE);
        authorLabel.setBounds(520, 335, 50, 25);
        add(authorLabel);

        JTextField authorField = new JTextField();
        authorField.setBounds(570, 335, 180, 25);
        add(authorField);

        JButton addBookBtn = new JButton("Add Book");
        addBookBtn.setBounds(770, 318, 120, 30);
        addBookBtn.setBackground(new Color(108, 78, 55));
        addBookBtn.setForeground(Color.WHITE);
        add(addBookBtn);

        // Borrow Records Table
        borrowModel = new DefaultTableModel();
        borrowModel.setColumnIdentifiers(new String[]{"Borrow ID", "Student", "Book Title", "Status"});
        borrowTable = new JTable(borrowModel);
        JScrollPane borrowScroll = new JScrollPane(borrowTable);
        borrowScroll.setBounds(20, 380, 950, 230);
        add(borrowScroll);

        loadStudents();
        loadBooks();
        loadBorrowRecords();

        removeBookBtn.addActionListener(e -> removeSelectedBook());

        addBookBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();

            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both title and author.");
                return;
            }

            try {
                Conn c = new Conn();
                String sql = "INSERT INTO BOOKS (title, author, available) VALUES (?, ?, 'YES')";
                java.sql.PreparedStatement ps = c.c.prepareStatement(sql);
                ps.setString(1, title);
                ps.setString(2, author);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Book added successfully!");
                titleField.setText("");
                authorField.setText("");
                loadBooks();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Failed to add book.");
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    void loadStudents() {
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT student_id, name, email, username FROM STUDENTS");
            studentsModel.setRowCount(0);
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("student_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("email"));
                row.add(rs.getString("username"));
                studentsModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void loadBooks() {
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT * FROM BOOKS");
            booksModel.setRowCount(0);
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("book_id"));
                row.add(rs.getString("title"));
                row.add(rs.getString("author"));
                row.add(rs.getString("available"));
                booksModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void loadBorrowRecords() {
        try {
            Conn c = new Conn();
            String query = "SELECT b.borrow_id, s.name as student, bk.title, b.status FROM BORROW_RECORDS b " +
                    "JOIN STUDENTS s ON b.student_id = s.student_id " +
                    "JOIN BOOKS bk ON b.book_id = bk.book_id";
            ResultSet rs = c.s.executeQuery(query);
            borrowModel.setRowCount(0);
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("borrow_id"));
                row.add(rs.getString("student"));
                row.add(rs.getString("title"));
                row.add(rs.getString("status"));
                borrowModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void removeSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a book to remove.");
            return;
        }

        String bookId = booksModel.getValueAt(selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to remove this book?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Conn c = new Conn();

            // Remove borrow records for this book first (to avoid FK constraints)
            String delBorrows = "DELETE FROM BORROW_RECORDS WHERE book_id = ?";
            java.sql.PreparedStatement ps1 = c.c.prepareStatement(delBorrows);
            ps1.setString(1, bookId);
            ps1.executeUpdate();

            // Delete book
            String delBook = "DELETE FROM BOOKS WHERE book_id = ?";
            java.sql.PreparedStatement ps = c.c.prepareStatement(delBook);
            ps.setString(1, bookId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Book removed.");
            loadBooks();
            loadBorrowRecords();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
