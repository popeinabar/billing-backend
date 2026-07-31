package com.wifibillingmanager.customer;

import java.util.List;

import com.wifibillingmanager.invoice.InvoiceResponse;

public record CustomerProfileResponse(
        CustomerResponse customer,
        List<InvoiceResponse> invoices
) {
}
