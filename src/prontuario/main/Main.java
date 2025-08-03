package prontuario.main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import prontuario.db.DatabaseConnection; // Verifique se essa linha existe
import prontuario.gui.TelaPrincipal;

public class Main {
    public static void main(String[] args) {
        
        try {
            Class.forName(DatabaseConnection.class.getName());
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar a classe de conexão com o banco de dados.");
            e.printStackTrace();
        }
        
        
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            
        }
        
        
        SwingUtilities.invokeLater(() -> {
            TelaPrincipal telaPrincipal = new TelaPrincipal();
            telaPrincipal.setVisible(true);
        });
    }
}
