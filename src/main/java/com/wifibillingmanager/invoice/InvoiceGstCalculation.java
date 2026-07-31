package com.wifibillingmanager.invoice;

import java.math.BigDecimal;

record InvoiceGstCalculation(
        BigDecimal gstPercentage,
        BigDecimal baseAmount,
        BigDecimal cgstAmount,
        BigDecimal sgstAmount,
        BigDecimal subTotal,
        BigDecimal roundOff,
        BigDecimal finalAmount
) {
}
