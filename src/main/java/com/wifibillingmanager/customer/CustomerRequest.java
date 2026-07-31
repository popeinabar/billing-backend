package com.wifibillingmanager.customer;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank(message = "Customer ID is required")
        @Size(max = 50, message = "Customer ID must be 50 characters or fewer")
        String customerId,

        @NotBlank(message = "Connection ID is required")
        @Size(max = 50, message = "Connection ID must be 50 characters or fewer")
        String connectionId,

        @NotBlank(message = "Customer name is required")
        @Size(max = 120, message = "Customer name must be 120 characters or fewer")
        String name,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9+\\-()\\s]{7,20}$", message = "Phone number format is invalid")
        String phoneNumber,

        @NotBlank(message = "Address is required")
        @Size(max = 500, message = "Address must be 500 characters or fewer")
        String address,

        @NotBlank(message = "Internet speed is required")
        @Size(max = 120, message = "Internet speed must be 120 characters or fewer")
        String internetSpeed,

        @NotNull(message = "Default amount is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Default amount must be greater than zero")
        BigDecimal defaultAmount,

        @NotNull(message = "Customer status is required")
        CustomerStatus status
) {
}
