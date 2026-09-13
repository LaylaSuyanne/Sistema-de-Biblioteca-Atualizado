package model;

/**
 * Representa a tabela issue_book_details do banco de dados.
 */
public class IssueBookDetail {
    private int id;
    private int bookId;
    private String bookName;
    private int studentId;
    private String studentName;
    private String issueDate;
    private String dueDate;
    private String status;

    public IssueBookDetail() {
    }

    public IssueBookDetail(int id, int bookId, String bookName, int studentId,
            String studentName, String issueDate, String dueDate, String status) {
        this.id = id;
        this.bookId = bookId;
        this.bookName = bookName;
        this.studentId = studentId;
        this.studentName = studentName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public IssueBookDetail(int bookId, String bookName, int studentId,
            String studentName, String issueDate, String dueDate, String status) {
        this(0, bookId, bookName, studentId, studentName, issueDate, dueDate, status);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
