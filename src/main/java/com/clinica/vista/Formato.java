package com.clinica.vista;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Funciones de formato para mostrar y leer dinero en pantalla. */
public final class Formato {

    private Formato() {
    }

    /** 1234.5 → "$1234.50" (siempre con punto decimal, sin importar el idioma del equipo). */
    public static String dinero(BigDecimal valor) {
        return String.format(Locale.US, "$%.2f", valor);
    }

    /** Número sin signo de pesos, útil como valor inicial de un cuadro de texto. */
    public static String numero(BigDecimal valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    /**
     * Convierte lo que escribió el usuario en dinero. Acepta "250", "250.5" o "250,5".
     *
     * @throws NumberFormatException si el texto no es un número válido
     */
    public static BigDecimal leerMonto(String texto) {
        String limpio = texto.trim().replace("$", "").replace(" ", "");
        if (limpio.contains(".") && limpio.contains(",")) {
            limpio = limpio.replace(",", "");
        } else {
            limpio = limpio.replace(",", ".");
        }
        return new BigDecimal(limpio).setScale(2, RoundingMode.HALF_UP);
    }
}
