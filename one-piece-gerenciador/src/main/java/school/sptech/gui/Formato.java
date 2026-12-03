package school.sptech.gui;

import school.sptech.exceptions.DadoInvalidoException;

import java.text.NumberFormat;
import java.util.Locale;

/** Formatação para exibição e leitura dos campos de texto. */
public final class Formato {
    private static final Locale BR = Locale.of("pt", "BR");

    private Formato() { }

    public static String moeda(double valor) {
        return NumberFormat.getCurrencyInstance(BR).format(valor);
    }

    public static String decimal(double valor) {
        return String.format(BR, "%.2f", valor);
    }

    public static int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new DadoInvalidoException("'" + campo + "' deve ser um número inteiro.");
        }
    }

    public static double lerDecimal(String texto, String campo) {
        try {
            String limpo = texto.trim();
            if (limpo.contains(",")) {
                // formato brasileiro: ponto separa milhar e vírgula separa decimais
                limpo = limpo.replace(".", "").replace(",", ".");
            }
            return Double.parseDouble(limpo);
        } catch (NumberFormatException e) {
            throw new DadoInvalidoException("'" + campo + "' deve ser um número. Exemplo: 1500000 ou 1.500.000,50");
        }
    }
}
