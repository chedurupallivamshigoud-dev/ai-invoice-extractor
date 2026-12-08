package com.smartdocs.invoiceverifier.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "verified_invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String invoiceNumber;
    private String supplierName;
    private LocalDate invoiceDate;

    @Column(precision = 19, scale = 2)
    private BigDecimal subtotal;
    @Column(precision = 19, scale = 2)
    private BigDecimal tax;
    @Column(precision = 19, scale = 2)
    private BigDecimal total;

    @Column(length = 4000)
    private String issues = "";

    private String extractionMethod;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ReviewStatus status = ReviewStatus.PENDING_REVIEW;

    private String reviewer;
    @Column(length = 1000)
    private String reviewNote;
    private LocalDateTime reviewedAt;
    private LocalDateTime uploadedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDate invoiceDate) { this.invoiceDate = invoiceDate; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getExtractionMethod() { return extractionMethod; }
    public void setExtractionMethod(String extractionMethod) { this.extractionMethod = extractionMethod; }
    public ReviewStatus getStatus() { return status; }
    public String getReviewer() { return reviewer; }
    public String getReviewNote() { return reviewNote; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }

    public void setIssueList(List<String> list) {
        String joined = String.join("\n", list);
        this.issues = joined.length() > 4000 ? joined.substring(0, 4000) : joined;
    }

    public List<String> getIssueList() {
        return issues == null || issues.isEmpty() ? List.of() : List.of(issues.split("\n"));
    }

    public void review(ReviewStatus decision, String reviewerName, String note) {
        this.status = decision;
        this.reviewer = reviewerName;
        this.reviewNote = note;
        this.reviewedAt = LocalDateTime.now();
    }
}
