package school.sptech.combate;

import school.sptech.exceptions.EquipeInvalidaException;
import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.TipoAkuma;
import school.sptech.modelo.TipoAtaque;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Combate por turnos entre duas equipes. A cada rodada o jogador escolhe a ação de cada
 * pirata vivo; o computador escolhe as do time inimigo; todas as ações são executadas
 * em ordem de velocidade.
 */
public class Combate {
    private static final double CHANCE_CRITICO = 0.10;
    private static final int LIMITE_RODADAS = 100;

    private final Equipe jogador;
    private final Equipe inimiga;
    private final Random sorteio;
    private final IAInimiga ia;
    private final StringBuilder registro = new StringBuilder();
    private int rodada = 0;

    public Combate(Equipe jogador, Equipe inimiga) {
        this(jogador, inimiga, new Random());
    }

    public Combate(Equipe jogador, Equipe inimiga, Random sorteio) {
        for (Lutador a : jogador.getLutadores()) {
            for (Lutador b : inimiga.getLutadores()) {
                if (a.getPirata().getId().equals(b.getPirata().getId())) {
                    throw new EquipeInvalidaException(a.getNome() + " não pode lutar contra si mesmo.");
                }
            }
        }
        this.jogador = jogador;
        this.inimiga = inimiga;
        this.sorteio = sorteio;
        this.ia = new IAInimiga(sorteio);
    }

    public Equipe getEquipeJogador() { return jogador; }
    public Equipe getEquipeInimiga() { return inimiga; }
    public int getRodada() { return rodada; }
    public String getRegistro() { return registro.toString(); }

    public boolean terminou() {
        return jogador.estaDerrotada() || inimiga.estaDerrotada() || rodada >= LIMITE_RODADAS;
    }

    /** Equipe vencedora, ou null se o combate ainda não acabou (ou se houve empate por limite de rodadas). */
    public Equipe getVencedora() {
        if (jogador.estaDerrotada()) {
            return inimiga;
        }
        if (inimiga.estaDerrotada()) {
            return jogador;
        }
        return null;
    }

    /**
     * Executa uma rodada completa.
     *
     * @param escolhasJogador uma escolha para cada pirata vivo do time do jogador
     * @return as ações na ordem em que aconteceram
     */
    public List<AcaoTurno> executarRodada(List<EscolhaAcao> escolhasJogador) {
        if (terminou()) {
            throw new EquipeInvalidaException("O combate já terminou.");
        }
        validarEscolhas(escolhasJogador);

        List<EscolhaAcao> todas = new ArrayList<>(escolhasJogador);
        for (Lutador lutador : inimiga.getVivos()) {
            todas.add(ia.escolher(lutador, inimiga, jogador));
        }
        // mais rápido age primeiro; empate decidido no sorteio
        List<EscolhaAcao> ordem = new ArrayList<>(todas);
        java.util.Collections.shuffle(ordem, sorteio);
        ordem.sort(Comparator.comparingDouble(
                (EscolhaAcao e) -> e.autor().getPirata().calcularVelocidade()).reversed());

        rodada++;
        registro.append("=== Rodada ").append(rodada).append(" ===\n");
        List<AcaoTurno> acoes = new ArrayList<>();
        for (EscolhaAcao escolha : ordem) {
            if (!escolha.autor().estaVivo()) {
                continue;
            }
            AcaoTurno acao = resolver(escolha);
            if (acao != null) {
                acoes.add(acao);
                registro.append(acao.descricao()).append('\n');
            }
        }
        if (terminou()) {
            Equipe vencedora = getVencedora();
            registro.append(vencedora == null ? "Empate por limite de rodadas."
                    : "Vitória de " + vencedora.getNome() + "!").append('\n');
        }
        return acoes;
    }

    private void validarEscolhas(List<EscolhaAcao> escolhas) {
        if (escolhas == null) {
            throw new EquipeInvalidaException("Faltam as ordens do seu time.");
        }
        List<Lutador> vivos = jogador.getVivos();
        if (escolhas.size() != vivos.size()) {
            throw new EquipeInvalidaException("Escolha uma ação para cada pirata vivo do seu time.");
        }
        List<Lutador> jaEscolheram = new ArrayList<>();
        for (EscolhaAcao escolha : escolhas) {
            Lutador autor = escolha.autor();
            if (!vivos.contains(autor) || jaEscolheram.contains(autor)) {
                throw new EquipeInvalidaException("Ordem inválida para " + autor.getNome() + ".");
            }
            jaEscolheram.add(autor);
            if (escolha.ataque() == null || !autor.getAtaques().contains(escolha.ataque())) {
                throw new EquipeInvalidaException(autor.getNome() + " não conhece esse golpe.");
            }
            if (escolha.alvo() == null) {
                throw new EquipeInvalidaException("Escolha o alvo de " + autor.getNome() + ".");
            }
        }
    }

