package school.sptech.gui;

import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Pirata;
import school.sptech.servico.GerenciadorPiratas;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.HashMap;
import java.util.Map;

/** Aba com a lista de Akuma no Mi e seus donos. */
public class PainelAkumas extends JPanel implements Atualizavel {
    private static final String[] COLUNAS = {"Akuma no Mi", "Tipo", "Efeito do tipo", "Bônus de poder",
            "Usuário", "Descrição"};

    private final GerenciadorPiratas gerenciador;
    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    public PainelAkumas(GerenciadorPiratas gerenciador) {
        this.gerenciador = gerenciador;
        setLayout(new BorderLayout(10, 10));
        setBorder(Tema.margem(12));

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(Tema.secao("Frutas do Diabo cadastradas"), BorderLayout.WEST);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton nova = Tema.botao("Nova Akuma no Mi");
        nova.addActionListener(e -> {
            DialogoAkuma dialogo = new DialogoAkuma((Frame) SwingUtilities.getWindowAncestor(this), gerenciador);
            dialogo.setVisible(true);
            if (dialogo.salvou()) {
                atualizar();
            }
        });
        acoes.add(nova);
        topo.add(acoes, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        tabela.setRowHeight(26);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(260);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(300);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JLabel dica = new JLabel("Cada fruta só pode ter um usuário. Logia esquiva, Zoan tem mais vida e Paramecia causa mais dano.");
        dica.setForeground(Tema.CASCO);
        add(dica, BorderLayout.SOUTH);
        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            Map<Integer, String> donos = new HashMap<>();
            for (Pirata p : gerenciador.listar()) {
                if (p.getAkumaNoMi() != null) {
                    donos.put(p.getAkumaNoMi().getId(), p.getNomePirata());
                }
            }
            modelo.setRowCount(0);
            for (AkumaNoMi a : gerenciador.listarAkumas()) {
                modelo.addRow(new Object[]{a.getNome(), a.getTipo().getRotulo(), a.getTipo().getEfeito(),
                        "+" + a.getBonusPoder(), donos.getOrDefault(a.getId(), "— livre —"), a.getDescricao()});
            }
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
        }
    }
}
