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
import javax.swing.JTextArea;
import javax.swing.JTextField;

import prontuario.DAO.ExameDao;
import prontuario.DAO.PacienteDao;
import prontuario.model.Exame;
import prontuario.model.Paciente;
import prontuario.util.ValidacaoUtil;

public class ExameCadastro extends JDialog implements ActionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JComboBox<Paciente> pacienteComboBox;
    private JTextField dataExameField;
    private JTextArea descricaoArea;
    private JButton salvarButton, limparButton, sairButton;
    private ExameDao exameDao;
    private PacienteDao pacienteDao;

    public ExameCadastro(JFrame owner) throws SQLException {
        super(owner, "Novo Exame", true);
        
        exameDao = new ExameDao();
        pacienteDao = new PacienteDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        carregarPacientesNoComboBox();
        
        setSize(450, 350);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        pacienteComboBox = new JComboBox<>();
        dataExameField = new JTextField(20);
        descricaoArea = new JTextArea(5, 20);
        descricaoArea.setLineWrap(true);
        descricaoArea.setWrapStyleWord(true);
        
        salvarButton = new JButton("Salvar");
        limparButton = new JButton("Limpar");
        sairButton = new JButton("Sair");
        
        salvarButton.setToolTipText("Salva o novo exame no banco de dados.");
        limparButton.setToolTipText("Limpa todos os campos.");
        sairButton.setToolTipText("Fecha a janela sem salvar.");
    }
    
    private void setupLayout() {
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.add(new JLabel("Paciente:"));
        formPanel.add(pacienteComboBox);
        formPanel.add(new JLabel("Data do Exame (DD/MM/AAAA):"));
        formPanel.add(dataExameField);
        formPanel.add(new JLabel("Descrição:"));
        formPanel.add(new JScrollPane(descricaoArea));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(salvarButton);
        buttonPanel.add(limparButton);
        buttonPanel.add(sairButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupListeners() {
        salvarButton.addActionListener(this);
        limparButton.addActionListener(this);
        sairButton.addActionListener(this);
    }
    
    private void carregarPacientesNoComboBox() {
        List<Paciente> pacientes = pacienteDao.findAll();
        for (Paciente p : pacientes) {
            pacienteComboBox.addItem(p);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == salvarButton) {
            salvarExame();
        } else if (e.getSource() == limparButton) {
            limparCampos();
        } else if (e.getSource() == sairButton) {
            dispose();
        }
    }
    
    private void salvarExame() {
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
            
            Exame novoExame = new Exame();
            novoExame.setDescricao(descricao);
            novoExame.setDataExame(dataExame);
            novoExame.setPaciente(paciente);
            
            exameDao.create(novoExame);
            JOptionPane.showMessageDialog(this, "Exame cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar exame: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        dataExameField.setText("");
        descricaoArea.setText("");
        if (pacienteComboBox.getItemCount() > 0) {
            pacienteComboBox.setSelectedIndex(0);
        }
    }
}
