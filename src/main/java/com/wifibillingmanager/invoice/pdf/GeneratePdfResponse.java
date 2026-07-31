package com.wifibillingmanager.invoice.pdf;

public record GeneratePdfResponse(
        String invoiceNumber,
        String pdfPath
) {
}
