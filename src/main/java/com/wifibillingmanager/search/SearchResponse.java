package com.wifibillingmanager.search;

import java.util.List;

import com.wifibillingmanager.customer.CustomerResponse;

public record SearchResponse(
        List<CustomerResponse> matchingCustomers,
        List<InvoiceSearchResult> matchingInvoices
) {
}
