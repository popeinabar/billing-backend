package com.wifibillingmanager.company;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompanyRequest(
        @NotBlank(message = "Company name is required")
        @Size(max = 160, message = "Company name must be 160 characters or fewer")
        String companyName,

        @NotBlank(message = "GST number is required")
        @Size(max = 30, message = "GST number must be 30 characters or fewer")
        String gstNumber,

        @NotBlank(message = "PAN number is required")
        @Size(max = 20, message = "PAN number must be 20 characters or fewer")
        String panNumber,

        @NotBlank(message = "Address is required")
        @Size(max = 500, message = "Address must be 500 characters or fewer")
        String address,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9+\\-()\\s]{7,20}$", message = "Phone number format is invalid")
        String phoneNumber,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        @Size(max = 160, message = "Email must be 160 characters or fewer")
        String email,

        @Size(max = 160, message = "Website must be 160 characters or fewer")
        String website,

        @NotBlank(message = "UPI ID is required")
        @Size(max = 120, message = "UPI ID must be 120 characters or fewer")
        String upiId,

        @NotBlank(message = "Bank name is required")
        @Size(max = 120, message = "Bank name must be 120 characters or fewer")
        String bankName,

        @NotBlank(message = "Account holder name is required")
        @Size(max = 160, message = "Account holder name must be 160 characters or fewer")
        String accountHolderName,

        @NotBlank(message = "Account number is required")
        @Size(max = 50, message = "Account number must be 50 characters or fewer")
        String accountNumber,

        @NotBlank(message = "IFSC code is required")
        @Size(max = 30, message = "IFSC code must be 30 characters or fewer")
        String ifscCode,

        @NotBlank(message = "Invoice prefix is required")
        @Size(max = 30, message = "Invoice prefix must be 30 characters or fewer")
        String invoicePrefix,

        @NotNull(message = "GST percentage is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "GST percentage must be greater than zero")
        BigDecimal gstPercentage,

        @Size(max = 500, message = "Logo path must be 500 characters or fewer")
        String logoPath,

        @Size(max = 500, message = "QR code path must be 500 characters or fewer")
        String qrCodePath
) {
}
