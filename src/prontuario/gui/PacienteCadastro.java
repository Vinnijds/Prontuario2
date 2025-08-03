package prontuario.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import prontuario.DAO.PacienteDao;
import prontuario.model.Paciente;
import prontuario.util.ValidacaoUtil;

public class PacienteCadastro extends JDialog implements ActionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField nomeField, cpfField, dataNascimentoField;
    private JButton salvarButton, limparButton, sairButton;
    private PacienteDao pacienteDao;

    public PacienteCadastro(JFrame owner) throws SQLException {
        super(owner, "Novo Paciente", true);
        pacienteDao = new PacienteDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        
        setSize(400, 300);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        nomeField = new JTextField(20);
        cpfField = new JFormattedTextField(); // Use JFormattedTextField para CPF
        dataNascimentoField = new JFormattedTextField(); // Use JFormattedTextField para Data

        salvarButton = new JButton("Salvar");
        limparButton = new JButton("Limpar");
        sairButton = new JButton("Sair");
        
        // Adicionar tooltips
        salvarButton.setToolTipText("Salva o novo paciente no banco de dados.");
        limparButton.setToolTipText("Limpa todos os campos do formulário.");
        sairButton.setToolTipText("Fecha a janela sem salvar.");
    }
    
    private void setupLayout() {
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.add(new JLabel("Nome:"));
        formPanel.add(nomeField);
        formPanel.add(new JLabel("CPF (somente números):"));
        formPanel.add(cpfField);
        formPanel.add(new JLabel("Data de Nascimento (DD/MM/AAAA):"));
        formPanel.add(dataNascimentoField);
        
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

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == salvarButton) {
            salvarPaciente();
        } else if (e.getSource() == limparButton) {
            limparCampos();
        } else if (e.getSource() == sairButton) {
            dispose();
        }
    }
    
    private void salvarPaciente() {
        String nome = nomeField.getText();
        String cpf = cpfField.getText();
        String dataStr = dataNascimentoField.getText();
        
      /*  if (!ValidacaoUtil.validarNome(nome) || !ValidacaoUtil.validarCPF(cpf) || !ValidacaoUtil.validarData(dataStr)) {
            JOptionPane.showMessageDialog(this, "Dados inválidos. Verifique os campos.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
            
        }
        */

        if (pacienteDao.findByCpf(cpf) != null) {
            JOptionPane.showMessageDialog(this, "CPF já cadastrado.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            LocalDate dataNascimento = LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Paciente novoPaciente = new Paciente(nome, cpf, dataNascimento);
            pacienteDao.create(novoPaciente);
            JOptionPane.showMessageDialog(this, "Paciente cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar paciente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        nomeField.setText("");
        cpfField.setText("");
        dataNascimentoField.setText("");
    }
}
