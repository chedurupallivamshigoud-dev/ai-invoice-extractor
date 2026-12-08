# Verification Log — SmartDocs Invoice Verifier

## Environment & Runtime Check
- Date: 2026-12-08
- Stack: Java 25.0.4.1, Spring Boot 4.2.0, Hibernate 7.4.15.Final, MySQL 8.0.46 (smartdocs_invoice), port 8080
- GEMINI_API_KEY set during run: False (rule-based extraction and rule checks active)

## Observed Dashboard Summary & Records
- Dashboard counters: 7 total invoices | 4 waiting for review | 6 with warnings
- ID 1 | Sunrise Office Supplies | INV-1001 | 11800.00 | 0 warnings | APPROVED
- ID 2 | Green Leaf Traders | (missing) | 4720.00 | 2 warnings | APPROVED
- ID 3 | Blue River Hardware | BR-77 | 12800.00 | 1 warning | REJECTED
- ID 4 | Sunrise Office Supplies | INV-1001 | 11800.00 | 1 warning | PENDING_REVIEW
- ID 5 | Quick Pay Services | QP-9 | 944000.00 | 6 warnings | PENDING_REVIEW
- ID 6 | Blue River Hardware | BR-77 | 12800.00 | 2 warnings | PENDING_REVIEW
- ID 7 | (missing) | (missing) | (missing) | 7 warnings | PENDING_REVIEW

## Test Invoice Scenarios (test-invoices/)
- 1-valid.pdf: Baseline valid invoice scenario.
- 2-missing-fields.pdf: Missing field handling scenario.
- 3-wrong-total.pdf: Total mismatch scenario.
- 4-duplicate.pdf: Duplicate invoice scenario.
- 5-suspicious.pdf: High-value, future-date, or suspicious-wording scenario.
