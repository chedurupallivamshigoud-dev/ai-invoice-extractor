# SmartDocs Invoice Verifier

Checks supplier invoices (PDF) before payment. **It never makes payments**; a person approves or rejects every invoice.

## Features
- PDF upload and text extraction (Apache PDFBox)
- Field extraction by rules, cross-checked with Gemini when a key is set
- Checks: missing fields, subtotal + tax = total, line items, duplicates, suspicious wording, future date, high value
- Dashboard and human review; a duplicate of an approved invoice cannot be approved

## Run
Requires Java 25 and MySQL 8 with a database named `smartdocs_invoice`.
Set `DB_PASSWORD` (required) and `GEMINI_API_KEY` (optional), then run `mvnw.cmd spring-boot:run` and open http://localhost:8080

## Test invoices (fictional), upload in this order
| File | Expected result |
|---|---|
| 1-valid | No rule warnings |
| 2-missing-fields | Missing invoice number and tax |
| 3-wrong-total | Total mismatch |
| 4-duplicate | Possible duplicate of the first record |
| 5-suspicious | High value, future date, risky wording |

## Limitations
- No login: the reviewer name is typed, not verified.
- No OCR for scanned PDFs.
- Rules expect labelled fields such as `Total: 100.00`.
- With a Gemini key set, invoice text is sent to Google. Use only fictional data for testing.
