package com.wifibillingmanager.invoice;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class InvoiceGstCalculatorTest {

    @Test
    void calculatesGstWhenAmountIsBeforeGst() {
        InvoiceGstCalculation calculation = InvoiceGstCalculator.calculate(
                AmountType.BEFORE_GST,
                new BigDecimal("1000")
        );

        assertThat(calculation.gstPercentage()).isEqualByComparingTo("18");
        assertThat(calculation.baseAmount()).isEqualByComparingTo("1000.00");
        assertThat(calculation.cgstAmount()).isEqualByComparingTo("90.00");
        assertThat(calculation.sgstAmount()).isEqualByComparingTo("90.00");
        assertThat(calculation.subTotal()).isEqualByComparingTo("1180.00");
        assertThat(calculation.roundOff()).isEqualByComparingTo("0.00");
        assertThat(calculation.finalAmount()).isEqualByComparingTo("1180");
    }

    @Test
    void calculatesGstWhenAmountIncludesGst() {
        InvoiceGstCalculation calculation = InvoiceGstCalculator.calculate(
                AmountType.INCLUDING_GST,
                new BigDecimal("1180")
        );

        assertThat(calculation.gstPercentage()).isEqualByComparingTo("18");
        assertThat(calculation.baseAmount()).isEqualByComparingTo("1000.00");
        assertThat(calculation.cgstAmount()).isEqualByComparingTo("90.00");
        assertThat(calculation.sgstAmount()).isEqualByComparingTo("90.00");
        assertThat(calculation.subTotal()).isEqualByComparingTo("1180.00");
        assertThat(calculation.roundOff()).isEqualByComparingTo("0.00");
        assertThat(calculation.finalAmount()).isEqualByComparingTo("1180");
    }

    @Test
    void calculatesRoundOffForFractionalSubTotal() {
        InvoiceGstCalculation calculation = InvoiceGstCalculator.calculate(
                AmountType.BEFORE_GST,
                new BigDecimal("799")
        );

        assertThat(calculation.baseAmount()).isEqualByComparingTo("799.00");
        assertThat(calculation.cgstAmount()).isEqualByComparingTo("71.91");
        assertThat(calculation.sgstAmount()).isEqualByComparingTo("71.91");
        assertThat(calculation.subTotal()).isEqualByComparingTo("942.82");
        assertThat(calculation.roundOff()).isEqualByComparingTo("0.18");
        assertThat(calculation.finalAmount()).isEqualByComparingTo("943");
    }
}
