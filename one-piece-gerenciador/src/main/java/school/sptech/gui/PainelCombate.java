package school.sptech.gui;

import school.sptech.combate.AcaoTurno;
import school.sptech.combate.Combate;
import school.sptech.combate.EscolhaAcao;
import school.sptech.combate.Equipe;
import school.sptech.combate.Lutador;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.Pirata;
import school.sptech.modelo.TipoAtaque;
import school.sptech.servico.GerenciadorPiratas;
import school.sptech.servico.ServicoCombate;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Aba de combate. Tem duas telas: montagem dos times (até 3 piratas cada) e a batalha por turnos,
 * em que o jogador escolhe o golpe e o alvo de cada pirata e a rodada é animada na tela.
 */
public class PainelCombate extends JPanel implements Atualizavel {
    private static final String MONTAGEM = "montagem";
    private static final String BATALHA = "batalha";
    private static final int PASSO_ANIMACAO_MS = 1300;

    private final GerenciadorPiratas gerenciador;
    private final ServicoCombate servico = new ServicoCombate();
    private final CardLayout cartas = new CardLayout();
    private final JPanel raiz = new JPanel(cartas);

    // montagem
    private final List<SeletorPirata> seletoresJogador = new ArrayList<>();
    private final List<SeletorPirata> seletoresInimigo = new ArrayList<>();

    // batalha
    private JPanel painelBatalha;
    private Combate combate;
    private final Map<Lutador, CartaLutador> cartasPorLutador = new HashMap<>();
    private final List<LinhaOrdem> linhas = new ArrayList<>();
    private JPanel painelOrdens;
    private JButton btnExecutar;
    private JButton btnNovoCombate;
    private JButton btnVoltar;
    private JTextArea registro;
    private JLabel lblRodada;
    private Timer animacao;

    public PainelCombate(GerenciadorPiratas gerenciador) {
        this.gerenciador = gerenciador;
        setLayout(new BorderLayout());
        raiz.add(criarMontagem(), MONTAGEM);
        add(raiz, BorderLayout.CENTER);
        atualizar();
    }

    @Override
    public void atualizar() {
        if (combate != null && !combate.terminou() && animacao != null && animacao.isRunning()) {
            return; // não mexe na tela enquanto a rodada está sendo animada
        }
        try {
            List<Pirata> todos = gerenciador.listar();
            for (SeletorPirata s : seletoresJogador) {
                s.setPiratas(todos);
            }
            for (SeletorPirata s : seletoresInimigo) {
                s.setPiratas(todos);
            }
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
        }
    }

    // ======================= montagem dos times =======================

    private JPanel criarMontagem() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(Tema.margem(14));

        JLabel instrucao = new JLabel("Monte seu time (1 a 3 piratas) e o time inimigo, depois inicie o combate.");
        instrucao.setFont(Tema.FONTE_SECAO);
        instrucao.setForeground(Tema.CASCO);
        painel.add(instrucao, BorderLayout.NORTH);

