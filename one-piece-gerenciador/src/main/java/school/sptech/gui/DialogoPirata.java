package school.sptech.gui;

import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.Capitao;
import school.sptech.modelo.Combatente;
import school.sptech.modelo.Funcao;
import school.sptech.modelo.Medico;
import school.sptech.modelo.Navegador;
import school.sptech.modelo.Pirata;
import school.sptech.servico.GerenciadorPiratas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Formulário de cadastro/edição de pirata (função, Akuma no Mi e até 4 ataques). */
public class DialogoPirata extends JDialog {
    private final GerenciadorPiratas gerenciador;
    private final Pirata editando;
    private boolean salvou = false;

    private final JComboBox<Funcao> cmbFuncao = new JComboBox<>(Funcao.values());
    private final JTextField txtNome = new JTextField(22);
    private final JTextField txtNomePirata = new JTextField(22);
    private final JTextField txtTripulacao = new JTextField(22);
    private final JSpinner spnVitorias = new JSpinner(new SpinnerNumberModel(0, 0, 100_000, 1));
    private final JTextField txtRecompensa = new JTextField("0", 22);
    private final JLabel lblAtributo1 = new JLabel();
    private final JLabel lblAtributo2 = new JLabel();
    private final JTextField txtAtributo1 = new JTextField("0", 22);
    private final JTextField txtAtributo2 = new JTextField("0", 22);
    private final JComboBox<AkumaNoMi> cmbAkuma = new JComboBox<>();
    private final JPanel listaAtaques = new JPanel();
    private final JLabel lblContagem = new JLabel();
    private final Map<JCheckBox, Ataque> caixas = new LinkedHashMap<>();
    private boolean carregando = false;

    public DialogoPirata(Frame dono, GerenciadorPiratas gerenciador, Pirata editando) {
        super(dono, editando == null ? "Novo pirata" : "Editar pirata", true);
        this.gerenciador = gerenciador;
        this.editando = editando;

        montarAkumas();
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(Tema.margem(12));
        add(criarFormulario(), BorderLayout.NORTH);
        add(criarAtaques(), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);

        cmbFuncao.addActionListener(e -> {
            atualizarRotulos();
            recarregarAtaques();
        });
        cmbAkuma.addActionListener(e -> recarregarAtaques());

        if (editando != null) {
            preencher(editando);
        } else {
            atualizarRotulos();
            recarregarAtaques();
        }
        pack();
        setMinimumSize(new Dimension(560, getHeight()));
        setLocationRelativeTo(dono);
    }

    public boolean salvou() { return salvou; }

    // ---------- montagem da tela ----------

