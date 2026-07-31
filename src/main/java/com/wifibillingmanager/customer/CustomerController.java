package com.wifibillingmanager.customer;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity
                .created(URI.create("/api/customers/" + response.customerId()))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getCustomers(
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(customerService.getCustomers(search));
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerAutocompleteResponse>> searchCustomers(
            @RequestParam @NotBlank(message = "Search query is required") String query
    ) {
        return ResponseEntity.ok(customerService.searchCustomerAutocomplete(query));
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> getCustomerByCustomerId(
            @PathVariable String customerId
    ) {
        return ResponseEntity.ok(customerService.getCustomerByCustomerId(customerId));
    }

    @GetMapping("/{customerId}/profile")
    public ResponseEntity<CustomerProfileResponse> getCustomerProfile(
            @PathVariable String customerId
    ) {
        return ResponseEntity.ok(customerService.getCustomerProfile(customerId));
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String customerId,
            @Valid @RequestBody CustomerRequest request
    ) {
        return ResponseEntity.ok(customerService.updateCustomer(customerId, request));
    }
}
