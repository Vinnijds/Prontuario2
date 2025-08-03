package prontuario.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import prontuario.DAO.ExameDao;
import prontuario.DAO.PacienteDao;
import prontuario.model.Exame;
import prontuario.model.Paciente;

public class ResumoDialog extends JDialog implements ActionListener {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel pacientesTableModel;
    private JTable pacientesTable;
    private JPanel pacientesPanel;
    
    private DefaultTableModel examesTableModel;
    private JTable examesTable;
    private JPanel examesPanel;
    
    private PacienteDao pacienteDao;
    private ExameDao exameDao;
    private JSplitPane splitPane;

    private JButton sairButton;

    public ResumoDialog(JFrame owner) {
        super(owner, "Resumo de Pacientes e Exames", true);
        setSize(800, 600);
        setLocationRelativeTo(owner);

        pacienteDao = new PacienteDao();
        exameDao = new ExameDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        
        carregarPacientes();
    }
    
    private void setupComponents() {
        String[] colunasPacientes = {"ID", "Nome do Paciente", "CPF"};
        pacientesTableModel = new DefaultTableModel(colunasPacientes, 0);
        pacientesTable = new JTable(pacientesTableModel);
        
        String[] colunasExames = {"ID Exame", "Data", "Descrição"};
        examesTableModel = new DefaultTableModel(colunasExames, 0);
        examesTable = new JTable(examesTableModel);

        sairButton = new JButton("Sair");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Resumo Geral de Pacientes e Exames", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        add(titulo, BorderLayout.NORTH);

        pacientesPanel = new JPanel(new BorderLayout());
        pacientesPanel.add(new JLabel("Lista de Pacientes", SwingConstants.CENTER), BorderLayout.NORTH);
        pacientesPanel.add(new JScrollPane(pacientesTable), BorderLayout.CENTER);

        examesPanel = new JPanel(new BorderLayout());
        examesPanel.add(new JLabel("Exames do Paciente Selecionado", SwingConstants.CENTER), BorderLayout.NORTH);
        examesPanel.add(new JScrollPane(examesTable), BorderLayout.CENTER);

        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pacientesPanel, examesPanel);
        splitPane.setDividerLocation(300);
        
        add(splitPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(sairButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupListeners() {
        pacientesTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && pacientesTable.getSelectedRow() != -1) {
                    carregarExamesDoPacienteSelecionado();
                }
            }
        });

        sairButton.addActionListener(this);
    }

    private void carregarPacientes() {
        pacientesTableModel.setRowCount(0);
        List<Paciente> pacientes = pacienteDao.findAll();
        for (Paciente paciente : pacientes) {
            pacientesTableModel.addRow(new Object[]{
                paciente.getId(),
                paciente.getNome(),
                paciente.getCpf()
            });
        }
    }
    
    private void carregarExamesDoPacienteSelecionado() {
        examesTableModel.setRowCount(0);
        int selectedRow = pacientesTable.getSelectedRow();
        if (selectedRow != -1) {
            Long pacienteId = (Long) pacientesTableModel.getValueAt(selectedRow, 0);
            List<Exame> exames = exameDao.findByPacienteId(pacienteId);
            for (Exame exame : exames) {
                examesTableModel.addRow(new Object[]{
                    exame.getId(),
                    exame.getDataExame(),
                    exame.getDescricao()
                });
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == sairButton) {
            dispose(); 
        }
    }
}