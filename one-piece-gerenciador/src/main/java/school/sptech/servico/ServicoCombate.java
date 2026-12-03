package school.sptech.servico;

import school.sptech.combate.Combate;
import school.sptech.combate.Equipe;
import school.sptech.combate.Lutador;
import school.sptech.dao.CombateDAO;
import school.sptech.dao.PirataDAO;
import school.sptech.exceptions.EquipeInvalidaException;
import school.sptech.modelo.Pirata;
import school.sptech.modelo.RegistroCombate;

import java.util.List;

public class ServicoCombate {
    private final CombateDAO combateDAO = new CombateDAO();
    private final PirataDAO pirataDAO = new PirataDAO();

    public Combate iniciar(List<Pirata> timeJogador, List<Pirata> timeInimigo) {
        Equipe jogador = new Equipe("Seu time", timeJogador);
        Equipe inimiga = new Equipe("Time inimigo", timeInimigo);
        return new Combate(jogador, inimiga);
    }

    /** Grava o combate no histórico e dá +1 vitória a cada pirata do time vencedor. */
    public RegistroCombate finalizar(Combate combate) {
        if (!combate.terminou()) {
            throw new EquipeInvalidaException("O combate ainda não terminou.");
        }
        Equipe vencedora = combate.getVencedora();
        if (vencedora != null) {
            for (Lutador lutador : vencedora.getLutadores()) {
                Pirata pirata = lutador.getPirata();
                pirata.setVitorias(pirata.getVitorias() + 1);
                pirataDAO.atualizar(pirata);
            }
        }
        return combateDAO.registrar(
                combate.getEquipeJogador().nomesDosLutadores(),
                combate.getEquipeInimiga().nomesDosLutadores(),
                vencedora == null ? "Empate" : vencedora.getNome(),
                combate.getRodada(),
                combate.getRegistro());
    }

    public List<RegistroCombate> listarHistorico() {
        return combateDAO.listar();
    }
}
