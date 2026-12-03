package school.sptech.modelo;

import school.sptech.exceptions.DadoInvalidoException;

public class Navegador extends Pirata {
    private Integer rotasDescobertas;
    private Integer climasDominados;

    public Navegador(String nome, String nomePirata, String tripulacao, Integer vitorias,
                     Double recompensaBase, Integer rotasDescobertas, Integer climasDominados) {
        super(nome, nomePirata, tripulacao, vitorias, recompensaBase);
        setRotasDescobertas(rotasDescobertas);
        setClimasDominados(climasDominados);
    }

    public Integer getRotasDescobertas() { return rotasDescobertas; }
    public void setRotasDescobertas(Integer rotasDescobertas) {
        if (rotasDescobertas == null || rotasDescobertas < 0) {
            throw new DadoInvalidoException("A quantidade de rotas deve ser maior ou igual a zero.");
        }
        this.rotasDescobertas = rotasDescobertas;
    }

    public Integer getClimasDominados() { return climasDominados; }
    public void setClimasDominados(Integer climasDominados) {
        if (climasDominados == null || climasDominados < 0) {
            throw new DadoInvalidoException("A quantidade de climas deve ser maior ou igual a zero.");
        }
        this.climasDominados = climasDominados;
    }

    @Override
    public Double calcularPoder() {
        return (rotasDescobertas * 8.0) + (climasDominados * 12.0);
    }

    /** O navegador age primeiro: cada rota descoberta soma 1 de velocidade. */
    @Override
    public Double calcularVelocidade() { return super.calcularVelocidade() + rotasDescobertas; }

    @Override
    public Funcao getFuncao() { return Funcao.NAVEGADOR; }
}
