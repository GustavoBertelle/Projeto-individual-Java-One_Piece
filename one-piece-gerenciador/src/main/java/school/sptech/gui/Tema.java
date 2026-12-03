package school.sptech.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

/** Cores e fontes do programa (mar, madeira e ouro). */
public final class Tema {
    public static final Color MAR = new Color(0x0B1D33);
    public static final Color CASCO = new Color(0x12304F);
    public static final Color OURO = new Color(0xF2B705);
    public static final Color PERGAMINHO = new Color(0xF7F0DC);
    public static final Color PAPEL = new Color(0xFFFBEF);
    public static final Color VERMELHO = new Color(0xC0392B);
    public static final Color VERDE = new Color(0x2E8B57);
    public static final Color CINZA = new Color(0x8A8A8A);

    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 26);
    public static final Font FONTE_SECAO = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONTE_LOG = new Font("Monospaced", Font.PLAIN, 13);

    private Tema() { }

    public static void aplicar() {
        UIManager.put("control", PERGAMINHO);
        UIManager.put("nimbusBase", CASCO);
        UIManager.put("nimbusBlueGrey", new Color(0x4A6785));
        UIManager.put("nimbusLightBackground", PAPEL);
        UIManager.put("nimbusSelectionBackground", CASCO);
        UIManager.put("nimbusFocus", OURO);
        UIManager.put("text", new Color(0x1A1A1A));
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignorada) {
            // continua com o visual padrão
        }
    }

    public static JLabel secao(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FONTE_SECAO);
        label.setForeground(CASCO);
        return label;
    }

    public static JButton botao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("SansSerif", Font.BOLD, 13));
        return botao;
    }

    public static Border margem(int tamanho) {
        return BorderFactory.createEmptyBorder(tamanho, tamanho, tamanho, tamanho);
    }
}
