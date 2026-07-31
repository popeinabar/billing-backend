package com.wifibillingmanager.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class InvoiceGstCalculator {

    private static final BigDecimal GST_PERCENTAGE = new BigDecimal("18");
    private static final BigDecimal CGST_RATE = new BigDecimal("0.09");
    private static final BigDecimal SGST_RATE = new BigDecimal("0.09");
    private static final BigDecimal GST_DIVISOR = new BigDecimal("1.18");

    private InvoiceGstCalculator() {
    }

    static InvoiceGstCalculation calculate(AmountType amountType, BigDecimal amount) {
        BigDecimal baseAmount = switch (amountType) {
            case BEFORE_GST -> money(amount);
            case INCLUDING_GST -> money(amount.divide(GST_DIVISOR, 6, RoundingMode.HALF_UP));
        };
        BigDecimal cgstAmount = money(baseAmount.multiply(CGST_RATE));
        BigDecimal sgstAmount = money(baseAmount.multiply(SGST_RATE));
        BigDecimal subTotal = money(baseAmount.add(cgstAmount).add(sgstAmount));
        BigDecimal finalAmount = subTotal.setScale(0, RoundingMode.HALF_UP);
        BigDecimal roundOff = money(finalAmount.subtract(subTotal));

        return new InvoiceGstCalculation(
                GST_PERCENTAGE,
                baseAmount,
                cgstAmount,
                sgstAmount,
                subTotal,
                roundOff,
                finalAmount
        );
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
