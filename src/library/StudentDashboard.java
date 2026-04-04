package library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.util.Vector;

public class StudentDashboard extends JFrame {
    String username;
    JTable booksTable, borrowedTable;
    DefaultTableModel booksModel, borrowedModel;

    public StudentDashboard(String username) {
        this.username = username;
        setTitle("Student Dashboard");
        setSize(900, 600);
        setLayout(null);
        getContentPane().setBackground(new Color(30, 30, 30));

        JLabel welcomeLabel = new JLabel("Welcome, " + username);
        welcomeLabel.setFont(new Font("Poppins", Font.BOLD, 22));
        welcomeLabel.setForeground(new Color(255, 230, 200));
        welcomeLabel.setBounds(30, 10, 300, 30);
        add(welcomeLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(770, 15, 100, 30);
        logoutBtn.setBackground(new Color(108, 78, 55));
        logoutBtn.setForeground(Color.WHITE);
        add(logoutBtn);

        logoutBtn.addActionListener(e -> {
            dispose();
            new Main();
        });

        // Books List Table
        booksModel = new DefaultTableModel();
        booksModel.setColumnIdentifiers(new String[]{"Book ID", "Title", "Author", "Available"});

        booksTable = new JTable(booksModel);
        JScrollPane booksScroll = new JScrollPane(booksTable);
        booksScroll.setBounds(30, 60, 820, 200);
        add(booksScroll);

        JButton borrowBtn = new JButton("Borrow Selected Book");
        borrowBtn.setBounds(320, 270, 250, 30);
        borrowBtn.setBackground(new Color(108, 78, 55));
        borrowBtn.setForeground(Color.WHITE);
        add(borrowBtn);

        // Borrowed Books Table
        borrowedModel = new DefaultTableModel();
        borrowedModel.setColumnIdentifiers(new String[]{"Borrow ID", "Book Title", "Status"});

        borrowedTable = new JTable(borrowedModel);
        JScrollPane borrowedScroll = new JScrollPane(borrowedTable);
        borrowedScroll.setBounds(30, 310, 820, 200);
        add(borrowedScroll);

        JButton returnBtn = new JButton("Return Selected Book");
        returnBtn.setBounds(320, 520, 250, 30);
        returnBtn.setBackground(new Color(108, 78, 55));
        returnBtn.setForeground(Color.WHITE);
        add(returnBtn);

        loadBooks();
        loadBorrowedBooks();

        borrowBtn.addActionListener(e -> borrowBook());
        returnBtn.addActionListener(e -> returnBook());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    void loadBooks() {
        try {
            Conn c = new Conn();
            String query = "SELECT * FROM BOOKS";
            ResultSet rs = c.s.executeQuery(query);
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

    void loadBorrowedBooks() {
        try {
            Conn c = new Conn();
            String query = "SELECT b.borrow_id, bk.title, b.status FROM BORROW_RECORDS b " +
                    "JOIN BOOKS bk ON b.book_id = bk.book_id " +
                    "JOIN STUDENTS s ON b.student_id = s.student_id " +
                    "WHERE s.username = ?";

            java.sql.PreparedStatement ps = c.c.prepareStatement(query);
            // Get student_id by username
            String idQuery = "SELECT student_id FROM STUDENTS WHERE username = ?";
            java.sql.PreparedStatement idPs = c.c.prepareStatement(idQuery);
            idPs.setString(1, username);
            ResultSet idRs = idPs.executeQuery();
            if (idRs.next()) {
                String studentId = idRs.getString("student_id");
                ps.setString(1, username);

                ps.setString(1, username);
                ps.setString(1, username); // just to be sure - but it only expects one param, corrected below

                // Correct: use studentId in where
                query = "SELECT b.borrow_id, bk.title, b.status FROM BORROW_RECORDS b " +
                        "JOIN BOOKS bk ON b.book_id = bk.book_id " +
                        "WHERE b.student_id = ?";
                ps = c.c.prepareStatement(query);
                ps.setString(1, studentId);

                ResultSet rs = ps.executeQuery();
                borrowedModel.setRowCount(0);
                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("borrow_id"));
                    row.add(rs.getString("title"));
                    row.add(rs.getString("status"));
                    borrowedModel.addRow(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void borrowBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return;
        }

        String bookId = booksModel.getValueAt(selectedRow, 0).toString();
        String available = booksModel.getValueAt(selectedRow, 3).toString();

        if (!available.equalsIgnoreCase("YES")) {
            JOptionPane.showMessageDialog(this, "Book not available!");
            return;
        }

        try {
            Conn c = new Conn();

            // Get student_id from username
            String idQuery = "SELECT student_id FROM STUDENTS WHERE username = ?";
            java.sql.PreparedStatement idPs = c.c.prepareStatement(idQuery);
            idPs.setString(1, username);
            ResultSet idRs = idPs.executeQuery();
            String studentId = null;
            if (idRs.next()) studentId = idRs.getString("student_id");

            if (studentId == null) {
                JOptionPane.showMessageDialog(this, "Student ID not found!");
                return;
            }

            // Insert borrow record
            String insertQuery = "INSERT INTO BORROW_RECORDS (student_id, book_id, status) VALUES (?, ?, 'BORROWED')";
            java.sql.PreparedStatement ps = c.c.prepareStatement(insertQuery);
            ps.setString(1, studentId);
            ps.setString(2, bookId);
            ps.executeUpdate();

            // Update book availability
            String updateBook = "UPDATE BOOKS SET available = 'NO' WHERE book_id = ?";
            java.sql.PreparedStatement up = c.c.prepareStatement(updateBook);
            up.setString(1, bookId);
            up.executeUpdate();

            JOptionPane.showMessageDialog(this, "Book borrowed successfully!");
            loadBooks();
            loadBorrowedBooks();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void returnBook() {
        int selectedRow = borrowedTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a borrowed book first.");
            return;
        }

        String borrowId = borrowedModel.getValueAt(selectedRow, 0).toString();

        try {
            Conn c = new Conn();

            // Get book_id from borrow record
            String bookQuery = "SELECT book_id FROM BORROW_RECORDS WHERE borrow_id = ?";
            java.sql.PreparedStatement psBook = c.c.prepareStatement(bookQuery);
            psBook.setString(1, borrowId);
            ResultSet rsBook = psBook.executeQuery();

            if (!rsBook.next()) {
                JOptionPane.showMessageDialog(this, "Borrow record not found.");
                return;
            }

            String bookId = rsBook.getString("book_id");

            // Update borrow record status to RETURNED
            String updateBorrow = "UPDATE BORROW_RECORDS SET status = 'RETURNED' WHERE borrow_id = ?";
            java.sql.PreparedStatement psReturn = c.c.prepareStatement(updateBorrow);
            psReturn.setString(1, borrowId);
            psReturn.executeUpdate();

            // Update book availability to YES
            String updateBook = "UPDATE BOOKS SET available = 'YES' WHERE book_id = ?";
            java.sql.PreparedStatement psBookUpdate = c.c.prepareStatement(updateBook);
            psBookUpdate.setString(1, bookId);
            psBookUpdate.executeUpdate();

            JOptionPane.showMessageDialog(this, "Book returned successfully!");
            loadBooks();
            loadBorrowedBooks();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
