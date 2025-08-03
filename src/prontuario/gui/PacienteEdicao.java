package prontuario.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import prontuario.DAO.PacienteDao;
import prontuario.model.Paciente;
import prontuario.util.ValidacaoUtil;

public class PacienteEdicao extends JDialog implements ActionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTable pacienteTable;
    private DefaultTableModel tableModel;
    private JTextField nomeField, cpfField, dataNascimentoField;
    private JButton atualizarButton, sairButton;
    private PacienteDao pacienteDao;
    private Long pacienteSelecionadoId;

    public PacienteEdicao(JFrame owner) throws SQLException {
    	
        super(owner, "Editar Paciente", true);
        
        pacienteDao = new PacienteDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        carregarPacientesNaTabela();
        
        setSize(700, 500);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        // Tabela de Pacientes
        String[] colunas = {"ID", "Nome", "CPF", "Data de Nascimento"};
        tableModel = new DefaultTableModel(colunas, 0);
        pacienteTable = new JTable(tableModel);
        
        // Campos de Edição
        nomeField = new JTextField(20);
        cpfField = new JTextField(20);
        dataNascimentoField = new JTextField(20);

        // Botões
        atualizarButton = new JButton("Atualizar");
        sairButton = new JButton("Sair");
        
        // Adicionar tooltips
        atualizarButton.setToolTipText("Atualiza os dados do paciente selecionado.");
        sairButton.setToolTipText("Fecha a janela sem salvar.");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Painel de Tabela
        JScrollPane scrollPane = new JScrollPane(pacienteTable);
        add(scrollPane, BorderLayout.CENTER);

        // Painel de Formulário de Edição
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Editar Dados do Paciente"));
        formPanel.add(new JLabel("Nome:"));
        formPanel.add(nomeField);
        formPanel.add(new JLabel("CPF:"));
        formPanel.add(cpfField);
        formPanel.add(new JLabel("Data de Nascimento (DD/MM/AAAA):"));
        formPanel.add(dataNascimentoField);

        // Painel de Botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(atualizarButton);
        buttonPanel.add(sairButton);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(southPanel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        atualizarButton.addActionListener(this);
        sairButton.addActionListener(this);
        pacienteTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && pacienteTable.getSelectedRow() != -1) {
                preencherCamposComDadosDaTabela();
            }
        });
    }

    private void carregarPacientesNaTabela() {
        tableModel.setRowCount(0); // Limpa a tabela
        List<Paciente> pacientes = pacienteDao.findAll();
        for (Paciente p : pacientes) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getNome(),
                p.getCpf(),
                ValidacaoUtil.formatarData(p.getDataNascimento())
            });
        }
    }

    private void preencherCamposComDadosDaTabela() {
        int linhaSelecionada = pacienteTable.getSelectedRow();
        if (linhaSelecionada >= 0) {
            pacienteSelecionadoId = (Long) tableModel.getValueAt(linhaSelecionada, 0);
            nomeField.setText((String) tableModel.getValueAt(linhaSelecionada, 1));
            cpfField.setText((String) tableModel.getValueAt(linhaSelecionada, 2));
            dataNascimentoField.setText((String) tableModel.getValueAt(linhaSelecionada, 3));
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == atualizarButton) {
            atualizarPaciente();
        } else if (e.getSource() == sairButton) {
            dispose();
        }
    }
    
    private void atualizarPaciente() {
        if (pacienteSelecionadoId == null) {
            JOptionPane.showMessageDialog(this, "Selecione um paciente para editar.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String nome = nomeField.getText();
        String cpf = cpfField.getText();
        String dataStr = dataNascimentoField.getText();
       /* 
        if (!ValidacaoUtil.validarNome(nome) || !ValidacaoUtil.validarCPF(cpf) || !ValidacaoUtil.validarData(dataStr)) {
            JOptionPane.showMessageDialog(this, "Dados inválidos. Verifique os campos.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        } */
        
        try {
            LocalDate dataNascimento = LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Paciente paciente = new Paciente(nome, cpf, dataNascimento);
            paciente.setId(pacienteSelecionadoId);
            pacienteDao.update(paciente);
            
            JOptionPane.showMessageDialog(this, "Paciente atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarPacientesNaTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar paciente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
