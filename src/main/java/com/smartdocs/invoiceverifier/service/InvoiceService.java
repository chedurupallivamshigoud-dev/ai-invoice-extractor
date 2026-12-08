package com.smartdocs.invoiceverifier.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.smartdocs.invoiceverifier.model.Invoice;
import com.smartdocs.invoiceverifier.model.ReviewStatus;
import com.smartdocs.invoiceverifier.repository.InvoiceRepository;

@Service
public class InvoiceService {

    private final InvoiceRepository repository;
    private final RuleExtractor rules;
    private final GeminiExtractor gemini;
    private final InvoiceChecker checker;

    public InvoiceService(InvoiceRepository repository, RuleExtractor rules,
                          GeminiExtractor gemini, InvoiceChecker checker) {
        this.repository = repository;
        this.rules = rules;
        this.gemini = gemini;
        this.checker = checker;
    }

    public Invoice process(String fileName, String text) {
        List<String> issues = new ArrayList<>();
        InvoiceData data = rules.extract(text);

        Optional<InvoiceData> ai = gemini.extract(text);
        if (ai.isPresent()) {
            data = FieldMerger.merge(data, ai.get(), issues);
        } else {
            issues.add("AI check was not available; fields were read by rules only");
        }
        issues.addAll(checker.check(data, text, LocalDate.now()));

        Invoice invoice = new Invoice();
        invoice.setFileName(InvoiceData.text(fileName));
        invoice.setInvoiceNumber(data.invoiceNumber());
        invoice.setSupplierName(data.supplierName());
        invoice.setInvoiceDate(data.invoiceDate());
        invoice.setSubtotal(data.subtotal());
        invoice.setTax(data.tax());
        invoice.setTotal(data.total());
        invoice.setExtractionMethod(ai.isPresent() ? "Gemini AI + rules" : "Rules only");

        for (Invoice other : duplicatesOf(invoice)) {
            issues.add("Possible duplicate of record #" + other.getId() + " (" + other.getStatus() + ")");
        }
        invoice.setIssueList(issues);
        return repository.save(invoice);
    }

    public List<Invoice> all() {
        return repository.findAllByOrderByIdDesc();
    }

    public Optional<Invoice> find(Long id) {
        return repository.findById(id);
    }

    /** Records a human decision. Nothing here (or anywhere in this app) makes a payment. */
    public String review(Long id, ReviewStatus decision, String reviewer, String note) {
        Invoice invoice = repository.findById(id).orElse(null);
        if (invoice == null) return "Invoice not found.";
        if (invoice.getStatus() != ReviewStatus.PENDING_REVIEW) return "This invoice was already reviewed.";
        if (decision == ReviewStatus.PENDING_REVIEW) return "Choose approve or reject.";
        if (reviewer == null || reviewer.isBlank()) return "Enter the reviewer name.";

        if (decision == ReviewStatus.APPROVED) {
            if (duplicatesOf(invoice).stream().anyMatch(o -> o.getStatus() == ReviewStatus.APPROVED)) {
                return "Blocked: this invoice was already approved once. It cannot be approved again.";
            }
            if (!invoice.getIssueList().isEmpty() && (note == null || note.isBlank())) {
                return "This invoice has warnings. Write a note explaining why you approve it.";
            }
        }
        String cleanNote = note == null ? "" : note.trim();
        invoice.review(decision, InvoiceData.text(reviewer),
                cleanNote.length() > 1000 ? cleanNote.substring(0, 1000) : cleanNote);
        repository.save(invoice);
        return "Decision saved. No payment has been made by this system.";
    }

    private List<Invoice> duplicatesOf(Invoice invoice) {
        if (invoice.getInvoiceNumber() == null) return List.of();
        return repository.findByInvoiceNumberIgnoreCase(invoice.getInvoiceNumber()).stream()
                .filter(o -> !o.getId().equals(invoice.getId()))
                .filter(o -> o.getSupplierName() == null || invoice.getSupplierName() == null
                        || o.getSupplierName().equalsIgnoreCase(invoice.getSupplierName()))
                .toList();
    }
}
