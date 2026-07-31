package com.wifibillingmanager.search;

import java.util.List;

import com.wifibillingmanager.customer.CustomerResponse;
import com.wifibillingmanager.customer.CustomerService;

import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final CustomerService customerService;

    public SearchService(CustomerService customerService) {
        this.customerService = customerService;
    }

    public SearchResponse search(String query) {
        List<CustomerResponse> matchingCustomers = customerService.searchCustomers(query);

        return new SearchResponse(
                matchingCustomers,
                List.of()
        );
    }
}
