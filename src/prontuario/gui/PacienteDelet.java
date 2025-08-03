package prontuario.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import prontuario.DAO.PacienteDao;
import prontuario.model.Paciente;
import prontuario.util.ValidacaoUtil;

public class PacienteDelet extends JDialog implements ActionListener {

    private JTable pacienteTable;
    private DefaultTableModel tableModel;
    private JButton deletarButton, sairButton;
    private PacienteDao pacienteDao;

    public PacienteDelet(JFrame owner) throws SQLException {
        super(owner, "Excluir Paciente", true);
        pacienteDao = new PacienteDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        carregarPacientesNaTabela();
        
        setSize(700, 400);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        String[] colunas = {"ID", "Nome", "CPF", "Data de Nascimento"};
        tableModel = new DefaultTableModel(colunas, 0);
        pacienteTable = new JTable(tableModel);
        
        deletarButton = new JButton("Deletar");
        sairButton = new JButton("Sair");
        
        deletarButton.setToolTipText("Exclui o paciente selecionado.");
        sairButton.setToolTipText("Fecha a janela.");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JScrollPane scrollPane = new JScrollPane(pacienteTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(deletarButton);
        buttonPanel.add(sairButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        deletarButton.addActionListener(this);
        sairButton.addActionListener(this);
    }

    private void carregarPacientesNaTabela() {
        tableModel.setRowCount(0); 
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
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == deletarButton) {
            deletarPaciente();
        } else if (e.getSource() == sairButton) {
            dispose();
        }
    }
    
    private void deletarPaciente() {
        int linhaSelecionada = pacienteTable.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um paciente para deletar.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long id = (Long) tableModel.getValueAt(linhaSelecionada, 0);
        String nome = (String) tableModel.getValueAt(linhaSelecionada, 1);
        
        int confirmacao = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o paciente " + nome + "?", "Confirmar Exclusão", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                pacienteDao.delete(id);
                JOptionPane.showMessageDialog(this, "Paciente excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarPacientesNaTabela();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao deletar paciente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
