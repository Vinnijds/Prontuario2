package prontuario.model;

import java.time.LocalDate;

public class Exame {
    private Long id;
    private Paciente paciente;
    private LocalDate dataExame;
    private String descricao;

    public Exame() {
    }

    public Exame(Paciente paciente, LocalDate dataExame, String descricao) {
        this.paciente = paciente;
        this.dataExame = dataExame;
        this.descricao = descricao;
    }

    public Exame(Long id, Paciente paciente, LocalDate dataExame, String descricao) {
        this.id = id;
        this.paciente = paciente;
        this.dataExame = dataExame;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Long getPacienteId() {
        return paciente != null ? paciente.getId() : null;
    }

    public LocalDate getDataExame() {
        return dataExame;
    }

    public void setDataExame(LocalDate dataExame) {
        this.dataExame = dataExame;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return "Exame ID: " + id + " - Data: " + dataExame;
    }
}