        JPanel colunas = new JPanel(new GridLayout(1, 2, 18, 0));
        colunas.add(criarColuna("Seu time", seletoresJogador));
        colunas.add(criarColuna("Time inimigo", seletoresInimigo));
        painel.add(colunas, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton sortear = Tema.botao("Sortear time inimigo");
        JButton iniciar = Tema.botao("Iniciar combate");
        sortear.addActionListener(e -> sortearInimigos());
        iniciar.addActionListener(e -> iniciarCombate());
        botoes.add(sortear);
        botoes.add(iniciar);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarColuna(String titulo, List<SeletorPirata> seletores) {
        JPanel coluna = new JPanel();
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));
        coluna.setBorder(BorderFactory.createTitledBorder(titulo));
        for (int i = 1; i <= Equipe.MAX_LUTADORES; i++) {
            SeletorPirata seletor = new SeletorPirata("Pirata " + i);
            seletores.add(seletor);
            coluna.add(seletor);
            coluna.add(Box.createVerticalStrut(8));
        }
        coluna.add(Box.createVerticalGlue());
        return coluna;
    }

    private static List<Pirata> escolhidos(List<SeletorPirata> seletores) {
        List<Pirata> lista = new ArrayList<>();
        for (SeletorPirata s : seletores) {
            if (s.getSelecionado() != null) {
                lista.add(s.getSelecionado());
            }
        }
        return lista;
    }

    private void sortearInimigos() {
        List<Pirata> meus = escolhidos(seletoresJogador);
        List<Integer> idsMeus = new ArrayList<>();
        for (Pirata p : meus) {
            idsMeus.add(p.getId());
        }
        List<Pirata> candidatos = new ArrayList<>();
        for (Pirata p : gerenciador.listar()) {
            if (!idsMeus.contains(p.getId()) && !p.getAtaques().isEmpty()) {
                candidatos.add(p);
            }
        }
        Collections.shuffle(candidatos);
        for (int i = 0; i < seletoresInimigo.size(); i++) {
            seletoresInimigo.get(i).selecionar(i < candidatos.size() ? candidatos.get(i) : null);
        }
        if (candidatos.isEmpty()) {
            Dialogos.aviso(this, "Não há outros piratas cadastrados para formar o time inimigo.", "Sem adversários");
        }
    }

    private void iniciarCombate() {
        try {
            combate = servico.iniciar(escolhidos(seletoresJogador), escolhidos(seletoresInimigo));
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
            return;
        }
        if (painelBatalha != null) {
            raiz.remove(painelBatalha);
        }
        painelBatalha = criarBatalha();
        raiz.add(painelBatalha, BATALHA);
        cartas.show(raiz, BATALHA);
        registrar("Combate iniciado: " + combate.getEquipeJogador().nomesDosLutadores()
                + "  VS  " + combate.getEquipeInimiga().nomesDosLutadores() + "\n");
        reconstruirOrdens();
    }

    // ======================= tela de batalha =======================

    private JPanel criarBatalha() {
        cartasPorLutador.clear();
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(Tema.margem(12));

        JPanel topo = new JPanel(new BorderLayout());
        lblRodada = new JLabel("Rodada 1");
        lblRodada.setFont(Tema.FONTE_TITULO.deriveFont(22f));
        lblRodada.setForeground(Tema.CASCO);
        topo.add(lblRodada, BorderLayout.WEST);
        btnVoltar = Tema.botao("Abandonar combate");
        btnVoltar.addActionListener(e -> abandonar());
        btnNovoCombate = Tema.botao("Novo combate");
        btnNovoCombate.setVisible(false);
        btnNovoCombate.addActionListener(e -> voltarParaMontagem());
        JPanel acoesTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acoesTopo.add(btnNovoCombate);
        acoesTopo.add(btnVoltar);
        topo.add(acoesTopo, BorderLayout.EAST);
        painel.add(topo, BorderLayout.NORTH);

        JPanel campo = new JPanel(new GridLayout(1, 2, 24, 0));
        campo.add(criarColunaDeCartas("Seu time", combate.getEquipeJogador(), true));
        campo.add(criarColunaDeCartas("Time inimigo", combate.getEquipeInimiga(), false));
        painel.add(campo, BorderLayout.CENTER);

        painelOrdens = new JPanel(new GridBagLayout());
        btnExecutar = Tema.botao("Executar turno");
        btnExecutar.addActionListener(e -> executarTurno());
        JPanel ordens = new JPanel(new BorderLayout(6, 6));
        ordens.setBorder(BorderFactory.createTitledBorder("Ordens do turno — escolha o golpe e o alvo de cada pirata"));
        ordens.add(painelOrdens, BorderLayout.CENTER);
        JPanel botaoExecutar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botaoExecutar.add(btnExecutar);
        ordens.add(botaoExecutar, BorderLayout.SOUTH);

        registro = new JTextArea();
        registro.setEditable(false);
        registro.setLineWrap(true);
        registro.setWrapStyleWord(true);
        registro.setFont(Tema.FONTE_LOG);
        JScrollPane rolagem = new JScrollPane(registro);
        rolagem.setBorder(BorderFactory.createTitledBorder("O que aconteceu"));

        JPanel sul = new JPanel(new GridLayout(1, 2, 12, 0));
        sul.add(ordens);
        sul.add(rolagem);
        sul.setPreferredSize(new Dimension(800, 250));
        painel.add(sul, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarColunaDeCartas(String titulo, Equipe equipe, boolean aliado) {
        JPanel coluna = new JPanel();
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));
        coluna.setBorder(BorderFactory.createTitledBorder(titulo));
        for (Lutador lutador : equipe.getLutadores()) {
            CartaLutador carta = new CartaLutador(lutador, aliado);
            cartasPorLutador.put(lutador, carta);
            coluna.add(carta);
            coluna.add(Box.createVerticalStrut(8));
        }
        coluna.add(Box.createVerticalGlue());
        return coluna;
    }

    private void reconstruirOrdens() {
        painelOrdens.removeAll();
        linhas.clear();
        int y = 0;
        for (Lutador lutador : combate.getEquipeJogador().getLutadores()) {
            LinhaOrdem linha = new LinhaOrdem(lutador);
            linhas.add(linha);
            linha.adicionarEm(painelOrdens, y++);
        }
        GridBagConstraints folga = new GridBagConstraints();
        folga.gridy = y;
        folga.weighty = 1;
        painelOrdens.add(Box.createVerticalGlue(), folga);
        lblRodada.setText("Rodada " + (combate.getRodada() + 1));
        btnExecutar.setEnabled(!combate.terminou());
        painelOrdens.revalidate();
        painelOrdens.repaint();
    }

    private void executarTurno() {
        List<EscolhaAcao> escolhas = new ArrayList<>();
        for (LinhaOrdem linha : linhas) {
            if (linha.lutador.estaVivo()) {
                escolhas.add(linha.escolha());
            }
        }
        List<AcaoTurno> acoes;
        try {
            acoes = combate.executarRodada(escolhas);
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
            return;
        }
        btnExecutar.setEnabled(false);
        for (LinhaOrdem linha : linhas) {
            linha.travar();
        }
        registrar("\n=== Rodada " + combate.getRodada() + " ===\n");
        animar(acoes);
    }

    /** Mostra uma ação por vez: quem agiu, quem foi afetado e a nova vida. */
    private void animar(List<AcaoTurno> acoes) {
        int[] indice = {0};
        animacao = new Timer(PASSO_ANIMACAO_MS, null);
        animacao.setInitialDelay(300);
        animacao.addActionListener(e -> {
            limparDestaques();
            if (indice[0] < acoes.size()) {
                mostrarAcao(acoes.get(indice[0]++));
            } else {
                animacao.stop();
                terminarRodada();
            }
        });
        animacao.start();
    }

    private void mostrarAcao(AcaoTurno acao) {
        CartaLutador cartaAutor = cartasPorLutador.get(acao.autor());
        CartaLutador cartaAlvo = cartasPorLutador.get(acao.alvo());
        cartaAutor.destacar(Tema.OURO);
        switch (acao.resultado()) {
            case DANO -> {
                cartaAlvo.destacar(Tema.VERMELHO);
                cartaAlvo.setVida(acao.vidaAlvoApos());
                if (acao.vidaAlvoApos() > 0) {
                    cartaAlvo.mostrarStatus("-" + acao.valor() + (acao.critico() ? " CRÍTICO" : ""), Tema.VERMELHO);
                }
            }
            case CURA -> {
                cartaAlvo.destacar(Tema.VERDE);
                cartaAlvo.setVida(acao.vidaAlvoApos());
                cartaAlvo.mostrarStatus("+" + acao.valor(), Tema.VERDE);
            }
            case ERROU -> {
                cartaAlvo.destacar(Tema.CINZA);
                cartaAlvo.mostrarStatus("ERROU!", Tema.CINZA);
            }
            case ESQUIVOU -> {
                cartaAlvo.destacar(Tema.CASCO);
                cartaAlvo.mostrarStatus("ESQUIVOU!", Tema.CASCO);
            }
        }
        registrar(acao.descricao() + "\n");
    }

    private void limparDestaques() {
        for (CartaLutador carta : cartasPorLutador.values()) {
            carta.limparDestaque();
        }
    }

    private void terminarRodada() {
        limparDestaques();
        for (Map.Entry<Lutador, CartaLutador> e : cartasPorLutador.entrySet()) {
            e.getValue().setVida(e.getKey().getVidaAtual());
        }
        if (combate.terminou()) {
            finalizarCombate();
        } else {
            reconstruirOrdens();
        }
    }

    private void finalizarCombate() {
        Equipe vencedora = combate.getVencedora();
        String mensagem;
        if (vencedora == null) {
            mensagem = "O combate terminou empatado (limite de rodadas).";
        } else if (vencedora == combate.getEquipeJogador()) {
            mensagem = "Vitória do seu time! Cada pirata vencedor ganhou +1 vitória.";
        } else {
            mensagem = "Derrota! O time inimigo venceu e cada vencedor ganhou +1 vitória.";
        }
        registrar("\n" + mensagem + "\n");
        try {
            servico.finalizar(combate);
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
        }
        btnExecutar.setEnabled(false);
        lblRodada.setText("Fim do combate — " + combate.getRodada() + " rodadas");
        btnNovoCombate.setVisible(true);
        btnVoltar.setText("Voltar");
        Dialogos.aviso(this, mensagem, "Fim do combate");
    }

    private void abandonar() {
        boolean terminado = combate != null && combate.terminou();
        if (terminado || Dialogos.confirmar(this, "Abandonar o combate? Ele não será registrado.", "Abandonar")) {
            voltarParaMontagem();
        }
    }

    private void voltarParaMontagem() {
        if (animacao != null) {
            animacao.stop();
        }
        combate = null;
        cartas.show(raiz, MONTAGEM);
        atualizar();
    }

    private void registrar(String texto) {
        registro.append(texto);
        registro.setCaretPosition(registro.getDocument().getLength());
    }

    // ======================= componentes internos =======================

    /** Linha das ordens: pirata + golpe + alvo. */
    private final class LinhaOrdem {
        private final Lutador lutador;
        private final JLabel nome = new JLabel();
        private final JComboBox<Ataque> cmbAtaque;
        private final JComboBox<Lutador> cmbAlvo = new JComboBox<>();

        LinhaOrdem(Lutador lutador) {
            this.lutador = lutador;
            nome.setText(lutador.getNome());
            nome.setFont(nome.getFont().deriveFont(Font.BOLD));
            cmbAtaque = new JComboBox<>(lutador.getAtaques().toArray(new Ataque[0]));
            cmbAtaque.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> lista, Object valor, int i,
                                                              boolean sel, boolean foco) {
                    Component c = super.getListCellRendererComponent(lista, valor, i, sel, foco);
                    if (valor instanceof Ataque a) {
                        setToolTipText(a.getDescricao());
                    }
                    return c;
                }
            });
            cmbAlvo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> lista, Object valor, int i,
                                                              boolean sel, boolean foco) {
                    String texto = valor instanceof Lutador l
                            ? l.getNome() + " (" + l.getVidaAtual() + "/" + l.getVidaMaxima() + ")" : "";
                    return super.getListCellRendererComponent(lista, texto, i, sel, foco);
                }
            });
            cmbAtaque.addActionListener(e -> atualizarAlvos());
            atualizarAlvos();
            if (!lutador.estaVivo()) {
                nome.setText(lutador.getNome() + " (derrotado)");
                nome.setForeground(Tema.CINZA);
                cmbAtaque.setEnabled(false);
                cmbAlvo.setEnabled(false);
            }
        }

        private void atualizarAlvos() {
            Ataque ataque = (Ataque) cmbAtaque.getSelectedItem();
            Lutador anterior = (Lutador) cmbAlvo.getSelectedItem();
            List<Lutador> opcoes = ataque != null && ataque.getTipo() == TipoAtaque.CURA
                    ? combate.getEquipeJogador().getVivos()
                    : combate.getEquipeInimiga().getVivos();
            cmbAlvo.setModel(new DefaultComboBoxModel<>(opcoes.toArray(new Lutador[0])));
            if (anterior != null && opcoes.contains(anterior)) {
                cmbAlvo.setSelectedItem(anterior);
            }
        }

        void travar() {
            cmbAtaque.setEnabled(false);
            cmbAlvo.setEnabled(false);
        }

        EscolhaAcao escolha() {
            return new EscolhaAcao(lutador, (Ataque) cmbAtaque.getSelectedItem(),
                    (Lutador) cmbAlvo.getSelectedItem());
        }

        void adicionarEm(JPanel painel, int y) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = y;
            c.insets = new Insets(4, 4, 4, 4);
            c.anchor = GridBagConstraints.WEST;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            nome.setPreferredSize(new Dimension(150, 24));
            painel.add(nome, c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            painel.add(cmbAtaque, c);
            c.gridx = 2;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            painel.add(new JLabel("→"), c);
            c.gridx = 3;
            c.weightx = 0.6;
            c.fill = GridBagConstraints.HORIZONTAL;
            painel.add(cmbAlvo, c);
        }
    }

    /** Combo de piratas com um resumo de atributos de combate embaixo. */
    private static final class SeletorPirata extends JPanel {
        private final JComboBox<Pirata> combo = new JComboBox<>();
        private final JLabel resumo = new JLabel(" ");
        private boolean atualizando = false;

        SeletorPirata(String titulo) {
            setLayout(new BorderLayout(4, 4));
            setBorder(BorderFactory.createTitledBorder(titulo));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> lista, Object valor, int i,
                                                              boolean sel, boolean foco) {
                    String texto = valor instanceof Pirata p
                            ? p.getNomePirata() + " — " + p.getFuncao().getRotulo() : "— vazio —";
                    return super.getListCellRendererComponent(lista, texto, i, sel, foco);
                }
            });
            combo.addActionListener(e -> {
                if (!atualizando) {
                    atualizarResumo();
                }
            });
            resumo.setFont(Tema.FONTE_NORMAL);
            add(combo, BorderLayout.NORTH);
            add(resumo, BorderLayout.CENTER);
        }

        void setPiratas(List<Pirata> piratas) {
            Pirata anterior = getSelecionado();
            atualizando = true;
            DefaultComboBoxModel<Pirata> modelo = new DefaultComboBoxModel<>();
            modelo.addElement(null);
            for (Pirata p : piratas) {
                modelo.addElement(p);
            }
            combo.setModel(modelo);
            if (anterior != null) {
                for (Pirata p : piratas) {
                    if (p.getId().equals(anterior.getId())) {
                        combo.setSelectedItem(p);
                    }
                }
            }
            atualizando = false;
            atualizarResumo();
        }

        Pirata getSelecionado() { return (Pirata) combo.getSelectedItem(); }

        void selecionar(Pirata pirata) {
            if (pirata == null) {
                combo.setSelectedItem(null);
                return;
            }
            for (int i = 0; i < combo.getItemCount(); i++) {
                Pirata item = combo.getItemAt(i);
                if (item != null && item.getId().equals(pirata.getId())) {
                    combo.setSelectedIndex(i);
                    return;
                }
            }
        }

        private void atualizarResumo() {
            Pirata p = getSelecionado();
            if (p == null) {
                resumo.setText(" ");
                return;
            }
            String fruta = p.getAkumaNoMi() == null ? "sem Akuma no Mi" : p.getAkumaNoMi().getNome();
            resumo.setText(String.format("<html>Vida %d  •  Ataque %.0f  •  Defesa %.0f  •  Velocidade %.0f<br>%s  •  %d ataques</html>",
                    p.calcularVidaMaxima(), p.calcularAtaque(), p.calcularDefesa(), p.calcularVelocidade(),
                    fruta, p.getAtaques().size()));
        }
    }
}
