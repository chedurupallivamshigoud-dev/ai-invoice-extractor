package com.smartdocs.invoiceverifier.service;

import java.math.BigDecimal;
import java.util.List;

/** Combines rule results with AI results and records every disagreement for the human reviewer. */
public final class FieldMerger {

    private FieldMerger() {
    }

    public static InvoiceData merge(InvoiceData rules, InvoiceData ai, List<String> issues) {
        return new InvoiceData(
                pick("invoice number", rules.invoiceNumber(), ai.invoiceNumber(), issues),
                pick("supplier name", rules.supplierName(), ai.supplierName(), issues),
                pick("invoice date", rules.invoiceDate(), ai.invoiceDate(), issues),
                pick("subtotal", rules.subtotal(), ai.subtotal(), issues),
                pick("tax", rules.tax(), ai.tax(), issues),
                pick("total", rules.total(), ai.total(), issues));
    }

    private static <T> T pick(String name, T rule, T ai, List<String> issues) {
        if (rule == null) {
            if (ai != null) issues.add("Verify manually: " + name + " was read by AI only");
            return ai;
        }
        if (ai != null && !same(rule, ai)) {
            issues.add("AI and document label disagree on " + name + " (AI read: " + ai + ")");
        }
        return rule;
    }

    private static boolean same(Object a, Object b) {
        if (a instanceof BigDecimal x && b instanceof BigDecimal y) return x.compareTo(y) == 0;
        return a.toString().equalsIgnoreCase(b.toString());
    }
}
