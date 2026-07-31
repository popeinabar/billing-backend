package com.wifibillingmanager.invoice;

public final class InvoiceMapper {

    private InvoiceMapper() {
    }

    public static InvoiceResponse toResponse(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(),
                invoice.getCustomerId(),
                invoice.getCustomerSnapshot(),
                invoice.getCompanySnapshot(),
                invoice.getBillingStartDate(),
                invoice.getBillingEndDate(),
                invoice.getDueDate(),
                invoice.getAmountType(),
                invoice.getAmount(),
                invoice.getGstPercentage(),
                invoice.getBaseAmount(),
                invoice.getCgstAmount(),
                invoice.getSgstAmount(),
                invoice.getSubTotal(),
                invoice.getRoundOff(),
                invoice.getFinalAmount(),
                invoice.getPaymentMode(),
                invoice.getStatus() != null ? invoice.getStatus() : "PENDING",
                invoice.getPdfPath()
        );
    }
}
