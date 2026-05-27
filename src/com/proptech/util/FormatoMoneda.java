package com.proptech.util;

import java.text.NumberFormat;
import java.util.Locale;

public class FormatoMoneda {
    private static final NumberFormat FORMATO = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    public static String pesos(double valor) {
        return FORMATO.format(valor);
    }
}
