package school.sptech.combate;

import school.sptech.modelo.Ataque;

/** Ordem dada a um lutador no início da rodada. */
public record EscolhaAcao(Lutador autor, Ataque ataque, Lutador alvo) {
}