    private AcaoTurno resolver(EscolhaAcao escolha) {
        Lutador autor = escolha.autor();
        Ataque ataque = escolha.ataque();
        boolean cura = ataque.getTipo() == TipoAtaque.CURA;
        Equipe equipeAutor = jogador.contem(autor) ? jogador : inimiga;
        Equipe equipeAlvo = cura ? equipeAutor : (equipeAutor == jogador ? inimiga : jogador);

        // se o alvo já caiu, escolhe outro vivo do lado correto
        Lutador alvo = escolha.alvo();
        if (!alvo.estaVivo()) {
            List<Lutador> vivos = equipeAlvo.getVivos();
            if (vivos.isEmpty()) {
                return null;
            }
            alvo = vivos.get(sorteio.nextInt(vivos.size()));
        }

        if (sorteio.nextInt(100) >= ataque.getPrecisao()) {
            return acao(autor, alvo, ataque, TipoResultado.ERROU, 0, false,
                    autor.getNome() + " usou " + ataque.getNome() + " em " + alvo.getNome() + ", mas errou!");
        }
        return cura ? aplicarCura(autor, alvo, ataque) : aplicarDano(autor, alvo, ataque);
    }

    private AcaoTurno aplicarDano(Lutador autor, Lutador alvo, Ataque ataque) {
        AkumaNoMi fruta = alvo.getPirata().getAkumaNoMi();
        if (fruta != null && fruta.getTipo() == TipoAkuma.LOGIA
                && sorteio.nextDouble() < fruta.getTipo().getChanceEsquiva()) {
            return acao(autor, alvo, ataque, TipoResultado.ESQUIVOU, 0, false,
                    autor.getNome() + " usou " + ataque.getNome() + ", mas " + alvo.getNome()
                            + " virou " + fruta.getTipo().getRotulo() + " e esquivou!");
        }
        double base = ataque.getPoderBase() + autor.getPirata().calcularAtaque();
        AkumaNoMi frutaAutor = autor.getPirata().getAkumaNoMi();
        if (frutaAutor != null) {
            base *= 1.0 + frutaAutor.getTipo().getBonusDano();
        }
        boolean critico = sorteio.nextDouble() < CHANCE_CRITICO;
        if (critico) {
            base *= 1.5;
        }
        base *= 0.9 + (sorteio.nextDouble() * 0.2);
        int dano = (int) Math.max(1, Math.round(base - alvo.getPirata().calcularDefesa()));
        int real = alvo.receberDano(dano);
        String texto = autor.getNome() + " usou " + ataque.getNome() + " em " + alvo.getNome()
                + " e causou " + real + " de dano" + (critico ? " (CRÍTICO!)" : "!")
                + (alvo.estaVivo() ? "" : " " + alvo.getNome() + " foi derrotado!");
        return acao(autor, alvo, ataque, TipoResultado.DANO, real, critico, texto);
    }

    private AcaoTurno aplicarCura(Lutador autor, Lutador alvo, Ataque ataque) {
        double base = (ataque.getPoderBase() + autor.getPirata().calcularBonusCura())
                * (0.9 + (sorteio.nextDouble() * 0.2));
        int real = alvo.curar((int) Math.round(base));
        String texto = autor.getNome() + " usou " + ataque.getNome() + " em "
                + (alvo == autor ? "si mesmo" : alvo.getNome()) + " e recuperou " + real + " de vida!";
        return acao(autor, alvo, ataque, TipoResultado.CURA, real, false, texto);
    }

    private AcaoTurno acao(Lutador autor, Lutador alvo, Ataque ataque, TipoResultado resultado,
                           int valor, boolean critico, String texto) {
        return new AcaoTurno(rodada, autor, alvo, ataque, resultado, valor, critico,
                alvo.getVidaAtual(), texto);
    }
}
