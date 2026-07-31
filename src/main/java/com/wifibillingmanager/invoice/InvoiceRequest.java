package com.wifibillingmanager.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InvoiceRequest(
        @NotBlank(message = "Customer ID is required")
        @Size(max = 50, message = "Customer ID must be 50 characters or fewer")
        String customerId,

        @NotNull(message = "Billing start date is required")
        LocalDate billingStartDate,

        @NotNull(message = "Billing end date is required")
        LocalDate billingEndDate,

        @NotNull(message = "Due date is required")
        LocalDate dueDate,

        @NotNull(message = "Amount type is required")
        AmountType amountType,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Payment mode is required")
        @Size(max = 50, message = "Payment mode must be 50 characters or fewer")
        String paymentMode
) {
}
