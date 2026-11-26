package jframe;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gerenciador centralizado de conexões JDBC com o banco de dados MySQL.
 * Implementa o padrão Singleton para garantir uma única instância do gerenciador,
 * abrindo uma nova conexão sob demanda a cada chamada de {@link #getConnection()}.
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/library_management_system?serverTimezone=America/Sao_Paulo&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private static volatile DatabaseConnection instance;

    private DatabaseConnection() {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("Driver JDBC do MySQL não encontrado: " + DRIVER, ex);
        }
    }

    /**
     * Retorna a instância única (thread-safe) de {@link DatabaseConnection}.
     *
     * @return instância Singleton do gerenciador de conexões
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Abre e retorna uma nova conexão JDBC com o banco de dados.
     * Quem chama este método é responsável por fechar a conexão após o uso.
     *
     * @return nova {@link Connection} JDBC aberta
     * @throws SQLException se ocorrer erro ao conectar ao banco de dados
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
