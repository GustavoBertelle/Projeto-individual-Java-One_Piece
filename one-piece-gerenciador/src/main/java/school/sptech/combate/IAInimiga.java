package school.sptech.combate;

import school.sptech.modelo.Ataque;
import school.sptech.modelo.TipoAtaque;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Escolhe as ações do time controlado pelo computador. */
public class IAInimiga {
    private final Random sorteio;

    public IAInimiga(Random sorteio) { this.sorteio = sorteio; }

    public EscolhaAcao escolher(Lutador autor, Equipe aliados, Equipe inimigos) {
        List<Ataque> curas = new ArrayList<>();
        List<Ataque> danos = new ArrayList<>();
        for (Ataque ataque : autor.getAtaques()) {
            (ataque.getTipo() == TipoAtaque.CURA ? curas : danos).add(ataque);
        }

        Lutador maisFerido = maisFerido(aliados.getVivos());
        double proporcao = (double) maisFerido.getVidaAtual() / maisFerido.getVidaMaxima();
        boolean querCurar = !curas.isEmpty() && (danos.isEmpty()
                || proporcao < 0.35 || (proporcao < 0.55 && sorteio.nextDouble() < 0.6));
        if (querCurar) {
            return new EscolhaAcao(autor, curas.get(sorteio.nextInt(curas.size())), maisFerido);
        }

        Ataque escolhido = escolherDano(danos);
        List<Lutador> vivos = inimigos.getVivos();
        Lutador alvo = sorteio.nextDouble() < 0.6 ? menorVida(vivos) : vivos.get(sorteio.nextInt(vivos.size()));
        return new EscolhaAcao(autor, escolhido, alvo);
    }

    /** Sorteio ponderado pelo poder esperado (poder × precisão) do golpe. */
    private Ataque escolherDano(List<Ataque> danos) {
        double total = 0;
        for (Ataque a : danos) {
            total += a.getPoderBase() * a.getPrecisao();
        }
        double ponto = sorteio.nextDouble() * total;
        for (Ataque a : danos) {
            ponto -= a.getPoderBase() * a.getPrecisao();
            if (ponto <= 0) {
                return a;
            }
        }
        return danos.get(danos.size() - 1);
    }

    private static Lutador maisFerido(List<Lutador> lutadores) {
        Lutador resultado = lutadores.get(0);
        for (Lutador l : lutadores) {
            if ((double) l.getVidaAtual() / l.getVidaMaxima()
                    < (double) resultado.getVidaAtual() / resultado.getVidaMaxima()) {
                resultado = l;
            }
        }
        return resultado;
    }

    private static Lutador menorVida(List<Lutador> lutadores) {
        Lutador resultado = lutadores.get(0);
        for (Lutador l : lutadores) {
            if (l.getVidaAtual() < resultado.getVidaAtual()) {
                resultado = l;
            }
        }
        return resultado;
    }
}
