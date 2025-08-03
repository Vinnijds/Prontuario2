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
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import prontuario.DAO.ExameDao;
import prontuario.DAO.PacienteDao;
import prontuario.model.Exame;
import prontuario.model.Paciente;
import prontuario.util.ValidacaoUtil;

public class ExameEdicao extends JDialog implements ActionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTable exameTable;
    private DefaultTableModel tableModel;
    private JComboBox<Paciente> pacienteComboBox;
    private JTextField dataExameField;
    private JTextArea descricaoArea;
    private JButton atualizarButton, sairButton;
    private ExameDao exameDao;
    private PacienteDao pacienteDao;
    private Long exameSelecionadoId;

    public ExameEdicao(JFrame owner) throws SQLException {
        super(owner, "Editar Exame", true);
        exameDao = new ExameDao();
        pacienteDao = new PacienteDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        carregarExamesNaTabela();
        carregarPacientesNoComboBox();
        
        setSize(800, 600);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        String[] colunas = {"ID", "Paciente", "Data do Exame", "Descrição"};
        tableModel = new DefaultTableModel(colunas, 0);
        exameTable = new JTable(tableModel);
        
        pacienteComboBox = new JComboBox<>();
        dataExameField = new JTextField(20);
        descricaoArea = new JTextArea(5, 20);
        descricaoArea.setLineWrap(true);
        descricaoArea.setWrapStyleWord(true);
        
        atualizarButton = new JButton("Atualizar");
        sairButton = new JButton("Sair");
        
        atualizarButton.setToolTipText("Atualiza os dados do exame selecionado.");
        sairButton.setToolTipText("Fecha a janela sem salvar.");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JScrollPane scrollPane = new JScrollPane(exameTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Editar Dados do Exame"));
        formPanel.add(new JLabel("Paciente:"));
        formPanel.add(pacienteComboBox);
        formPanel.add(new JLabel("Data do Exame (DD/MM/AAAA):"));
        formPanel.add(dataExameField);
        formPanel.add(new JLabel("Descrição:"));
        formPanel.add(new JScrollPane(descricaoArea));
        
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
        exameTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && exameTable.getSelectedRow() != -1) {
                preencherCamposComDadosDaTabela();
            }
        });
    }

    private void carregarExamesNaTabela() {
        tableModel.setRowCount(0); 
        List<Exame> exames = exameDao.findAll();
        for (Exame ex : exames) {
            tableModel.addRow(new Object[]{
                ex.getId(),
                ex.getPaciente().getNome(),
                ValidacaoUtil.formatarData(ex.getDataExame()),
                ex.getDescricao()
            });
        }
    }
    
    private void carregarPacientesNoComboBox() {
        List<Paciente> pacientes = pacienteDao.findAll();
        for (Paciente p : pacientes) {
            pacienteComboBox.addItem(p);
        }
    }

    private void preencherCamposComDadosDaTabela() {
        int linhaSelecionada = exameTable.getSelectedRow();
        if (linhaSelecionada >= 0) {
            exameSelecionadoId = (Long) tableModel.getValueAt(linhaSelecionada, 0);
            
            // O paciente deve ser selecionado no JComboBox com base no nome
            String nomePaciente = (String) tableModel.getValueAt(linhaSelecionada, 1);
            for (int i = 0; i < pacienteComboBox.getItemCount(); i++) {
                if (pacienteComboBox.getItemAt(i).getNome().equals(nomePaciente)) {
                    pacienteComboBox.setSelectedIndex(i);
                    break;
                }
            }

            dataExameField.setText((String) tableModel.getValueAt(linhaSelecionada, 2));
            descricaoArea.setText((String) tableModel.getValueAt(linhaSelecionada, 3));
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == atualizarButton) {
            atualizarExame();
        } else if (e.getSource() == sairButton) {
            dispose();
        }
    }
    
    private void atualizarExame() {
        if (exameSelecionadoId == null) {
            JOptionPane.showMessageDialog(this, "Selecione um exame para editar.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (pacienteComboBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Selecione um paciente.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String dataStr = dataExameField.getText();
        String descricao = descricaoArea.getText();
        
        if (!ValidacaoUtil.validarData(dataStr) || descricao.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Dados inválidos. Verifique a data e a descrição.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            LocalDate dataExame = LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Paciente paciente = (Paciente) pacienteComboBox.getSelectedItem();
            
            Exame exame = new Exame();
            exame.setId(exameSelecionadoId);
            exame.setDescricao(descricao);
            exame.setDataExame(dataExame);
            exame.setPaciente(paciente);
            
            exameDao.update(exame);
            
            JOptionPane.showMessageDialog(this, "Exame atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarExamesNaTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar exame: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
