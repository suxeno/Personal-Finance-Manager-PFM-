package com.pfm.util;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyFormatter {

    private static final NumberFormat idrFormat;

    static {
        // Create a locale for Indonesia
        Locale indonesia = new Locale("id", "ID");
        idrFormat = NumberFormat.getCurrencyInstance(indonesia);
    }

    public static String format(double amount) {
        return idrFormat.format(amount);
    }
}
