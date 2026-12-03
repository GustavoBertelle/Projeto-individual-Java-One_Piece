package school.sptech.modelo;

import school.sptech.exceptions.DadoInvalidoException;

/** Lutador do bando (espadachins, artistas marciais, atiradores...). */
public class Combatente extends Pirata {
    private Double forca;
    private Integer tecnicas;

    public Combatente(String nome, String nomePirata, String tripulacao, Integer vitorias,
                      Double recompensaBase, Double forca, Integer tecnicas) {
        super(nome, nomePirata, tripulacao, vitorias, recompensaBase);
        setForca(forca);
        setTecnicas(tecnicas);
    }

    public Double getForca() { return forca; }
    public void setForca(Double forca) {
        if (forca == null || forca < 0 || forca > 100) {
            throw new DadoInvalidoException("A força deve estar entre 0 e 100.");
        }
        this.forca = forca;
    }

    public Integer getTecnicas() { return tecnicas; }
    public void setTecnicas(Integer tecnicas) {
        if (tecnicas == null || tecnicas < 0) {
            throw new DadoInvalidoException("A quantidade de técnicas deve ser maior ou igual a zero.");
        }
        this.tecnicas = tecnicas;
    }

    @Override
    public Double calcularPoder() {
        return (forca * 0.7) + (tecnicas * 5.0);
    }

    @Override
    public Funcao getFuncao() { return Funcao.COMBATENTE; }
}
