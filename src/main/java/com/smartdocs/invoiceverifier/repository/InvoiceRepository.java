package com.smartdocs.invoiceverifier.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartdocs.invoiceverifier.model.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findAllByOrderByIdDesc();

    List<Invoice> findByInvoiceNumberIgnoreCase(String invoiceNumber);
}
