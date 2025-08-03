package prontuario.DAO;

import java.util.List;

import prontuario.model.Paciente;

public interface IPacienteDao extends IDao<Paciente> {
    Paciente findByCpf(String cpf);
    List<Paciente> findByNome(String nome);
}
