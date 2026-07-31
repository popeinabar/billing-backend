package com.wifibillingmanager.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.wifibillingmanager.company.CompanySnapshot;

public record InvoiceResponse(
        String id,
        String invoiceNumber,
        LocalDate invoiceDate,
        String customerId,
        CustomerSnapshot customerSnapshot,
        CompanySnapshot companySnapshot,
        LocalDate billingStartDate,
        LocalDate billingEndDate,
        LocalDate dueDate,
        AmountType amountType,
        BigDecimal amount,
        BigDecimal gstPercentage,
        BigDecimal baseAmount,
        BigDecimal cgstAmount,
        BigDecimal sgstAmount,
        BigDecimal subTotal,
        BigDecimal roundOff,
        BigDecimal finalAmount,
        String paymentMode,
        String status,
        String pdfPath
) {
}
