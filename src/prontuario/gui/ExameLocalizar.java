package prontuario.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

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

import prontuario.DAO.ExameDao;
import prontuario.model.Exame;

public class ExameLocalizar extends JDialog implements ActionListener {

    private static final long serialVersionUID = 1L;
    private JTable exameTable;
    private DefaultTableModel tableModel;
    private JTextField buscarField;
    private JButton buscarButton, sairButton;
    private ExameDao exameDao;

    public ExameLocalizar(JFrame owner) {
        super(owner, "Localizar Exame", true);
        exameDao = new ExameDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        
        setSize(700, 400);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        String[] colunas = {"ID", "Paciente", "Data do Exame", "Descrição"};
        tableModel = new DefaultTableModel(colunas, 0);
        exameTable = new JTable(tableModel);
        
        buscarField = new JTextField(20);
        buscarButton = new JButton("Buscar");
        sairButton = new JButton("Sair");
        
        buscarButton.setToolTipText("Executa a busca por nome do paciente.");
        sairButton.setToolTipText("Fecha a janela.");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchPanel.add(new JLabel("Nome do Paciente:"));
        searchPanel.add(buscarField);
        searchPanel.add(buscarButton);
        searchPanel.add(sairButton);
        
        JScrollPane scrollPane = new JScrollPane(exameTable);
        
        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void setupListeners() {
        buscarButton.addActionListener(this);
        sairButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == buscarButton) {
            executarBusca();
        } else if (e.getSource() == sairButton) {
            dispose();
        }
    }
    
    private void executarBusca() {
        String nomePaciente = buscarField.getText().trim();
        if (nomePaciente.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo de busca não pode estar vazio.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.setRowCount(0); 
        
        List<Exame> resultados = exameDao.findByPacienteNome(nomePaciente);

        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum exame encontrado para este paciente.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (Exame ex : resultados) {
                tableModel.addRow(new Object[]{
                    ex.getId(),
                    ex.getPaciente().getNome(),
                    ex.getDataExame(),
                    ex.getDescricao()
                });
            }
        }
    }
}