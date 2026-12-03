package school.sptech.combate;

import school.sptech.modelo.Ataque;

/** O que realmente aconteceu quando uma ordem foi executada (usado para animar a tela). */
public record AcaoTurno(int rodada, Lutador autor, Lutador alvo, Ataque ataque,
                        TipoResultado resultado, int valor, boolean critico,
                        int vidaAlvoApos, String descricao) {
}
