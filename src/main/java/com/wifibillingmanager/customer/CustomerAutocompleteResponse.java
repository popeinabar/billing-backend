package com.wifibillingmanager.customer;

public record CustomerAutocompleteResponse(
        String customerId,
        String name,
        String phoneNumber,
        String address
) {
}
