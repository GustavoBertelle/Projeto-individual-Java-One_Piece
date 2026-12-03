package school.sptech.modelo;

import school.sptech.exceptions.DadoInvalidoException;

public class Medico extends Pirata {
    private Integer curasRealizadas;
    private Integer doencasTratadas;

    public Medico(String nome, String nomePirata, String tripulacao, Integer vitorias,
                  Double recompensaBase, Integer curasRealizadas, Integer doencasTratadas) {
        super(nome, nomePirata, tripulacao, vitorias, recompensaBase);
        setCurasRealizadas(curasRealizadas);
        setDoencasTratadas(doencasTratadas);
    }

    public Integer getCurasRealizadas() { return curasRealizadas; }
    public void setCurasRealizadas(Integer curasRealizadas) {
        if (curasRealizadas == null || curasRealizadas < 0) {
            throw new DadoInvalidoException("A quantidade de curas deve ser maior ou igual a zero.");
        }
        this.curasRealizadas = curasRealizadas;
    }

    public Integer getDoencasTratadas() { return doencasTratadas; }
    public void setDoencasTratadas(Integer doencasTratadas) {
        if (doencasTratadas == null || doencasTratadas < 0) {
            throw new DadoInvalidoException("A quantidade de doenças deve ser maior ou igual a zero.");
        }
        this.doencasTratadas = doencasTratadas;
    }

    @Override
    public Double calcularPoder() {
        return (curasRealizadas * 2.0) + (doencasTratadas * 10.0);
    }

    /** A experiência clínica deixa as curas do médico mais fortes. */
    @Override
    public Double calcularBonusCura() { return curasRealizadas + (doencasTratadas * 2.0); }

    @Override
    public Funcao getFuncao() { return Funcao.MEDICO; }
}
