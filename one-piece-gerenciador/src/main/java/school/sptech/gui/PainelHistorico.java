package school.sptech.gui;

import school.sptech.modelo.RegistroCombate;
import school.sptech.servico.ServicoCombate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Aba com os combates já realizados e o relato completo de cada um. */
public class PainelHistorico extends JPanel implements Atualizavel {
    private static final String[] COLUNAS = {"Data", "Seu time", "Time inimigo", "Vencedor", "Rodadas"};
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ServicoCombate servico = new ServicoCombate();
    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private final JTextArea relato = new JTextArea();
    private List<RegistroCombate> registros = new ArrayList<>();

    public PainelHistorico() {
        setLayout(new BorderLayout(10, 10));
        setBorder(Tema.margem(12));

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(Tema.secao("Histórico de combates"), BorderLayout.WEST);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton atualizar = Tema.botao("Atualizar");
        atualizar.addActionListener(e -> atualizar());
        acoes.add(atualizar);
        topo.add(acoes, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(26);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarRelato();
            }
        });
        relato.setEditable(false);
        relato.setFont(Tema.FONTE_LOG);
        relato.setLineWrap(true);
        relato.setWrapStyleWord(true);
        JScrollPane painelRelato = new JScrollPane(relato);
        painelRelato.setBorder(BorderFactory.createTitledBorder("Relato do combate"));

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabela), painelRelato);
        divisor.setResizeWeight(0.4);
        add(divisor, BorderLayout.CENTER);
        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            registros = servico.listarHistorico();
            modelo.setRowCount(0);
            for (RegistroCombate r : registros) {
                modelo.addRow(new Object[]{r.dataHora().format(DATA), r.equipeJogador(), r.equipeInimiga(),
                        r.vencedor(), r.rodadas()});
            }
            relato.setText(registros.isEmpty() ? "Nenhum combate registrado ainda." : "Selecione um combate.");
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
        }
    }

    private void mostrarRelato() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0 && linha < registros.size()) {
            relato.setText(registros.get(linha).registro());
            relato.setCaretPosition(0);
        }
    }
}
