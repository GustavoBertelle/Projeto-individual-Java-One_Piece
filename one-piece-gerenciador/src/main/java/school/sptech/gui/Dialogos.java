package school.sptech.gui;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class Dialogos {
    private Dialogos() { }

    public static void erro(Component pai, Throwable erro) {
        JOptionPane.showMessageDialog(pai, erro.getMessage(), "Não foi possível concluir",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void aviso(Component pai, String mensagem, String titulo) {
        JOptionPane.showMessageDialog(pai, mensagem, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem, String titulo) {
        return JOptionPane.showConfirmDialog(pai, mensagem, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
