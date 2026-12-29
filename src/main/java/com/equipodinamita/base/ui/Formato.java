package com.equipodinamita.base.ui;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

/** Conversión de los números guardados como Float para mostrarlos sin decimales sobrantes. */
public final class Formato {

    private Formato() {
    }

    /** Texto con dos decimales como máximo: 250.0 se ve "250" y 1.1 se ve "1.1". */
    public static String numero(@Nullable Float valor) {
        if (valor == null) {
            return "—";
        }
        return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US)).format(valor);
    }

    /** Pasa por texto porque la conversión directa de 1.1f a double da 1.10000002. */
    public static @Nullable Double aDouble(@Nullable Float valor) {
        return valor == null ? null : Double.valueOf(valor.toString());
    }
}
