package com.smartdocs.invoiceverifier.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceData(String invoiceNumber, String supplierName, LocalDate invoiceDate,
                          BigDecimal subtotal, BigDecimal tax, BigDecimal total) {

    static final BigDecimal LIMIT = new BigDecimal("1000000000000");

    /** Turns "Rs. 11,800.00" style text into a number. Returns null if it is not a usable amount. */
    static BigDecimal amount(String value) {
        if (value == null) return null;
        String clean = value.replaceAll("(?i)inr|rs\\.?|₹|\\$|,|\\s", "");
        if (!clean.matches("-?\\d+(\\.\\d+)?")) return null;
        BigDecimal number = new BigDecimal(clean);
        return number.abs().compareTo(LIMIT) < 0 ? number : null;
    }

    static LocalDate date(String value) {
        if (value == null) return null;
        for (String pattern : new String[] {"uuuu-MM-dd", "dd-MM-uuuu", "dd/MM/uuuu", "dd.MM.uuuu"}) {
            try {
                return LocalDate.parse(value.trim(), java.time.format.DateTimeFormatter.ofPattern(pattern)
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT));
            } catch (java.time.format.DateTimeParseException ignored) {
                // try the next format
            }
        }
        return null;
    }

    static String text(String value) {
        if (value == null || value.isBlank()) return null;
        String clean = value.trim();
        return clean.length() > 200 ? clean.substring(0, 200) : clean;
    }
}
