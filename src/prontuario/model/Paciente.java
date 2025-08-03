package prontuario.model;

import java.time.LocalDate;

public class Paciente {
    private Long id;
    private String nome;
    private String cpf;
    private LocalDate dataNascimento;

    // Construtor vazio (padrão)
    public Paciente() {
    }

    // CONSTRUTOR PARA NOVO PACIENTE (SEM ID) - ESTE É O NOVO!
    public Paciente(String nome, String cpf, LocalDate dataNascimento) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    // Construtor completo (com ID) para carregar do banco de dados
    public Paciente(Long id, String nome, String cpf, LocalDate dataNascimento) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    @Override
    public String toString() {
        return nome + " (CPF: " + cpf + ")";
    }
}