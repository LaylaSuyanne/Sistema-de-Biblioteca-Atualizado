package model;

/**
 * Representa a tabela student_details do banco de dados.
 */
public class Student {
    private int studentId;
    private String studentName;
    private String course;
    private String branch;

    public Student() {
    }

    public Student(int studentId, String studentName, String course, String branch) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.course = course;
        this.branch = branch;
    }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
}
