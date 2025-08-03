package prontuario.gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

public class TelaPrincipal extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JMenuBar menuBar;
    private JMenu menuPacientes, menuExames, menuResumo, menuSair; // NOVO: menuResumo
    private JMenuItem novoPaciente, editarPaciente, localizarPaciente, excluirPaciente;
    private JMenuItem novoExame, editarExame, localizarExame, excluirExame;
    private JMenuItem resumo, sair; // NOVO: JMenuItem resumo

    public TelaPrincipal() {
        setTitle("Sistema de Gerenciamento de Pacientes e Exames");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setupComponents();
        setupLayout();
        setupListeners();
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                confirmarSaida();
            }
        });
    }
    
    private void setupComponents() {
        menuBar = new JMenuBar();
        
        menuPacientes = new JMenu("Pacientes");
        novoPaciente = new JMenuItem("Novo");
        editarPaciente = new JMenuItem("Editar");
        localizarPaciente = new JMenuItem("Localizar");
        excluirPaciente = new JMenuItem("Excluir");
        
        menuPacientes.add(novoPaciente);
        menuPacientes.add(editarPaciente);
        menuPacientes.add(localizarPaciente);
        menuPacientes.add(excluirPaciente);
        
        menuExames = new JMenu("Exames");
        novoExame = new JMenuItem("Novo");
        editarExame = new JMenuItem("Editar");
        localizarExame = new JMenuItem("Localizar");
        excluirExame = new JMenuItem("Excluir");
        
        menuExames.add(novoExame);
        menuExames.add(editarExame);
        menuExames.add(localizarExame);
        menuExames.add(excluirExame);
        
        // NOVO: Menu Resumo
        menuResumo = new JMenu("Resumo");
        resumo = new JMenuItem("Ver Resumo");
        menuResumo.add(resumo);

        menuSair = new JMenu("Sair");
        sair = new JMenuItem("Sair");
        menuSair.add(sair);
        
        menuBar.add(menuPacientes);
        menuBar.add(menuExames);
        menuBar.add(menuResumo); // Adiciona o novo menu
        menuBar.add(menuSair);
        
        setJMenuBar(menuBar);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Bem-vindo ao Sistema de Prontuário", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(welcomeLabel, BorderLayout.CENTER);
    }
    
    private void setupListeners() {
        novoPaciente.addActionListener(this);
        editarPaciente.addActionListener(this);
        localizarPaciente.addActionListener(this);
        excluirPaciente.addActionListener(this);

        novoExame.addActionListener(this);
        editarExame.addActionListener(this);
        localizarExame.addActionListener(this);
        excluirExame.addActionListener(this);
        
        resumo.addActionListener(this); // NOVO: Listener para o botão de resumo
        sair.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        try {
            if (source == novoPaciente) {
                new PacienteCadastro(this).setVisible(true);
            } else if (source == editarPaciente) {
                new PacienteEdicao(this).setVisible(true);
            } else if (source == localizarPaciente) {
                new PacienteLocalizar(this).setVisible(true);
            } else if (source == excluirPaciente) {
                new PacienteDelet(this).setVisible(true);
            } else if (source == novoExame) {
                new ExameCadastro(this).setVisible(true);
            } else if (source == editarExame) {
                new ExameEdicao(this).setVisible(true);
            } else if (source == localizarExame) {
                new ExameLocalizar(this).setVisible(true);
            } else if (source == excluirExame) {
                new ExameDelet(this).setVisible(true);
            } else if (source == resumo) { // NOVO: Lógica para abrir a janela de resumo
                new ResumoDialog(null).setVisible(true);
            } else if (source == sair) {
                confirmarSaida();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ocorreu um erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void confirmarSaida() {
        int opcao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja sair?", "Sair", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}