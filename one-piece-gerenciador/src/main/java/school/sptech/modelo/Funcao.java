package school.sptech.modelo;

/** Função do pirata dentro do bando. */
public enum Funcao {
    CAPITAO("Capitão", "Quantidade de tripulantes", "Ilhas conquistadas"),
    COMBATENTE("Combatente", "Força (0 a 100)", "Quantidade de técnicas"),
    NAVEGADOR("Navegador", "Rotas descobertas", "Climas dominados"),
    MEDICO("Médico", "Curas realizadas", "Doenças tratadas");

    private final String rotulo;
    private final String rotuloAtributo1;
    private final String rotuloAtributo2;

    Funcao(String rotulo, String rotuloAtributo1, String rotuloAtributo2) {
        this.rotulo = rotulo;
        this.rotuloAtributo1 = rotuloAtributo1;
        this.rotuloAtributo2 = rotuloAtributo2;
    }

    public String getRotulo() { return rotulo; }
    public String getRotuloAtributo1() { return rotuloAtributo1; }
    public String getRotuloAtributo2() { return rotuloAtributo2; }

    @Override
    public String toString() { return rotulo; }
}
