package library;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LibraryService {

    // LOGIN
    public User login(String username, String password) {
        try (Connection c = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(rs.getString("username"), rs.getString("role"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ADD BOOK (ADMIN ONLY)
    public void addBook(User user, String title, String author, String category) {
        if (!user.isAdmin()) {
            System.out.println("Access Denied: Only admins can add books.");
            return;
        }

        try (Connection c = DBConnection.getConnection()) {
            String sql = "INSERT INTO books(title,author,category,available) VALUES(?,?,?,true)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // GET BOOKS
    public List<Book> getBooks() {
        List<Book> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection()) {
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM books");
            while (rs.next()) {
                list.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getBoolean("available"),
                        rs.getDate("issue_date") == null ? null : rs.getDate("issue_date").toLocalDate(),
                        rs.getDate("return_date") == null ? null : rs.getDate("return_date").toLocalDate()
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // BORROW BOOK
    public void borrowBook(int id) {
        try (Connection c = DBConnection.getConnection()) {
            LocalDate issue = LocalDate.now();
            LocalDate ret = issue.plusDays(7);

            String sql = "UPDATE books SET available=false, issue_date=?, return_date=? WHERE id=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setDate(1, Date.valueOf(issue));
            ps.setDate(2, Date.valueOf(ret));
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // RETURN BOOK
    public String returnBook(int id) {
        try (Connection c = DBConnection.getConnection()) {
            ResultSet rs = c.createStatement().executeQuery("SELECT return_date FROM books WHERE id=" + id);
            if (rs.next()) {
                Date returnDate = rs.getDate("return_date");
                long fine = 0;
                if (returnDate != null) {
                    LocalDate ret = returnDate.toLocalDate();
                    long days = java.time.temporal.ChronoUnit.DAYS.between(ret, LocalDate.now());
                    if (days > 0) fine = days * 5;
                }
                c.createStatement().executeUpdate(
                        "UPDATE books SET available=true, issue_date=NULL, return_date=NULL WHERE id=" + id
                );
                return "Returned! Fine: Rs " + fine;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "Returned!";
    }

    // DELETE BOOK (ADMIN ONLY)
    public void deleteBook(User user, int id) {
        if (!user.isAdmin()) return;
        try (Connection c = DBConnection.getConnection()) {
            c.createStatement().executeUpdate("DELETE FROM books WHERE id=" + id);
        } catch (Exception e) { e.printStackTrace(); }
    }
}