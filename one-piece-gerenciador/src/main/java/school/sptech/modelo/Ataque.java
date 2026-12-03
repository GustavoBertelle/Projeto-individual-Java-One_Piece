package school.sptech.modelo;

import school.sptech.exceptions.DadoInvalidoException;

/**
 * Golpe do catálogo. Pode ser livre (funcao e akuma nulos), exclusivo de uma
 * função (ex.: golpes de espada) ou exclusivo de uma Akuma no Mi.
 */
public class Ataque {
    private Integer id;
    private String nome;
    private TipoAtaque tipo;
    private Integer poderBase;
    private Integer precisao;
    private Funcao funcao;
    private AkumaNoMi akuma;
    private String descricao;

    public Ataque(String nome, TipoAtaque tipo, Integer poderBase, Integer precisao,
                  Funcao funcao, AkumaNoMi akuma, String descricao) {
        setNome(nome);
        setTipo(tipo);
        setPoderBase(poderBase);
        setPrecisao(precisao);
        this.funcao = funcao;
        this.akuma = akuma;
        this.descricao = descricao == null ? "" : descricao;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadoInvalidoException("O nome do ataque não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public TipoAtaque getTipo() { return tipo; }
    public void setTipo(TipoAtaque tipo) {
        if (tipo == null) {
            throw new DadoInvalidoException("O tipo do ataque é obrigatório.");
        }
        this.tipo = tipo;
    }

    public Integer getPoderBase() { return poderBase; }
    public void setPoderBase(Integer poderBase) {
        if (poderBase == null || poderBase < 1 || poderBase > 200) {
            throw new DadoInvalidoException("O poder do ataque deve estar entre 1 e 200.");
        }
        this.poderBase = poderBase;
    }

    public Integer getPrecisao() { return precisao; }
    public void setPrecisao(Integer precisao) {
        if (precisao == null || precisao < 1 || precisao > 100) {
            throw new DadoInvalidoException("A precisão do ataque deve estar entre 1 e 100.");
        }
        this.precisao = precisao;
    }

    public Funcao getFuncao() { return funcao; }
    public AkumaNoMi getAkuma() { return akuma; }
    public String getDescricao() { return descricao; }

    /** Regra de quem pode aprender o golpe. */
    public boolean podeSerUsadoPor(Pirata pirata) {
        if (akuma != null) {
            AkumaNoMi akumaDoPirata = pirata.getAkumaNoMi();
            return akumaDoPirata != null && akumaDoPirata.getId() != null
                    && akumaDoPirata.getId().equals(akuma.getId());
        }
        return funcao == null || funcao == pirata.getFuncao();
    }

    @Override
    public String toString() {
        return String.format("%s — %s %d (%d%%)", nome, tipo.getRotulo(), poderBase, precisao);
    }
}
