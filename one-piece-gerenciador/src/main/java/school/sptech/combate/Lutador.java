package school.sptech.combate;

import school.sptech.modelo.Ataque;
import school.sptech.modelo.Pirata;

import java.util.List;

/** Pirata dentro de um combate: guarda a vida atual sem alterar o cadastro. */
public class Lutador {
    private final Pirata pirata;
    private final int vidaMaxima;
    private int vidaAtual;

    public Lutador(Pirata pirata) {
        this.pirata = pirata;
        this.vidaMaxima = pirata.calcularVidaMaxima();
        this.vidaAtual = vidaMaxima;
    }

    public Pirata getPirata() { return pirata; }
    public String getNome() { return pirata.getNomePirata(); }
    public List<Ataque> getAtaques() { return pirata.getAtaques(); }
    public int getVidaMaxima() { return vidaMaxima; }
    public int getVidaAtual() { return vidaAtual; }
    public boolean estaVivo() { return vidaAtual > 0; }

    /** Tira vida (sem passar de zero) e devolve quanto realmente foi tirado. */
    public int receberDano(int dano) {
        int real = Math.min(Math.max(dano, 0), vidaAtual);
        vidaAtual -= real;
        return real;
    }

    /** Recupera vida (sem passar do máximo) e devolve quanto realmente foi curado. */
    public int curar(int valor) {
        int real = Math.min(Math.max(valor, 0), vidaMaxima - vidaAtual);
        vidaAtual += real;
        return real;
    }

    @Override
    public String toString() { return getNome(); }
}
