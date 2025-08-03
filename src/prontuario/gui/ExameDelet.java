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

import prontuario.DAO.ExameDao;
import prontuario.model.Exame;
import prontuario.util.ValidacaoUtil;

public class ExameDelet extends JDialog implements ActionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTable exameTable;
    private DefaultTableModel tableModel;
    private JButton deletarButton, sairButton;
    private ExameDao exameDao;

    public ExameDelet(JFrame owner) throws SQLException {
        super(owner, "Excluir Exame", true);
        exameDao = new ExameDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        carregarExamesNaTabela();
        
        setSize(700, 400);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        String[] colunas = {"ID", "Paciente", "Data do Exame", "Descrição"};
        tableModel = new DefaultTableModel(colunas, 0);
        exameTable = new JTable(tableModel);
        
        deletarButton = new JButton("Deletar");
        sairButton = new JButton("Sair");
        
        deletarButton.setToolTipText("Exclui o exame selecionado.");
        sairButton.setToolTipText("Fecha a janela.");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JScrollPane scrollPane = new JScrollPane(exameTable);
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
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == deletarButton) {
            deletarExame();
        } else if (e.getSource() == sairButton) {
            dispose();
        }
    }
    
    private void deletarExame() {
        int linhaSelecionada = exameTable.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um exame para deletar.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long id = (Long) tableModel.getValueAt(linhaSelecionada, 0);
        String descricao = (String) tableModel.getValueAt(linhaSelecionada, 3);
        
        int confirmacao = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o exame: " + descricao + "?", "Confirmar Exclusão", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                exameDao.delete(id);
                JOptionPane.showMessageDialog(this, "Exame excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarExamesNaTabela();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao deletar exame: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
