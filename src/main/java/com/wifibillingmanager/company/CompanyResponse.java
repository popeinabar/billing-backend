package com.wifibillingmanager.company;

import java.math.BigDecimal;

public record CompanyResponse(
        String id,
        String companyName,
        String gstNumber,
        String panNumber,
        String address,
        String phoneNumber,
        String email,
        String website,
        String upiId,
        String bankName,
        String accountHolderName,
        String accountNumber,
        String ifscCode,
        String invoicePrefix,
        BigDecimal gstPercentage,
        String logoPath,
        String qrCodePath
) {
}
