# CHANGELOG

## [1.1.0] - 2026-05-14

### Added
- New user role **VIEWER** with read-only access to transactions, postings, and reports.
- **Refresh Token** mechanism in `AuthController` and automatic frontend retry on 401 status.
- **Device-to-Account Binding** management UI and REST endpoint for Administrators.
- **NotificationService** using Spring Mail to send alerts on critical errors (imported registry failure, missing accounts, etc.).
- **Loading Spinner** in the UI for all API requests.
- **Unit Tests**:
  - `CardMaskingServiceTest`: verified card masking logic.
  - `CurrencyRateServiceTest`: verified exchange rate fallback logic.
- **Dockerfile** for containerized deployment.
- Grand total in KGS added to PDF reports.

### Changed
- **Improved PDF Reports**: switched to `PdfPTable` for a cleaner, professional look with currency and device summaries.
- **Mock Registry Client**: added support for pagination and generation of large datasets (up to 1500 records).
- **Date Range Validation**: added check `from <= to` in report generation.

### Fixed
- **Transit Account Fallback**: missing transit accounts no longer crash the registry processing; affected transactions are marked as `FAILED` and an alert is sent.
- **Validation**: added `@Positive` constraint for transaction amounts in registry imports.
- **Security**: updated `SecurityConfig` and controller `@PreAuthorize` annotations to support the new `VIEWER` role and secure new endpoints.
