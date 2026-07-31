package com.wifibillingmanager.customer;

import java.math.BigDecimal;
import java.time.Instant;

public record CustomerResponse(
        String id,
        String customerId,
        String connectionId,
        String name,
        String phoneNumber,
        String address,
        String internetSpeed,
        BigDecimal defaultAmount,
        CustomerStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
