package school.sptech.servico;

import school.sptech.dao.AkumaDAO;
import school.sptech.dao.AtaqueDAO;
import school.sptech.dao.PirataDAO;
import school.sptech.exceptions.AkumaJaEmUsoException;
import school.sptech.exceptions.AtaqueInvalidoException;
import school.sptech.exceptions.DadoInvalidoException;
import school.sptech.exceptions.NomePirataJaCadastradoException;
import school.sptech.exceptions.PirataNaoEncontradoException;
import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.Funcao;
import school.sptech.modelo.Pirata;

import java.util.ArrayList;
import java.util.List;

/** Regras de negócio do cadastro. Os dados ficam no banco (via DAOs). */
public class GerenciadorPiratas {
    private final PirataDAO pirataDAO = new PirataDAO();
    private final AkumaDAO akumaDAO = new AkumaDAO();
    private final AtaqueDAO ataqueDAO = new AtaqueDAO();

    // ---------- piratas ----------

    public List<Pirata> listar() {
        return pirataDAO.listarTodos();
    }

    public void cadastrar(Pirata pirata) {
        validar(pirata, null);
        pirataDAO.inserir(pirata);
    }

    public void atualizar(Pirata pirata) {
        if (pirata == null || pirata.getId() == null) {
            throw new DadoInvalidoException("Pirata sem identificador não pode ser atualizado.");
        }
        validar(pirata, pirata.getId());
        pirataDAO.atualizar(pirata);
    }

    public void remover(String nomePirata) {
        Pirata pirata = buscarPorNomePirata(nomePirata);
        pirataDAO.remover(pirata.getId());
    }

    public void remover(Pirata pirata) {
        if (pirata == null || pirata.getId() == null) {
            throw new DadoInvalidoException("Selecione um pirata cadastrado.");
        }
        pirataDAO.remover(pirata.getId());
    }

    public Pirata buscarPorNomePirata(String nomePirata) {
        if (nomePirata == null || nomePirata.isBlank()) {
            throw new DadoInvalidoException("Informe um nome de pirata para buscar.");
        }
        Pirata pirata = pirataDAO.buscarPorNomePirata(nomePirata);
        if (pirata == null) {
            throw new PirataNaoEncontradoException("Pirata não encontrado: " + nomePirata);
        }
        return pirata;
    }

    public Pirata buscarMaisProcurado() {
        Pirata maisProcurado = null;
        for (Pirata pirata : listar()) {
            if (maisProcurado == null || pirata.calcularRecompensa() > maisProcurado.calcularRecompensa()) {
                maisProcurado = pirata;
            }
        }
        return maisProcurado;
    }

    public Double calcularRecompensaTotal() {
        double total = 0.0;
        for (Pirata pirata : listar()) {
            total += pirata.calcularRecompensa();
        }
        return total;
    }

    public Double calcularMediaPoder() {
        List<Pirata> piratas = listar();
        if (piratas.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (Pirata pirata : piratas) {
            total += pirata.calcularPoderTotal();
        }
        return total / piratas.size();
    }

    public List<Pirata> getPiratasPorFuncao(Funcao funcao) {
        List<Pirata> resultado = new ArrayList<>();
        if (funcao == null) {
            return resultado;
        }
        for (Pirata pirata : listar()) {
            if (pirata.getFuncao() == funcao) {
                resultado.add(pirata);
            }
        }
        return resultado;
    }

    // ---------- Akuma no Mi e ataques ----------

    public List<AkumaNoMi> listarAkumas() {
        return akumaDAO.listarTodos();
    }

    public List<AkumaNoMi> listarAkumasLivres() {
        return akumaDAO.listarLivres();
    }

    public void cadastrarAkuma(AkumaNoMi akuma) {
        if (akuma == null) {
            throw new DadoInvalidoException("A Akuma no Mi não pode ser nula.");
        }
        if (akumaDAO.existePorNome(akuma.getNome())) {
            throw new DadoInvalidoException("Já existe uma Akuma no Mi com esse nome.");
        }
        akumaDAO.inserir(akuma);
    }

    public List<Ataque> listarAtaquesDisponiveis(Funcao funcao, AkumaNoMi akuma) {
        return ataqueDAO.listarDisponiveis(funcao, akuma);
    }

    // ---------- validações ----------

    private void validar(Pirata pirata, Integer idAtual) {
        if (pirata == null) {
            throw new DadoInvalidoException("O pirata não pode ser nulo.");
        }
        if (pirataDAO.existeNomePirata(pirata.getNomePirata(), idAtual)) {
            throw new NomePirataJaCadastradoException("Já existe um pirata com esse nome de pirata.");
        }
        AkumaNoMi akuma = pirata.getAkumaNoMi();
        if (akuma != null && akumaDAO.estaEmUso(akuma.getId(), idAtual)) {
            throw new AkumaJaEmUsoException("A " + akuma.getNome() + " já pertence a outro pirata.");
        }
        int qtd = pirata.getAtaques().size();
        if (qtd < 1 || qtd > Pirata.MAX_ATAQUES) {
            throw new AtaqueInvalidoException("Escolha de 1 a " + Pirata.MAX_ATAQUES + " ataques.");
        }
    }
}
