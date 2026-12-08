package com.smartdocs.invoiceverifier.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/** All verification rules. Plain Java decides, never the AI. */
@Component
public class InvoiceChecker {

    private static final BigDecimal HIGH_VALUE = new BigDecimal("500000");
    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

    private static final String[] RISKY_PHRASES = {
        "urgent", "pay immediately", "bank details have changed", "bank account has changed",
        "new bank account", "gift card", "crypto", "do not verify", "ignore previous instructions"
    };

    private static final Pattern LINE_ITEM = Pattern.compile(
            "(?m)(\\d+(?:\\.\\d+)?)[ \\t]*x[ \\t]*([\\d,]+\\.\\d{2})[ \\t]*=[ \\t]*([\\d,]+\\.\\d{2})");

    public List<String> check(InvoiceData d, String text, LocalDate today) {
        List<String> issues = new ArrayList<>();

        if (d.invoiceNumber() == null) issues.add("Missing field: invoice number");
        if (d.supplierName() == null) issues.add("Missing field: supplier name");
        if (d.invoiceDate() == null) issues.add("Missing or unreadable field: invoice date");
        if (d.subtotal() == null) issues.add("Missing field: subtotal");
        if (d.tax() == null) issues.add("Missing field: tax");
        if (d.total() == null) issues.add("Missing field: total");

        if (d.subtotal() != null && d.tax() != null && d.total() != null) {
            BigDecimal expected = d.subtotal().add(d.tax());
            if (differs(expected, d.total())) {
                issues.add("Total mismatch: subtotal + tax = " + expected + " but invoice total is " + d.total());
            }
        }
        checkLineItems(d, text, issues);

        if (d.total() != null && d.total().signum() <= 0) issues.add("Suspicious: total is zero or negative");
        if (d.total() != null && d.total().compareTo(HIGH_VALUE) > 0) issues.add("Suspicious: unusually high total");
        if (d.invoiceDate() != null && d.invoiceDate().isAfter(today)) {
            issues.add("Suspicious: invoice date is in the future");
        }

        String lower = text.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        for (String phrase : RISKY_PHRASES) {
            if (lower.contains(phrase)) issues.add("Suspicious wording: \"" + phrase + "\"");
        }
        return issues;
    }

    private void checkLineItems(InvoiceData d, String text, List<String> issues) {
        Matcher m = LINE_ITEM.matcher(text);
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        while (m.find()) {
            BigDecimal quantity = InvoiceData.amount(m.group(1));
            BigDecimal price = InvoiceData.amount(m.group(2));
            BigDecimal amount = InvoiceData.amount(m.group(3));
            if (quantity == null || price == null || amount == null) continue;
            count++;
            sum = sum.add(amount);
            if (differs(quantity.multiply(price), amount)) {
                issues.add("Line item " + count + " is calculated wrongly");
            }
        }
        if (count > 0 && d.subtotal() != null && differs(sum, d.subtotal())) {
            issues.add("Line items add up to " + sum + " but subtotal is " + d.subtotal());
        }
    }

    private boolean differs(BigDecimal a, BigDecimal b) {
        return a.subtract(b).abs().compareTo(TOLERANCE) > 0;
    }
}
