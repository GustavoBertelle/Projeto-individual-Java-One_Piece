package school.sptech.combate;

import school.sptech.exceptions.EquipeInvalidaException;
import school.sptech.modelo.Pirata;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Equipe {
    public static final int MAX_LUTADORES = 3;

    private final String nome;
    private final List<Lutador> lutadores = new ArrayList<>();

    public Equipe(String nome, List<Pirata> piratas) {
        this.nome = nome;
        if (piratas == null || piratas.isEmpty()) {
            throw new EquipeInvalidaException(nome + ": escolha pelo menos 1 pirata.");
        }
        if (piratas.size() > MAX_LUTADORES) {
            throw new EquipeInvalidaException(nome + ": o time pode ter no máximo " + MAX_LUTADORES + " piratas.");
        }
        Set<Integer> ids = new HashSet<>();
        for (Pirata pirata : piratas) {
            if (!ids.add(pirata.getId())) {
                throw new EquipeInvalidaException(nome + ": " + pirata.getNomePirata() + " foi escolhido duas vezes.");
            }
            if (pirata.getAtaques().isEmpty()) {
                throw new EquipeInvalidaException(pirata.getNomePirata()
                        + " não tem ataques. Edite o pirata e escolha de 1 a 4 golpes.");
            }
            lutadores.add(new Lutador(pirata));
        }
    }

    public String getNome() { return nome; }
    public List<Lutador> getLutadores() { return new ArrayList<>(lutadores); }

    public List<Lutador> getVivos() {
        List<Lutador> vivos = new ArrayList<>();
        for (Lutador lutador : lutadores) {
            if (lutador.estaVivo()) {
                vivos.add(lutador);
            }
        }
        return vivos;
    }

    public boolean estaDerrotada() { return getVivos().isEmpty(); }

    public boolean contem(Lutador lutador) { return lutadores.contains(lutador); }

    public String nomesDosLutadores() {
        StringBuilder sb = new StringBuilder();
        for (Lutador lutador : lutadores) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(lutador.getNome());
        }
        return sb.toString();
    }
}
