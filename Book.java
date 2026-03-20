package library;

import java.time.LocalDate;

public class Book {
    private int id;
    private String title;
    private String author;
    private String category;
    private boolean available;
    private LocalDate issueDate;
    private LocalDate returnDate;

    public Book(int id, String title, String author, String category, boolean available,
                LocalDate issueDate, LocalDate returnDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.available = available;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getReturnDate() { return returnDate; }
}