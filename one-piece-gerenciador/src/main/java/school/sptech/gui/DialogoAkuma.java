package school.sptech.gui;

import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.TipoAkuma;
import school.sptech.servico.GerenciadorPiratas;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Cadastro de uma nova Akuma no Mi. */
public class DialogoAkuma extends JDialog {
    private final GerenciadorPiratas gerenciador;
    private boolean salvou = false;

    private final JTextField txtNome = new JTextField(24);
    private final JComboBox<TipoAkuma> cmbTipo = new JComboBox<>(TipoAkuma.values());
    private final JLabel lblEfeito = new JLabel();
    private final JSpinner spnBonus = new JSpinner(new SpinnerNumberModel(20, 0, 100, 1));
    private final JTextField txtDescricao = new JTextField(24);

    public DialogoAkuma(Frame dono, GerenciadorPiratas gerenciador) {
        super(dono, "Nova Akuma no Mi", true);
        this.gerenciador = gerenciador;
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(Tema.margem(12));

        JPanel form = new JPanel(new GridBagLayout());
        linha(form, 0, "Nome:", txtNome);
        linha(form, 1, "Tipo:", cmbTipo);
        linha(form, 2, "Efeito no combate:", lblEfeito);
        linha(form, 3, "Bônus de poder (0 a 100):", spnBonus);
        linha(form, 4, "Descrição:", txtDescricao);
        add(form, BorderLayout.CENTER);

        cmbTipo.addActionListener(e -> lblEfeito.setText(((TipoAkuma) cmbTipo.getSelectedItem()).getEfeito()));
        lblEfeito.setText(((TipoAkuma) cmbTipo.getSelectedItem()).getEfeito());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton salvar = Tema.botao("Salvar");
        JButton cancelar = Tema.botao("Cancelar");
        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        botoes.add(cancelar);
        botoes.add(salvar);
        add(botoes, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(salvar);

        pack();
        setLocationRelativeTo(dono);
    }

    public boolean salvou() { return salvou; }

    private void linha(JPanel painel, int y, String rotulo, java.awt.Component campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.insets = new Insets(3, 3, 3, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        painel.add(new JLabel(rotulo), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        painel.add(campo, c);
    }

    private void salvar() {
        try {
            AkumaNoMi akuma = new AkumaNoMi(txtNome.getText(), (TipoAkuma) cmbTipo.getSelectedItem(),
                    txtDescricao.getText(), (Integer) spnBonus.getValue());
            gerenciador.cadastrarAkuma(akuma);
            salvou = true;
            dispose();
        } catch (RuntimeException e) {
            Dialogos.erro(this, e);
        }
    }
}
