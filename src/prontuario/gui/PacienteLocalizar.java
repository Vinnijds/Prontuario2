package prontuario.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import prontuario.DAO.PacienteDao;
import prontuario.model.Paciente;
import prontuario.util.ValidacaoUtil;

public class PacienteLocalizar extends JDialog implements ActionListener {

    private JTable pacienteTable;
    private DefaultTableModel tableModel;
    private JTextField buscarField;
    private JButton buscarButton, sairButton;
    private JRadioButton porNomeRadio, porCpfRadio;
    private ButtonGroup buscaGroup;
    private PacienteDao pacienteDao;

    public PacienteLocalizar(JFrame owner) {
        super(owner, "Localizar Paciente", true);
        pacienteDao = new PacienteDao();
        
        setupComponents();
        setupLayout();
        setupListeners();
        
        setSize(700, 400);
        setLocationRelativeTo(owner);
    }

    private void setupComponents() {
        String[] colunas = {"ID", "Nome", "CPF", "Data de Nascimento"};
        tableModel = new DefaultTableModel(colunas, 0);
        pacienteTable = new JTable(tableModel);
        
        buscarField = new JTextField(20);
        buscarButton = new JButton("Buscar");
        sairButton = new JButton("Sair");
        
        porNomeRadio = new JRadioButton("Por Nome");
        porCpfRadio = new JRadioButton("Por CPF");
        porNomeRadio.setSelected(true); // Padrão
        
        buscaGroup = new ButtonGroup();
        buscaGroup.add(porNomeRadio);
        buscaGroup.add(porCpfRadio);
        
        buscarButton.setToolTipText("Executa a busca com base no modo selecionado.");
        sairButton.setToolTipText("Fecha a janela.");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchPanel.add(new JLabel("Buscar:"));
        searchPanel.add(porNomeRadio);
        searchPanel.add(porCpfRadio);
        searchPanel.add(buscarField);
        searchPanel.add(buscarButton);
        searchPanel.add(sairButton);
        
        JScrollPane scrollPane = new JScrollPane(pacienteTable);
        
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
        String termo = buscarField.getText().trim();
        if (termo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo de busca não pode estar vazio.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.setRowCount(0); // Limpa a tabela
        
        try {
            List<Paciente> resultados;
            if (porNomeRadio.isSelected()) {
                resultados = pacienteDao.findByNome(termo);
            } else { // porCpfRadio is selected
                Paciente paciente = pacienteDao.findByCpf(termo);
                resultados = (paciente != null) ? List.of(paciente) : List.of();
            }
            
            if (resultados.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum paciente encontrado.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                for (Paciente p : resultados) {
                    tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getNome(),
                        p.getCpf(),
                        ValidacaoUtil.formatarData(p.getDataNascimento())
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na busca: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
