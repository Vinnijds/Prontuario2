package prontuario.DAO;

import prontuario.db.DatabaseConnection;
import prontuario.model.Exame;
import prontuario.model.Paciente;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ExameDao {
    
    private Connection connection;
    private PacienteDao pacienteDao;

    public ExameDao() {
        this.connection = DatabaseConnection.getConnection();
        this.pacienteDao = new PacienteDao();
    }

    public void create(Exame exame) {
        String sql = "INSERT INTO exames (paciente_id, data_exame, descricao) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, exame.getPacienteId());
            stmt.setDate(2, Date.valueOf(exame.getDataExame()));
            stmt.setString(3, exame.getDescricao());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    exame.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Exame findById(Long id) {
        String sql = "SELECT * FROM exames WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Long pacienteId = rs.getLong("paciente_id");
                    Paciente paciente = pacienteDao.findById(pacienteId);
                    return new Exame(
                        rs.getLong("id"),
                        paciente,
                        rs.getDate("data_exame").toLocalDate(),
                        rs.getString("descricao")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Exame> findAll() {
        List<Exame> exames = new ArrayList<>();
        String sql = "SELECT * FROM exames";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Long pacienteId = rs.getLong("paciente_id");
                Paciente paciente = pacienteDao.findById(pacienteId);
                exames.add(new Exame(
                    rs.getLong("id"),
                    paciente,
                    rs.getDate("data_exame").toLocalDate(),
                    rs.getString("descricao")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exames;
    }

    public List<Exame> findByPacienteId(Long pacienteId) {
        List<Exame> exames = new ArrayList<>();
        String sql = "SELECT * FROM exames WHERE paciente_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, pacienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Paciente paciente = pacienteDao.findById(rs.getLong("paciente_id"));
                    exames.add(new Exame(
                        rs.getLong("id"),
                        paciente,
                        rs.getDate("data_exame").toLocalDate(),
                        rs.getString("descricao")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exames;
    }
    
    // MÉTODO NOVO para buscar por nome de paciente
    public List<Exame> findByPacienteNome(String nome) {
        List<Exame> exames = new ArrayList<>();
        String sql = "SELECT e.*, p.nome FROM exames e JOIN pacientes p ON e.paciente_id = p.id WHERE p.nome LIKE ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + nome + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Long pacienteId = rs.getLong("paciente_id");
                    Paciente paciente = pacienteDao.findById(pacienteId);
                    exames.add(new Exame(
                        rs.getLong("id"),
                        paciente,
                        rs.getDate("data_exame").toLocalDate(),
                        rs.getString("descricao")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exames;
    }

    public void update(Exame exame) {
        String sql = "UPDATE exames SET paciente_id = ?, data_exame = ?, descricao = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, exame.getPacienteId());
            stmt.setDate(2, Date.valueOf(exame.getDataExame()));
            stmt.setString(3, exame.getDescricao());
            stmt.setLong(4, exame.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM exames WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}