package school.sptech.gui;

import school.sptech.exceptions.PirataNaoEncontradoException;
import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.Capitao;
import school.sptech.modelo.Combatente;
import school.sptech.modelo.Medico;
import school.sptech.modelo.Navegador;
import school.sptech.modelo.Pirata;
import school.sptech.servico.GerenciadorPiratas;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;

/** Aba de cadastro: tabela de piratas, busca, detalhes e resumo do bando. */
public class PainelPiratas extends JPanel implements Atualizavel {
    private static final String[] COLUNAS = {"Nome de pirata", "Nome", "Função", "Tripulação",
            "Akuma no Mi", "Poder", "Recompensa"};

    private final GerenciadorPiratas gerenciador;
    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private final JTextField campoBusca = new JTextField(20);
    private final JTextArea detalhes = new JTextArea();
    private final JLabel resumo = new JLabel(" ");
    private List<Pirata> exibidos = new ArrayList<>();

    public PainelPiratas(GerenciadorPiratas gerenciador) {
        this.gerenciador = gerenciador;
        setLayout(new BorderLayout(10, 10));
        setBorder(Tema.margem(12));

        add(criarTopo(), BorderLayout.NORTH);
        add(criarCentro(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
        atualizar();
    }

    private JPanel criarTopo() {
        JPanel topo = new JPanel(new BorderLayout());
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        busca.add(Tema.secao("Buscar por nome de pirata:"));
        busca.add(campoBusca);
        JButton buscar = Tema.botao("Buscar");
        JButton limpar = Tema.botao("Limpar");
        busca.add(buscar);
        busca.add(limpar);
        buscar.addActionListener(e -> carregar(campoBusca.getText()));
        campoBusca.addActionListener(e -> carregar(campoBusca.getText()));
        limpar.addActionListener(e -> {
            campoBusca.setText("");
            carregar("");
        });

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton novo = Tema.botao("Novo pirata");
        JButton editar = Tema.botao("Editar");
        JButton remover = Tema.botao("Remover");
        acoes.add(novo);
        acoes.add(editar);
        acoes.add(remover);
        novo.addActionListener(e -> abrirFormulario(null));
        editar.addActionListener(e -> {
            Pirata p = selecionado();
            if (p != null) {
                abrirFormulario(p);
            }
        });
        remover.addActionListener(e -> remover());

        topo.add(busca, BorderLayout.WEST);
        topo.add(acoes, BorderLayout.EAST);
        return topo;
    }

    private JSplitPane criarCentro() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(26);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalhes(null);
            }
        });
        int[] larguras = {150, 130, 95, 150, 175, 60, 130};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        detalhes.setEditable(false);
        detalhes.setLineWrap(true);
        detalhes.setWrapStyleWord(true);
        detalhes.setFont(Tema.FONTE_NORMAL);
        detalhes.setMargin(new java.awt.Insets(8, 10, 8, 10));
        JScrollPane painelDetalhes = new JScrollPane(detalhes);
        painelDetalhes.setBorder(BorderFactory.createTitledBorder("Ficha do pirata"));

        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tabela), painelDetalhes);
        divisor.setResizeWeight(0.72);
        divisor.setDividerLocation(870);
        return divisor;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        resumo.setFont(Tema.FONTE_SECAO);
        resumo.setForeground(Tema.CASCO);
        rodape.add(resumo, BorderLayout.WEST);
        return rodape;
    }

    @Override
    public void atualizar() {
        carregar(campoBusca.getText());
    }

    private void carregar(String filtro) {
        try {
            String termo = filtro == null ? "" : filtro.trim().toLowerCase();
            exibidos = new ArrayList<>();
            modelo.setRowCount(0);
            for (Pirata p : gerenciador.listar()) {
                if (termo.isEmpty() || p.getNomePirata().toLowerCase().contains(termo)
                        || p.getNome().toLowerCase().contains(termo)) {
                    exibidos.add(p);
                    AkumaNoMi akuma = p.getAkumaNoMi();
                    modelo.addRow(new Object[]{p.getNomePirata(), p.getNome(), p.getFuncao().getRotulo(),
                            p.getTripulacao(), akuma == null ? "—" : akuma.getNome(),
                            Formato.decimal(p.calcularPoderTotal()), Formato.moeda(p.calcularRecompensa())});
                }
            }
            atualizarResumo();
            mostrarDetalhes(null);
            if (termo.length() > 0 && exibidos.isEmpty()) {
                detalhes.setText("Nenhum pirata encontrado para \"" + filtro.trim() + "\".");
            }
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
        }
    }

    private void atualizarResumo() {
        Pirata maisProcurado = gerenciador.buscarMaisProcurado();
        resumo.setText(String.format("Piratas: %d   |   Recompensa total: %s   |   Média de poder: %s   |   Mais procurado: %s",
                gerenciador.listar().size(), Formato.moeda(gerenciador.calcularRecompensaTotal()),
                Formato.decimal(gerenciador.calcularMediaPoder()),
                maisProcurado == null ? "—" : maisProcurado.getNomePirata()));
    }

    private Pirata selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= exibidos.size()) {
            Dialogos.aviso(this, "Selecione um pirata na tabela.", "Nenhum pirata selecionado");
            return null;
        }
        return exibidos.get(linha);
    }

    private void mostrarDetalhes(Pirata p) {
        int linha = tabela.getSelectedRow();
        if (p == null && linha >= 0 && linha < exibidos.size()) {
            p = exibidos.get(linha);
        }
        if (p == null) {
            detalhes.setText("Selecione um pirata para ver a ficha completa.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(p.getNomePirata()).append("\n").append(p.getNome()).append("\n\n");
        sb.append("Função: ").append(p.getFuncao().getRotulo()).append("\n");
        sb.append("Tripulação: ").append(p.getTripulacao()).append("\n");
        sb.append("Vitórias: ").append(p.getVitorias()).append("\n");
        sb.append(atributosEspecificos(p)).append("\n");
        AkumaNoMi akuma = p.getAkumaNoMi();
        if (akuma == null) {
            sb.append("Akuma no Mi: nenhuma\n");
        } else {
            sb.append("Akuma no Mi: ").append(akuma.getNome()).append(" (").append(akuma.getTipo().getRotulo())
                    .append(")\n  ").append(akuma.getTipo().getEfeito())
                    .append("\n  Bônus de poder: +").append(akuma.getBonusPoder()).append("\n");
        }
        sb.append(String.format("%nCombate: vida %d | ataque %.0f | defesa %.0f | velocidade %.0f%n",
                p.calcularVidaMaxima(), p.calcularAtaque(), p.calcularDefesa(), p.calcularVelocidade()));
        sb.append("\nAtaques (").append(p.getAtaques().size()).append("/4):\n");
        for (Ataque a : p.getAtaques()) {
            sb.append(" • ").append(a).append("\n     ").append(a.getDescricao()).append("\n");
        }
        detalhes.setText(sb.toString());
        detalhes.setCaretPosition(0);
    }

    private String atributosEspecificos(Pirata p) {
        if (p instanceof Capitao c) {
            return "Tripulantes: " + c.getQtdTripulantes() + " | Ilhas conquistadas: " + c.getIlhasConquistadas() + "\n";
        } else if (p instanceof Combatente c) {
            return "Força: " + c.getForca() + " | Técnicas: " + c.getTecnicas() + "\n";
        } else if (p instanceof Navegador n) {
            return "Rotas descobertas: " + n.getRotasDescobertas() + " | Climas dominados: " + n.getClimasDominados() + "\n";
        } else if (p instanceof Medico m) {
            return "Curas realizadas: " + m.getCurasRealizadas() + " | Doenças tratadas: " + m.getDoencasTratadas() + "\n";
        }
        return "";
    }

    private void abrirFormulario(Pirata editando) {
        Frame dono = (Frame) SwingUtilities.getWindowAncestor(this);
        DialogoPirata dialogo = new DialogoPirata(dono, gerenciador, editando);
        dialogo.setVisible(true);
        if (dialogo.salvou()) {
            atualizar();
        }
    }

    private void remover() {
        Pirata p = selecionado();
        if (p == null) {
            return;
        }
        if (Dialogos.confirmar(this, "Remover " + p.getNomePirata() + " do bando?", "Remover pirata")) {
            try {
                gerenciador.remover(p.getNomePirata());
                atualizar();
            } catch (PirataNaoEncontradoException e) {
                Dialogos.erro(this, e);
                atualizar();
            } catch (RuntimeException e) {
                Dialogos.erro(this, e);
            }
        }
    }
}
