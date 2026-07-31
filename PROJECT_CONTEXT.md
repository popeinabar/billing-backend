# WiFi Billing Manager

## Project Overview

WiFi Billing Manager is a production-ready billing system for a local Internet Service Provider (ISP).

The existing workflow is completely manual:

- Customer details are maintained manually.
- Every month an old PDF invoice is opened.
- Customer details are manually edited.
- Invoice numbers are manually changed.
- The edited PDF is saved and shared.

The goal of this project is to automate the complete billing workflow while keeping the invoice layout identical to the existing company invoice.

---

# Technology Stack

## Backend

- Java 21+
- Spring Boot 3
- Spring Data MongoDB
- Maven
- Thymeleaf
- Bean Validation
- JUnit 5

## Database

- MongoDB

## Frontend (Planned)

- React
- Tailwind CSS

## PDF Generation (Planned)

- HTML
- CSS
- Thymeleaf
- OpenHTMLToPDF

---

# Architecture Philosophy

The application follows a clean layered architecture.

Controllers

↓

Services

↓

Repositories

↓

MongoDB

Business logic must always stay inside the Service layer.

Controllers should remain thin.

Repositories should only communicate with MongoDB.

DTOs should always be used instead of exposing database entities.

---

# Customer Module

Customer fields

- customerId
- existingCustomerId
- connectionId
- name
- phoneNumber
- address
- internetSpeed
- defaultAmount
- status
- createdAt
- updatedAt

Customer IDs are generated automatically.

Example

CUS-000001

CUS-000002

Customer IDs

- Never change
- Never repeat
- Are generated using MongoDB sequence collection

existingCustomerId stores IDs from the old manual system.

---

# Company Module

There is only ONE company profile.

The company profile stores:

- companyName
- gstNumber
- panNumber
- address
- phoneNumber
- email
- website
- upiId
- bankName
- accountHolderName
- accountNumber
- ifscCode
- invoicePrefix
- gstPercentage
- logoPath
- qrCodePath

Rules

- Only one company profile exists.
- POST is allowed only once.
- DELETE is intentionally not supported.
- Company information is snapshotted into every invoice.

---

# Invoice Module

Invoices are immutable business documents.

An invoice stores

- invoiceNumber
- customerId
- customerSnapshot
- companySnapshot
- invoiceDate
- dueDate
- billingStartDate
- billingEndDate
- amountType
- amount
- baseAmount
- cgstAmount
- sgstAmount
- gstPercentage
- subTotal
- roundOff
- finalAmount
- paymentMode

Invoices never change after creation.

---

# Invoice Number

Format

<InvoicePrefix>-INV000001

Examples

NSPL-INV000001

FASTNET-INV000001

ABCNET-INV000001

InvoicePrefix comes from Company Profile.

Sequence is generated using MongoDB.

---

# GST Rules

GST Percentage

18%

Split

CGST = 9%

SGST = 9%

Invoice supports two input modes.

BEFORE_GST

INCLUDING_GST

Backend calculates

- Base Amount
- CGST
- SGST
- Subtotal
- Round Off
- Final Amount

Frontend should disable one amount field while the other is being edited.

---

# Snapshot Philosophy

Invoices are legal documents.

Old invoices must never change.

Whenever an invoice is created

Customer

↓

CustomerSnapshot

Company

↓

CompanySnapshot

↓

Stored permanently inside Invoice

If customer information changes later

Old invoices remain unchanged.

If company GST changes

Old invoices remain unchanged.

---

# Customer Search

Search supports

- Customer Name
- Customer ID
- Existing Customer ID
- Connection ID
- Phone Number

Autocomplete returns lightweight customer data.

Customer Profile returns

- Complete customer information
- Complete invoice history

Invoice history supports

- View
- Download
- Share
- Use As Template

---

# Invoice Creation Workflows

## Existing Customer

Search customer

↓

Auto-fill details

↓

Enter billing information

↓

Generate Invoice

---

## Create Invoice From Previous Invoice

Open previous invoice

↓

Use As Template

↓

Copy

- Customer
- Address
- Plan
- Internet Speed
- Amount

Do not copy

- Invoice Number
- Invoice Date
- Due Date

Generate new invoice.

---

## New Customer + Invoice

If customer is not found

↓

Create Customer

↓

Generate Invoice

---

## Add Customer Only

Customer can be added without creating an invoice.

---

# Invoice Rendering Pipeline

MongoDB

↓

Invoice

↓

InvoiceViewModel

↓

Thymeleaf HTML

↓

HTML Preview

↓

OpenHTMLToPDF

↓

PDF

HTML template is the single source of truth.

The generated PDF should visually match the HTML preview.

Never edit existing PDF files.

---

# Development Rules

- Keep code production ready.
- Use DTOs.
- Add validation.
- Add proper exception handling.
- Never expose Mongo entities directly.
- Keep controllers thin.
- Keep business logic inside services.
- Never duplicate business logic.
- Never duplicate GST calculations.
- Frontend must not perform GST calculations.
- Invoice HTML must be reusable for PDF generation.

---

# Current Status

Completed

✅ Customer Module

✅ Company Module

✅ Invoice Module

✅ Customer Search

✅ Customer Profile

✅ Invoice History

✅ GST Calculator

✅ Customer Snapshot

✅ Company Snapshot

✅ Invoice HTML Rendering

✅ Global Exception Handling

✅ Validation

In Progress

- Production Invoice HTML
- PDF Generation

Planned

- React Frontend
- Dashboard
- Invoice Download
- Invoice Sharing
- Reports
- Backup & Restore
- Authentication (Optional)

---

# Deferred Features

These are intentionally postponed.

- Extra Charges
- Discounts
- Payment Status
- Partial Payments
- WhatsApp Integration
- Email Integration
- SMS Integration
- Multi Company Support
- Invoice Editing