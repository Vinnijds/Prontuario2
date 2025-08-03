package prontuario.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {

    private static Connection connection = null;

    private static String DB_URL;
    private static String DB_NAME;
    private static String DB_USER;
    private static String DB_PASSWORD;

    static {
        loadConfig(); // Carrega as configurações primeiro
        
        // Adiciona uma verificação para garantir que os parâmetros foram carregados
        if (DB_URL == null || DB_NAME == null || DB_USER == null) {
            System.err.println("Erro: Parâmetros de conexão com o banco de dados não foram carregados corretamente.");
            System.err.println("Verifique se o arquivo 'config.properties' existe e está na pasta de recursos.");
        } else {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                createDatabaseAndTables();
                connection = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
                System.out.println("Conexão com o banco de dados estabelecida com sucesso!");
            } catch (ClassNotFoundException e) {
                System.err.println("Erro: Driver JDBC do MySQL não encontrado. Verifique se o .jar está no classpath.");
                e.printStackTrace();
            } catch (SQLException e) {
                System.err.println("Erro ao conectar ou criar o banco de dados/tabelas. Verifique suas credenciais e se o MySQL está rodando.");
                e.printStackTrace();
            }
        }
    }
    
    private static void loadConfig() {
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            if (input == null) {
                System.err.println("Erro: Arquivo de configuração 'config.properties' não encontrado.");
                return;
            }
            prop.load(input);
            DB_URL = prop.getProperty("DB_URL");
            DB_NAME = prop.getProperty("DB_NAME");
            DB_USER = prop.getProperty("DB_USER");
            DB_PASSWORD = prop.getProperty("DB_PASSWORD");
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de configuração.");
            e.printStackTrace();
        }
    }

    private static void createDatabaseAndTables() throws SQLException {
        try (Connection tempConnection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            Statement stmt = tempConnection.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            System.out.println("Banco de dados " + DB_NAME + " criado ou já existente.");

            Connection dbConnection = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
            Statement dbStmt = dbConnection.createStatement();

            String createPacientesTable = "CREATE TABLE IF NOT EXISTS pacientes (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "nome VARCHAR(255) NOT NULL," +
                    "cpf VARCHAR(14) UNIQUE NOT NULL," +
                    "data_nascimento DATE NOT NULL" +
                    ")";
            dbStmt.executeUpdate(createPacientesTable);
            System.out.println("Tabela 'pacientes' criada ou já existente.");

            String createExamesTable = "CREATE TABLE IF NOT EXISTS exames (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "descricao VARCHAR(255) NOT NULL," +
                    "data_exame DATE NOT NULL," +
                    "paciente_id BIGINT NOT NULL," +
                    "FOREIGN KEY (paciente_id) REFERENCES pacientes(id) ON DELETE CASCADE" +
                    ")";
            dbStmt.executeUpdate(createExamesTable);
            System.out.println("Tabela 'exames' criada ou já existente.");

            dbConnection.close();
        }
    }

    public static Connection getConnection() {
        if (connection == null) {
            throw new IllegalStateException("Conexão com o banco de dados não pôde ser estabelecida.");
        }
        return connection;
    }
}