# SmartDocs — Associate Developer — Early Careers: Vamshi Goud Chedurupalli

## The problem, in my words
Accounts payable teams review supplier PDF invoices before releasing money. Missing invoice numbers, wrong totals, duplicate submissions, future dates, high amounts, or suspicious payment wording can slip through if someone approves quickly. This app extracts text from PDFs with Apache PDFBox, runs rule checks, optionally cross-checks with Gemini, saves records in MySQL, and shows warnings so a human reviewer approves or rejects each invoice without ever making payments.

## Questions I asked (and the answers), and questions I'd still ask
- Clarified while building: no automatic payments; a duplicate of an approved invoice cannot be approved; rule checks work even without GEMINI_API_KEY.
- Questions I would still ask: exact currency, tax tolerance, and high-value thresholds in production; whether scanned PDFs need OCR; reviewer authentication and audit logging rules.

## Assumptions I made
- Input PDFs contain selectable/extractable text rather than scanned images.
- Reviewers enter their name manually on the review page without login/authentication in this version.
- Test PDFs in test-invoices use fictional supplier and invoice data.
- MySQL 8 runs locally with database smartdocs_invoice and password passed via DB_PASSWORD.

## What I built and how to run it
Built SmartDocs Invoice Verifier with Java 25, Spring Boot 4.2.0, Spring MVC, Spring Data JPA/Hibernate 7.4.15.Final, MySQL 8.0.46, Thymeleaf (index.html, invoice.html), Apache PDFBox, Jackson, and optional Gemini generateContent cross-check.
Run: create database smartdocs_invoice in MySQL 8, set DB_PASSWORD (and optional GEMINI_API_KEY), run .\mvnw.cmd spring-boot:run, and open http://localhost:8080.

## How I checked it works
- Inspected and dry-ran RuleExtractor, InvoiceChecker, InvoiceService, FieldMerger, GeminiExtractor, InvoiceController, Invoice, ReviewStatus, index.html, and invoice.html.
- Connected Spring Boot 4.2.0 to MySQL 8.0.46 on port 8080 and verified test uploads and review states on the dashboard (7 total invoices, 4 waiting for review, 6 with warnings across APPROVED, REJECTED, and PENDING_REVIEW states).

## How I used AI tools
Used AI as a coding and debugging collaborator to trace Java/Spring logic line by line, verify edge cases and review guards, troubleshoot Git and MySQL setup, and structure documentation while verifying builds, database connections, and UI behavior myself.

## What I'd do next with more time
- Add OCR support for scanned PDFs when extracted text is empty.
- Add automated unit and integration tests for RuleExtractor, InvoiceChecker, duplicate approval blocking, and controller endpoints.
- Add reviewer login, dashboard search/filtering, and configurable rule thresholds.

## Demo: [Add 3-5 minute demo video link before final submission]
