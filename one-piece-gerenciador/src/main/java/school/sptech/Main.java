package school.sptech;

import school.sptech.dao.CargaInicial;
import school.sptech.dao.ConexaoBanco;
import school.sptech.exceptions.BancoDadosException;
import school.sptech.gui.JanelaPrincipal;
import school.sptech.gui.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.Locale;

public class Main {
    public static void main(String[] awrgs) {
        Locale.setDefault(Locale.of("pt", "BR"));
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            try {
                ConexaoBanco.inicializar();
                CargaInicial.executarSePrimeiraVez();
            } catch (BancoDadosException e) {
                JOptionPane.showMessageDialog(null,
                        e.getMessage() + "\n\nConfira o arquivo db.properties (usuário, senha e tipo do banco).",
                        "Erro ao conectar no banco de dados", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new JanelaPrincipal().setVisible(true);
        });
    }
}
