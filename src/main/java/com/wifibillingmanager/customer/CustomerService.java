package com.wifibillingmanager.customer;

import java.util.List;
import java.util.regex.Pattern;

import com.wifibillingmanager.common.DuplicateResourceException;
import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.invoice.InvoiceMapper;
import com.wifibillingmanager.invoice.InvoiceRepository;

import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;

    public CustomerService(
            CustomerRepository customerRepository,
            InvoiceRepository invoiceRepository
    ) {
        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByCustomerId(request.customerId())) {
            throw new DuplicateResourceException("Customer ID already exists: " + request.customerId());
        }
        if (customerRepository.existsByConnectionId(request.connectionId())) {
            throw new DuplicateResourceException("Connection ID already exists: " + request.connectionId());
        }

        Customer customer = new Customer();
        customer.setCustomerId(request.customerId().trim());
        applyRequest(customer, request);

        return toResponse(customerRepository.save(customer));
    }

    public List<CustomerResponse> getCustomers(String search) {
        List<Customer> customers = isBlank(search)
                ? customerRepository.findAll()
                : customerRepository.searchCustomers(Pattern.quote(search.trim()));

        return customers.stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CustomerResponse> searchCustomers(String query) {
        if (isBlank(query)) {
            return List.of();
        }

        return customerRepository.searchCustomers(Pattern.quote(query.trim()))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CustomerAutocompleteResponse> searchCustomerAutocomplete(String query) {
        if (isBlank(query)) {
            return List.of();
        }

        return customerRepository.searchCustomers(Pattern.quote(query.trim()))
                .stream()
                .map(this::toAutocompleteResponse)
                .toList();
    }

    public CustomerResponse getCustomerByCustomerId(String customerId) {
        return customerRepository.findByCustomerId(customerId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
    }

    public CustomerProfileResponse getCustomerProfile(String customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));

        return new CustomerProfileResponse(
                toResponse(customer),
                invoiceRepository.findByCustomerIdOrderByInvoiceDateDesc(customerId)
                        .stream()
                        .map(InvoiceMapper::toResponse)
                        .toList()
        );
    }

    public CustomerResponse updateCustomer(String customerId, CustomerRequest request) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));

        if (!customer.getCustomerId().equals(request.customerId())) {
            if (customerRepository.existsByCustomerId(request.customerId())) {
                throw new DuplicateResourceException("Customer ID already exists: " + request.customerId());
            }
            customer.setCustomerId(request.customerId().trim());
        }

        customerRepository.findByConnectionId(request.connectionId())
                .filter(existing -> !existing.getCustomerId().equals(customerId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Connection ID already exists: " + request.connectionId());
                });

        applyRequest(customer, request);
        return toResponse(customerRepository.save(customer));
    }

    private void applyRequest(Customer customer, CustomerRequest request) {
        customer.setConnectionId(request.connectionId().trim());
        customer.setName(request.name().trim());
        customer.setPhoneNumber(request.phoneNumber().trim());
        customer.setAddress(request.address().trim());
        customer.setInternetSpeed(request.internetSpeed().trim());
        customer.setDefaultAmount(request.defaultAmount());
        customer.setStatus(request.status());
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getCustomerId(),
                customer.getConnectionId(),
                customer.getName(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getInternetSpeed(),
                customer.getDefaultAmount(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    private CustomerAutocompleteResponse toAutocompleteResponse(Customer customer) {
        return new CustomerAutocompleteResponse(
                customer.getCustomerId(),
                customer.getName(),
                customer.getPhoneNumber(),
                customer.getAddress()
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
