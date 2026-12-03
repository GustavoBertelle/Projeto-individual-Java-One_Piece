package school.sptech.gui;

import school.sptech.combate.Lutador;
import school.sptech.modelo.AkumaNoMi;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Cartão de um pirata na tela de combate: nome, função, barra de vida e último efeito. */
public class CartaLutador extends JPanel {
    private final Lutador lutador;
    private final BarraVida barra;
    private final JLabel lblStatus = new JLabel(" ");
    private final JLabel lblNome = new JLabel();

    public CartaLutador(Lutador lutador, boolean aliado) {
        this.lutador = lutador;
        setLayout(new BorderLayout(4, 4));
        setBackground(Tema.PAPEL);
        setBorder(bordaBase());

        lblNome.setText(lutador.getNome());
        lblNome.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblNome.setForeground(aliado ? Tema.CASCO : Tema.VERMELHO);

        AkumaNoMi akuma = lutador.getPirata().getAkumaNoMi();
        JLabel lblInfo = new JLabel(lutador.getPirata().getFuncao().getRotulo()
                + (akuma == null ? "" : "  •  " + akuma.getNome() + " (" + akuma.getTipo().getRotulo() + ")"));
        lblInfo.setFont(Tema.FONTE_NORMAL);

        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(lblNome, BorderLayout.NORTH);
        textos.add(lblInfo, BorderLayout.CENTER);

        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblStatus.setHorizontalAlignment(JLabel.RIGHT);

        barra = new BarraVida(lutador.getVidaMaxima());
        add(textos, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.EAST);
        add(barra, BorderLayout.SOUTH);
        setVida(lutador.getVidaAtual());
        setPreferredSize(new Dimension(380, 92));
        setMinimumSize(new Dimension(300, 92));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
    }

    public Lutador getLutador() { return lutador; }

    public void setVida(int vida) {
        barra.setVida(vida);
        boolean caido = vida <= 0;
        setBackground(caido ? new Color(0xDDDDDD) : Tema.PAPEL);
        if (caido) {
            lblStatus.setText("DERROTADO");
            lblStatus.setForeground(Tema.CINZA);
        }
    }

    public void mostrarStatus(String texto, Color cor) {
        lblStatus.setText(texto);
        lblStatus.setForeground(cor);
    }

    public void limparDestaque() {
        setBorder(bordaBase());
        if (barra.vida > 0) {
            lblStatus.setText(" ");
        }
    }

    /** Destaca o cartão com uma borda grossa colorida (quem agiu / quem foi afetado). */
    public void destacar(Color cor) {
        setBorder(BorderFactory.createLineBorder(cor, 4));
    }

    private Border bordaBase() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.CASCO, 1),
                BorderFactory.createEmptyBorder(3, 3, 3, 3));
    }

    /** Barra de vida desenhada à mão (verde, amarela ou vermelha conforme a vida restante). */
    private static final class BarraVida extends JComponent {
        private final int maximo;
        private int vida;

        BarraVida(int maximo) {
            this.maximo = maximo;
            setPreferredSize(new Dimension(100, 24));
        }

        void setVida(int vida) {
            this.vida = Math.max(0, Math.min(vida, maximo));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            g2.setColor(new Color(0xD0C9B4));
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            double proporcao = maximo == 0 ? 0 : (double) vida / maximo;
            Color cor = proporcao > 0.5 ? Tema.VERDE : proporcao > 0.25 ? new Color(0xE0A800) : Tema.VERMELHO;
            g2.setColor(cor);
            g2.fillRoundRect(0, 0, (int) Math.round(w * proporcao), h, 10, 10);
            g2.setColor(Tema.CASCO);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w, h, 10, 10);

            String texto = vida + " / " + maximo;
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(texto)) / 2;
            int y = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.setColor(Color.WHITE);
            g2.drawString(texto, x + 1, y + 1);
            g2.setColor(Color.BLACK);
            g2.drawString(texto, x, y);
            g2.dispose();
        }
    }
}
