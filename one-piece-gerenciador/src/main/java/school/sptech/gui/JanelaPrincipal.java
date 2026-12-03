package school.sptech.gui;

import school.sptech.servico.GerenciadorPiratas;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

public class JanelaPrincipal extends JFrame {

    public JanelaPrincipal() {
        super("One Piece - Gerenciador de Piratas");
        GerenciadorPiratas gerenciador = new GerenciadorPiratas();

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("SansSerif", Font.BOLD, 14));
        abas.addTab("Piratas", new PainelPiratas(gerenciador));
        abas.addTab("Akuma no Mi", new PainelAkumas(gerenciador));
        abas.addTab("Combate", new PainelCombate(gerenciador));
        abas.addTab("Histórico", new PainelHistorico());
        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() instanceof Atualizavel painel) {
                painel.atualizar();
            }
        });

        setLayout(new BorderLayout());
        add(criarFaixaDoTitulo(), BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setSize(1240, 800);
        setLocationRelativeTo(null);
    }

    private JPanel criarFaixaDoTitulo() {
        JPanel faixa = new JPanel(new BorderLayout());
        faixa.setBackground(Tema.MAR);
        faixa.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        JLabel titulo = new JLabel("ONE PIECE  •  GERENCIADOR DE PIRATAS");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.OURO);
        JLabel subtitulo = new JLabel("Cadastre o bando, distribua as Akuma no Mi e leve seu time ao combate");
        subtitulo.setForeground(Tema.PERGAMINHO);
        faixa.add(titulo, BorderLayout.CENTER);
        faixa.add(subtitulo, BorderLayout.SOUTH);
        return faixa;
    }
}
