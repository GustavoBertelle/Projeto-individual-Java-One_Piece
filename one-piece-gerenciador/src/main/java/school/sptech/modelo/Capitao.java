package school.sptech.modelo;

import school.sptech.exceptions.DadoInvalidoException;

public class Capitao extends Pirata {
    private Integer qtdTripulantes;
    private Integer ilhasConquistadas;

    public Capitao(String nome, String nomePirata, String tripulacao, Integer vitorias,
                   Double recompensaBase, Integer qtdTripulantes, Integer ilhasConquistadas) {
        super(nome, nomePirata, tripulacao, vitorias, recompensaBase);
        setQtdTripulantes(qtdTripulantes);
        setIlhasConquistadas(ilhasConquistadas);
    }

    public Integer getQtdTripulantes() { return qtdTripulantes; }
    public void setQtdTripulantes(Integer qtdTripulantes) {
        if (qtdTripulantes == null || qtdTripulantes < 0) {
            throw new DadoInvalidoException("A quantidade de tripulantes deve ser maior ou igual a zero.");
        }
        this.qtdTripulantes = qtdTripulantes;
    }

    public Integer getIlhasConquistadas() { return ilhasConquistadas; }
    public void setIlhasConquistadas(Integer ilhasConquistadas) {
        if (ilhasConquistadas == null || ilhasConquistadas < 0) {
            throw new DadoInvalidoException("A quantidade de ilhas deve ser maior ou igual a zero.");
        }
        this.ilhasConquistadas = ilhasConquistadas;
    }

    @Override
    public Double calcularPoder() {
        return (qtdTripulantes * 2.0) + (ilhasConquistadas * 10.0);
    }

    @Override
    public Funcao getFuncao() { return Funcao.CAPITAO; }
}
