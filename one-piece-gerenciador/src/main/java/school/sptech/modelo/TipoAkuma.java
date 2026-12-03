package school.sptech.modelo;

/** Categoria da Akuma no Mi, cada uma com um efeito próprio no combate. */
public enum TipoAkuma {
    PARAMECIA("Paramecia", "+10% de dano em todos os golpes", 0.10, 0.0, 0.0),
    ZOAN("Zoan", "+15% de vida máxima", 0.0, 0.15, 0.0),
    LOGIA("Logia", "20% de chance de esquivar de golpes de dano", 0.0, 0.0, 0.20);

    private final String rotulo;
    private final String efeito;
    private final double bonusDano;
    private final double bonusVida;
    private final double chanceEsquiva;

    TipoAkuma(String rotulo, String efeito, double bonusDano, double bonusVida, double chanceEsquiva) {
        this.rotulo = rotulo;
        this.efeito = efeito;
        this.bonusDano = bonusDano;
        this.bonusVida = bonusVida;
        this.chanceEsquiva = chanceEsquiva;
    }

    public String getRotulo() { return rotulo; }
    public String getEfeito() { return efeito; }
    public double getBonusDano() { return bonusDano; }
    public double getBonusVida() { return bonusVida; }
    public double getChanceEsquiva() { return chanceEsquiva; }

    @Override
    public String toString() { return rotulo; }
}