    private void montarAkumas() {
        DefaultComboBoxModel<AkumaNoMi> modelo = new DefaultComboBoxModel<>();
        modelo.addElement(null);
        List<AkumaNoMi> livres = gerenciador.listarAkumasLivres();
        for (AkumaNoMi a : livres) {
            modelo.addElement(a);
        }
        if (editando != null && editando.getAkumaNoMi() != null) {
            modelo.addElement(editando.getAkumaNoMi());
        }
        cmbAkuma.setModel(modelo);
        cmbAkuma.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean selecionado, boolean foco) {
                String texto = valor == null ? "— Nenhuma —" : valor.toString();
                return super.getListCellRendererComponent(lista, texto, indice, selecionado, foco);
            }
        });
    }

    private JPanel criarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        int y = 0;
        linha(form, y++, "Função no bando:", cmbFuncao);
        linha(form, y++, "Nome:", txtNome);
        linha(form, y++, "Nome de pirata:", txtNomePirata);
        linha(form, y++, "Tripulação:", txtTripulacao);
        linha(form, y++, "Vitórias:", spnVitorias);
        linha(form, y++, "Recompensa base (R$):", txtRecompensa);
        linha(form, y++, lblAtributo1, txtAtributo1);
        linha(form, y++, lblAtributo2, txtAtributo2);
        linha(form, y++, "Akuma no Mi:", cmbAkuma);
        return form;
    }

    private void linha(JPanel painel, int y, String rotulo, Component campo) {
        linha(painel, y, new JLabel(rotulo), campo);
    }

    private void linha(JPanel painel, int y, JLabel rotulo, Component campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.insets = new Insets(3, 3, 3, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        painel.add(rotulo, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        painel.add(campo, c);
    }

    private JPanel criarAtaques() {
        listaAtaques.setLayout(new BoxLayout(listaAtaques, BoxLayout.Y_AXIS));
        JScrollPane rolagem = new JScrollPane(listaAtaques);
        rolagem.setPreferredSize(new Dimension(520, 190));
        JPanel painel = new JPanel(new BorderLayout(4, 4));
        JPanel titulo = new JPanel(new BorderLayout());
        titulo.add(Tema.secao("Ataques (escolha de 1 a " + Pirata.MAX_ATAQUES + ")"), BorderLayout.WEST);
        titulo.add(lblContagem, BorderLayout.EAST);
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarBotoes() {
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton salvar = Tema.botao("Salvar");
        JButton cancelar = Tema.botao("Cancelar");
        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        botoes.add(cancelar);
        botoes.add(salvar);
        getRootPane().setDefaultButton(salvar);
        return botoes;
    }

    // ---------- comportamento ----------

    private void atualizarRotulos() {
        Funcao funcao = (Funcao) cmbFuncao.getSelectedItem();
        lblAtributo1.setText(funcao.getRotuloAtributo1() + ":");
        lblAtributo2.setText(funcao.getRotuloAtributo2() + ":");
    }

    private void preencher(Pirata p) {
        carregando = true;
        cmbFuncao.setSelectedItem(p.getFuncao());
        cmbFuncao.setEnabled(false);
        txtNome.setText(p.getNome());
        txtNomePirata.setText(p.getNomePirata());
        txtTripulacao.setText(p.getTripulacao());
        spnVitorias.setValue(p.getVitorias());
        txtRecompensa.setText(Formato.decimal(p.getRecompensaBase()));
        if (p instanceof Capitao c) {
            txtAtributo1.setText(String.valueOf(c.getQtdTripulantes()));
            txtAtributo2.setText(String.valueOf(c.getIlhasConquistadas()));
        } else if (p instanceof Combatente c) {
            txtAtributo1.setText(String.valueOf(c.getForca()));
            txtAtributo2.setText(String.valueOf(c.getTecnicas()));
        } else if (p instanceof Navegador n) {
            txtAtributo1.setText(String.valueOf(n.getRotasDescobertas()));
            txtAtributo2.setText(String.valueOf(n.getClimasDominados()));
        } else if (p instanceof Medico m) {
            txtAtributo1.setText(String.valueOf(m.getCurasRealizadas()));
            txtAtributo2.setText(String.valueOf(m.getDoencasTratadas()));
        }
        AkumaNoMi atual = p.getAkumaNoMi();
        if (atual != null) {
            for (int i = 0; i < cmbAkuma.getItemCount(); i++) {
                AkumaNoMi item = cmbAkuma.getItemAt(i);
                if (item != null && item.getId().equals(atual.getId())) {
                    cmbAkuma.setSelectedIndex(i);
                }
            }
        }
        carregando = false;
        atualizarRotulos();
        Set<Integer> ids = new HashSet<>();
        for (Ataque a : p.getAtaques()) {
            ids.add(a.getId());
        }
        reconstruirAtaques(ids);
    }

    private void recarregarAtaques() {
        if (carregando) {
            return;
        }
        reconstruirAtaques(idsMarcados());
    }

    private Set<Integer> idsMarcados() {
        Set<Integer> ids = new HashSet<>();
        for (Map.Entry<JCheckBox, Ataque> e : caixas.entrySet()) {
            if (e.getKey().isSelected()) {
                ids.add(e.getValue().getId());
            }
        }
        return ids;
    }

    /** Mostra só os golpes que a função e a Akuma no Mi atuais permitem. */
    private void reconstruirAtaques(Set<Integer> marcados) {
        listaAtaques.removeAll();
        caixas.clear();
        Funcao funcao = (Funcao) cmbFuncao.getSelectedItem();
        AkumaNoMi akuma = (AkumaNoMi) cmbAkuma.getSelectedItem();
        for (Ataque ataque : gerenciador.listarAtaquesDisponiveis(funcao, akuma)) {
            JCheckBox caixa = new JCheckBox(ataque.toString());
            caixa.setToolTipText(ataque.getDescricao());
            caixa.setSelected(marcados.contains(ataque.getId()));
            caixa.addItemListener(e -> aoMarcar(caixa));
            caixas.put(caixa, ataque);
            listaAtaques.add(caixa);
        }
        listaAtaques.add(Box.createVerticalGlue());
        atualizarContagem(null);
        listaAtaques.revalidate();
        listaAtaques.repaint();
    }

    private void aoMarcar(JCheckBox caixa) {
        if (caixa.isSelected() && idsMarcados().size() > Pirata.MAX_ATAQUES) {
            caixa.setSelected(false);
            atualizarContagem("Limite de " + Pirata.MAX_ATAQUES + " ataques atingido.");
            return;
        }
        atualizarContagem(null);
    }

    private void atualizarContagem(String aviso) {
        int total = idsMarcados().size();
        lblContagem.setText(aviso != null ? aviso : total + " / " + Pirata.MAX_ATAQUES + " escolhidos");
        lblContagem.setForeground(aviso != null ? Tema.VERMELHO : Tema.CASCO);
    }

    private List<Ataque> ataquesSelecionados() {
        List<Ataque> lista = new ArrayList<>();
        for (Map.Entry<JCheckBox, Ataque> e : caixas.entrySet()) {
            if (e.getKey().isSelected()) {
                lista.add(e.getValue());
            }
        }
        return lista;
    }

    private void salvar() {
        try {
            Funcao funcao = (Funcao) cmbFuncao.getSelectedItem();
            String nome = txtNome.getText();
            String nomePirata = txtNomePirata.getText();
            String tripulacao = txtTripulacao.getText();
            int vitorias = (Integer) spnVitorias.getValue();
            double recompensa = Formato.lerDecimal(txtRecompensa.getText(), "Recompensa base");
            String a1 = txtAtributo1.getText();
            String a2 = txtAtributo2.getText();
            String r1 = funcao.getRotuloAtributo1();
            String r2 = funcao.getRotuloAtributo2();

            Pirata pirata = switch (funcao) {
                case CAPITAO -> new Capitao(nome, nomePirata, tripulacao, vitorias, recompensa,
                        Formato.lerInteiro(a1, r1), Formato.lerInteiro(a2, r2));
                case COMBATENTE -> new Combatente(nome, nomePirata, tripulacao, vitorias, recompensa,
                        Formato.lerDecimal(a1, r1), Formato.lerInteiro(a2, r2));
                case NAVEGADOR -> new Navegador(nome, nomePirata, tripulacao, vitorias, recompensa,
                        Formato.lerInteiro(a1, r1), Formato.lerInteiro(a2, r2));
                case MEDICO -> new Medico(nome, nomePirata, tripulacao, vitorias, recompensa,
                        Formato.lerInteiro(a1, r1), Formato.lerInteiro(a2, r2));
            };
            pirata.setAkumaNoMi((AkumaNoMi) cmbAkuma.getSelectedItem());
            pirata.definirAtaques(ataquesSelecionados());

            if (editando == null) {
                gerenciador.cadastrar(pirata);
            } else {
                pirata.setId(editando.getId());
                gerenciador.atualizar(pirata);
            }
            salvou = true;
            dispose();
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
        }
    }
}
