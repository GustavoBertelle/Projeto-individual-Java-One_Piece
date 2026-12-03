package school.sptech.modelo;

import school.sptech.exceptions.AtaqueInvalidoException;
import school.sptech.exceptions.DadoInvalidoException;
import school.sptech.exceptions.RecompensaInvalidaException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Pirata {
    public static final int MAX_ATAQUES = 4;

    private Integer id;
    private String nome;
    private String nomePirata;
    private String tripulacao;
    private Integer vitorias;
    private Double recompensaBase;
    private AkumaNoMi akumaNoMi;
    private final List<Ataque> ataques = new ArrayList<>();

    public Pirata(String nome, String nomePirata, String tripulacao,
                  Integer vitorias, Double recompensaBase) {
        setNome(nome);
        setNomePirata(nomePirata);
        setTripulacao(tripulacao);
        setVitorias(vitorias);
        setRecompensaBase(recompensaBase);
    }

    // ---------- dados básicos ----------

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadoInvalidoException("O nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getNomePirata() { return nomePirata; }
    public void setNomePirata(String nomePirata) {
        if (nomePirata == null || nomePirata.isBlank()) {
            throw new DadoInvalidoException("O nome de pirata não pode ser vazio.");
        }
        this.nomePirata = nomePirata.trim();
    }

    public String getTripulacao() { return tripulacao; }
    public void setTripulacao(String tripulacao) {
        if (tripulacao == null || tripulacao.isBlank()) {
            throw new DadoInvalidoException("A tripulação não pode ser vazia.");
        }
        this.tripulacao = tripulacao.trim();
    }

    public Integer getVitorias() { return vitorias; }
    public void setVitorias(Integer vitorias) {
        if (vitorias == null || vitorias < 0) {
            throw new DadoInvalidoException("A quantidade de vitórias deve ser maior ou igual a zero.");
        }
        this.vitorias = vitorias;
    }

    public Double getRecompensaBase() { return recompensaBase; }
    public void setRecompensaBase(Double recompensaBase) {
        if (recompensaBase == null || recompensaBase < 0) {
            throw new RecompensaInvalidaException("A recompensa base não pode ser negativa.");
        }
        this.recompensaBase = recompensaBase;
    }

    // ---------- Akuma no Mi e ataques ----------

    public AkumaNoMi getAkumaNoMi() { return akumaNoMi; }
    /** Aceita null (pirata sem Akuma no Mi). Defina a fruta antes de definir os ataques. */
    public void setAkumaNoMi(AkumaNoMi akumaNoMi) { this.akumaNoMi = akumaNoMi; }

    public List<Ataque> getAtaques() { return new ArrayList<>(ataques); }

    /** Substitui os ataques do pirata respeitando o limite de 4 e as regras de cada golpe. */
    public void definirAtaques(List<Ataque> novos) {
        if (novos == null) {
            throw new AtaqueInvalidoException("A lista de ataques não pode ser nula.");
        }
        if (novos.size() > MAX_ATAQUES) {
            throw new AtaqueInvalidoException("Cada pirata pode ter no máximo " + MAX_ATAQUES + " ataques.");
        }
        Set<String> nomes = new HashSet<>();
        for (Ataque ataque : novos) {
            if (!nomes.add(ataque.getNome().toLowerCase())) {
                throw new AtaqueInvalidoException("Ataque repetido: " + ataque.getNome());
            }
            if (!ataque.podeSerUsadoPor(this)) {
                throw new AtaqueInvalidoException(
                        "'" + ataque.getNome() + "' não pode ser usado por este pirata.");
            }
        }
        ataques.clear();
        ataques.addAll(novos);
    }

    // ---------- poder, recompensa e atributos de combate ----------

    /** Poder calculado só pela função (fórmula de cada subclasse). */
    public abstract Double calcularPoder();

    public abstract Funcao getFuncao();

    /** Poder da função somado ao bônus da Akuma no Mi, se houver. */
    public Double calcularPoderTotal() {
        double bonus = akumaNoMi == null ? 0.0 : akumaNoMi.getBonusPoder();
        return calcularPoder() + bonus;
    }

    public Double calcularRecompensa() {
        return recompensaBase + (calcularPoderTotal() * 100_000.0) + (vitorias * 500_000.0);
    }

    public Integer calcularVidaMaxima() {
        double base = 80.0 + (calcularPoderTotal() * 2.0) + (vitorias * 4.0);
        if (akumaNoMi != null) {
            base *= 1.0 + akumaNoMi.getTipo().getBonusVida();
        }
        return (int) Math.round(base);
    }

    public Double calcularAtaque() { return calcularPoderTotal() * 0.5; }

    public Double calcularDefesa() { return calcularPoderTotal() * 0.15; }

    public Double calcularVelocidade() { return 10.0 + vitorias; }

    /** Bônus somado a golpes de cura. Só o médico possui. */
    public Double calcularBonusCura() { return 0.0; }

    @Override
    public String toString() {
        String fruta = akumaNoMi == null ? "" : " | Akuma no Mi: " + akumaNoMi.getNome();
        return String.format(
                "%s | %s | Função: %s%s | Tripulação: %s | Poder: %.2f | Recompensa: R$ %.2f",
                nome, nomePirata, getFuncao().getRotulo(), fruta, tripulacao,
                calcularPoderTotal(), calcularRecompensa()
        );
    }
}
