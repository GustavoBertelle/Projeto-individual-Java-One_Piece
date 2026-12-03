package school.sptech.modelo;

public enum TipoAtaque {
    DANO("Dano"),
    CURA("Cura");

    private final String rotulo;

    TipoAtaque(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }

    @Override
    public String toString() { return rotulo; }
}
