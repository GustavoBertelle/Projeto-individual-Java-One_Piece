package school.sptech.modelo;

import school.sptech.exceptions.DadoInvalidoException;

public class AkumaNoMi {
    private Integer id;
    private String nome;
    private TipoAkuma tipo;
    private String descricao;
    private Integer bonusPoder;

    public AkumaNoMi(String nome, TipoAkuma tipo, String descricao, Integer bonusPoder) {
        setNome(nome);
        setTipo(tipo);
        setDescricao(descricao);
        setBonusPoder(bonusPoder);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadoInvalidoException("O nome da Akuma no Mi não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public TipoAkuma getTipo() { return tipo; }
    public void setTipo(TipoAkuma tipo) {
        if (tipo == null) {
            throw new DadoInvalidoException("Escolha o tipo da Akuma no Mi.");
        }
        this.tipo = tipo;
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) {
        this.descricao = descricao == null ? "" : descricao.trim();
    }

    public Integer getBonusPoder() { return bonusPoder; }
    public void setBonusPoder(Integer bonusPoder) {
        if (bonusPoder == null || bonusPoder < 0 || bonusPoder > 100) {
            throw new DadoInvalidoException("O bônus de poder deve estar entre 0 e 100.");
        }
        this.bonusPoder = bonusPoder;
    }

    @Override
    public String toString() { return nome + " (" + tipo.getRotulo() + ")"; }
}
