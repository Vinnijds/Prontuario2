package prontuario.DAO;

import java.util.List;

import prontuario.model.Exame;

public interface IExameDao extends IDao<Exame> {
    List<Exame> findByPacienteId(Long pacienteId);
    List<Exame> findByPacienteNome(String nome);
}
