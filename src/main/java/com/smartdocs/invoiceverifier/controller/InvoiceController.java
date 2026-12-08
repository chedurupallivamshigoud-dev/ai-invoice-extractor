package com.smartdocs.invoiceverifier.controller;

import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartdocs.invoiceverifier.model.Invoice;
import com.smartdocs.invoiceverifier.model.ReviewStatus;
import com.smartdocs.invoiceverifier.service.InvoiceService;

@Controller
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        var invoices = service.all();
        model.addAttribute("invoices", invoices);
        model.addAttribute("pending", invoices.stream()
                .filter(i -> i.getStatus() == ReviewStatus.PENDING_REVIEW).count());
        model.addAttribute("flagged", invoices.stream()
                .filter(i -> !i.getIssueList().isEmpty()).count());
        return "index";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file, RedirectAttributes redirect) throws IOException {
        byte[] bytes = file.getBytes();
        // A real PDF file always starts with the characters %PDF
        if (bytes.length < 4 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F') {
            redirect.addFlashAttribute("message", "Please upload a valid PDF file.");
            return "redirect:/";
        }

        String text;
        try (PDDocument document = Loader.loadPDF(bytes)) {
            text = new PDFTextStripper().getText(document);
        } catch (IOException e) {
            redirect.addFlashAttribute("message", "Could not read this PDF. It may be damaged or password protected.");
            return "redirect:/";
        }
        if (text.isBlank()) {
            redirect.addFlashAttribute("message", "No text found. This may be a scanned PDF. Review it manually.");
            return "redirect:/";
        }

        Invoice saved = service.process(file.getOriginalFilename(), text);
        return "redirect:/invoices/" + saved.getId();
    }

    @GetMapping("/invoices/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        var invoice = service.find(id);
        if (invoice.isEmpty()) return "redirect:/";
        model.addAttribute("invoice", invoice.get());
        return "invoice";
    }

    @PostMapping("/invoices/{id}/review")
    public String review(@PathVariable("id") Long id,
                         @RequestParam("decision") ReviewStatus decision,
                         @RequestParam("reviewer") String reviewer,
                         @RequestParam(value = "note", required = false) String note,
                         RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", service.review(id, decision, reviewer, note));
        return "redirect:/invoices/" + id;
    }
}
