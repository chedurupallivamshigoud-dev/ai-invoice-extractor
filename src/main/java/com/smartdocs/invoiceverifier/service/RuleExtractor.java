package com.smartdocs.invoiceverifier.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/** Reads labelled fields such as "Total: 11800.00" directly from the PDF text. */
@Component
public class RuleExtractor {

    public InvoiceData extract(String text) {
        return new InvoiceData(
                InvoiceData.text(find(text, "invoice[ \\t]*(?:number|no\\.?|#)")),
                InvoiceData.text(find(text, "(?:supplier(?:[ \\t]*name)?|vendor(?:[ \\t]*name)?)")),
                InvoiceData.date(find(text, "(?:invoice[ \\t]*)?date")),
                InvoiceData.amount(find(text, "sub[ \\t-]?total")),
                InvoiceData.amount(find(text, "(?:tax|gst|vat)(?:[ \\t]*\\([^)\\n]*\\))?")),
                InvoiceData.amount(find(text, "(?:grand[ \\t]*)?total(?:[ \\t]*(?:amount|due))?")));
    }

    private String find(String text, String label) {
        Matcher m = Pattern.compile("(?im)^[ \\t]*" + label + "[ \\t]*:[ \\t]*(\\S.*)$").matcher(text);
        return m.find() ? m.group(1).trim() : null;
    }
}
