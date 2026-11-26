package jframe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Book;
import model.IssueBookDetail;
import model.Student;

/**
 * Fachada (padrão Facade) responsável por centralizar e coordenar as operações
 * de negócio e persistência relacionadas a empréstimo e devolução de livros.
 */
public class LibraryFacade {

    /**
     * Consulta os dados de um livro pelo identificador.
     *
     * @param bookId identificador do livro
     * @return {@link Book} encontrado ou {@code null} caso não exista
     * @throws SQLException se ocorrer erro na consulta ao banco
     */
    public Book getBookDetails(int bookId) throws SQLException {
        String sql = "select * from book_details where book_id=?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, bookId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                            rs.getInt("book_id"),
                            rs.getString("book_name"),
                            rs.getString("author"),
                            rs.getInt("quantity"));
                }
            }
        }
        return null;
    }

    /**
     * Consulta os dados de um estudante pelo identificador.
     *
     * @param studentId identificador do estudante
     * @return {@link Student} encontrado ou {@code null} caso não exista
     * @throws SQLException se ocorrer erro na consulta ao banco
     */
    public Student getStudentDetails(int studentId) throws SQLException {
        String sql = "select * from student_details where student_id=?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, studentId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("student_id"),
                            rs.getString("student_name"),
                            rs.getString("course"),
                            rs.getString("branch"));
                }
            }
        }
        return null;
    }

    /**
     * Verifica se já existe um empréstimo pendente do livro para o estudante informado.
     *
     * @param bookId identificador do livro
     * @param studentId identificador do estudante
     * @return {@code true} se houver empréstimo com status {@code "pending"}
     * @throws SQLException se ocorrer erro na consulta ao banco
     */
    public boolean isAlreadyIssued(int bookId, int studentId) throws SQLException {
        try (Connection con = DatabaseConnection.getInstance().getConnection()) {
            return isAlreadyIssued(con, bookId, studentId);
        }
    }

    /**
     * Coordena o registro de um novo empréstimo e a atualização do estoque do livro.
     *
     * @param issueBookDetail dados do empréstimo a registrar
     * @return {@code true} se o empréstimo e a atualização de quantidade forem concluídos
     * @throws SQLException se ocorrer erro de persistência no banco
     */
    public boolean issueBook(IssueBookDetail issueBookDetail) throws SQLException {
        if (issueBookDetail == null) {
            throw new IllegalArgumentException("IssueBookDetail não pode ser nulo.");
        }

        String status = (issueBookDetail.getStatus() == null || issueBookDetail.getStatus().isEmpty())
                ? "pending"
                : issueBookDetail.getStatus();

        try (Connection con = DatabaseConnection.getInstance().getConnection()) {
            boolean previousAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                int bookId = issueBookDetail.getBookId();
                int studentId = issueBookDetail.getStudentId();

                if (isAlreadyIssued(con, bookId, studentId)
                        || !hasAvailableBook(con, bookId)
                        || !studentExists(con, studentId)) {
                    con.rollback();
                    return false;
                }

                String insertSql = "insert into issue_book_details(book_id,book_name,student_id,student_name,issue_date,due_date,status)values(?,?,?,?,?,?,?)";
                int insertedRows;
                try (PreparedStatement pst = con.prepareStatement(insertSql)) {
                    pst.setInt(1, bookId);
                    pst.setString(2, issueBookDetail.getBookName());
                    pst.setInt(3, studentId);
                    pst.setString(4, issueBookDetail.getStudentName());
                    pst.setString(5, issueBookDetail.getIssueDate());
                    pst.setString(6, issueBookDetail.getDueDate());
                    pst.setString(7, status);
                    insertedRows = pst.executeUpdate();
                }

                if (insertedRows == 0 || !updateBookQuantity(con, bookId, -1)) {
                    con.rollback();
                    return false;
                }

                con.commit();
                return true;
            } catch (SQLException ex) {
                rollbackQuietly(con, ex);
                throw ex;
            } finally {
                restoreAutoCommitQuietly(con, previousAutoCommit);
            }
        }
    }

    /**
     * Sobrecarga conveniente para registrar um empréstimo informando os campos individuais.
     */
    public boolean issueBook(int bookId, String bookName, int studentId,
            String studentName, String issueDate, String dueDate) throws SQLException {
        IssueBookDetail detail = new IssueBookDetail(
                bookId, bookName, studentId, studentName, issueDate, dueDate, "pending");
        return issueBook(detail);
    }

    /**
     * Consulta os detalhes de um empréstimo pendente para exibição na tela de devolução.
     *
     * @param bookId identificador do livro
     * @param studentId identificador do estudante
     * @return {@link IssueBookDetail} pendente ou {@code null} caso não exista
     * @throws SQLException se ocorrer erro na consulta ao banco
     */
    public IssueBookDetail getIssueBookDetails(int bookId, int studentId) throws SQLException {
        String sql = "select * from issue_book_details where book_id=? and student_id=? and status=?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, bookId);
            pst.setInt(2, studentId);
            pst.setString(3, "pending");
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new IssueBookDetail(
                            rs.getInt("id"),
                            rs.getInt("book_id"),
                            rs.getString("book_name"),
                            rs.getInt("student_id"),
                            rs.getString("student_name"),
                            rs.getString("issue_date"),
                            rs.getString("due_date"),
                            rs.getString("status"));
                }
            }
        }
        return null;
    }

    /**
     * Coordena o processamento da devolução do livro e o incremento do estoque disponível.
     *
     * @param bookId identificador do livro
     * @param studentId identificador do estudante
     * @return {@code true} se a devolução e a atualização de quantidade forem concluídas
     * @throws SQLException se ocorrer erro de persistência no banco
     */
    public boolean returnBook(int bookId, int studentId) throws SQLException {
        try (Connection con = DatabaseConnection.getInstance().getConnection()) {
            boolean previousAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                String updateIssueSql = "update issue_book_details set status=? where book_id=? and student_id=? and status=?";
                int updatedIssues;
                try (PreparedStatement pst = con.prepareStatement(updateIssueSql)) {
                    pst.setString(1, "returned");
                    pst.setInt(2, bookId);
                    pst.setInt(3, studentId);
                    pst.setString(4, "pending");
                    updatedIssues = pst.executeUpdate();
                }

                if (updatedIssues == 0 || !updateBookQuantity(con, bookId, 1)) {
                    con.rollback();
                    return false;
                }

                con.commit();
                return true;
            } catch (SQLException ex) {
                rollbackQuietly(con, ex);
                throw ex;
            } finally {
                restoreAutoCommitQuietly(con, previousAutoCommit);
            }
        }
    }

    private boolean isAlreadyIssued(Connection con, int bookId, int studentId) throws SQLException {
        String sql = "select 1 from issue_book_details where book_id=? and student_id=? and status=?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, bookId);
            pst.setInt(2, studentId);
            pst.setString(3, "pending");
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean hasAvailableBook(Connection con, int bookId) throws SQLException {
        String sql = "select quantity from book_details where book_id=?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, bookId);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() && rs.getInt("quantity") > 0;
            }
        }
    }

    private boolean studentExists(Connection con, int studentId) throws SQLException {
        String sql = "select 1 from student_details where student_id=?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, studentId);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean updateBookQuantity(Connection con, int bookId, int delta) throws SQLException {
        String sql = delta < 0
                ? "update book_details set quantity=quantity-? where book_id=? and quantity>=?"
                : "update book_details set quantity=quantity+? where book_id=?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, Math.abs(delta));
            pst.setInt(2, bookId);
            if (delta < 0) {
                pst.setInt(3, Math.abs(delta));
            }
            return pst.executeUpdate() > 0;
        }
    }

    private void rollbackQuietly(Connection con, SQLException primaryEx) {
        try {
            con.rollback();
        } catch (SQLException suppressed) {
            primaryEx.addSuppressed(suppressed);
        }
    }

    private void restoreAutoCommitQuietly(Connection con, boolean previousAutoCommit) {
        try {
            con.setAutoCommit(previousAutoCommit);
        } catch (SQLException ignored) {
        }
    }
}
