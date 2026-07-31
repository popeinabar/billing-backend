package com.wifibillingmanager.customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.wifibillingmanager.common.SequenceGeneratorService;
import com.wifibillingmanager.invoice.AmountType;
import com.wifibillingmanager.invoice.Invoice;
import com.wifibillingmanager.invoice.InvoiceRepository;

import org.junit.jupiter.api.Test;

class CustomerServiceTest {

    @Test
    void searchCustomerAutocompleteReturnsLightweightCustomers() {
        Customer customer = customer();
        CustomerRepository customerRepository = customerRepository((proxy, method, args) -> {
            if (method.getName().equals("searchCustomers")) {
                return List.of(customer);
            }
            return defaultValue(method.getReturnType());
        });
        CustomerService customerService = new CustomerService(
                customerRepository,
                invoiceRepository((proxy, method, args) -> defaultValue(method.getReturnType())),
                new SequenceGeneratorService(null)
        );

        List<CustomerAutocompleteResponse> responses = customerService.searchCustomerAutocomplete("test");

        assertThat(responses).hasSize(1);
        assertThat(responses.getFirst()).isEqualTo(new CustomerAutocompleteResponse(
                "CUS-000001",
                "Test Customer",
                "9999999999",
                "Test Address"
        ));
    }

    @Test
    void getCustomerProfileReturnsCustomerDetailsAndInvoices() {
        Customer customer = customer();
        Invoice invoice = invoice();
        CustomerRepository customerRepository = customerRepository((proxy, method, args) -> {
            if (method.getName().equals("findByCustomerId")) {
                return Optional.of(customer);
            }
            return defaultValue(method.getReturnType());
        });
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByCustomerIdOrderByInvoiceDateDesc")) {
                return List.of(invoice);
            }
            return defaultValue(method.getReturnType());
        });
        CustomerService customerService = new CustomerService(
                customerRepository,
                invoiceRepository,
                new SequenceGeneratorService(null)
        );

        CustomerProfileResponse response = customerService.getCustomerProfile("CUS-000001");

        assertThat(response.customer().customerId()).isEqualTo("CUS-000001");
        assertThat(response.customer().name()).isEqualTo("Test Customer");
        assertThat(response.invoices()).hasSize(1);
        assertThat(response.invoices().getFirst().invoiceNumber()).isEqualTo("NSPL-INV000001");
        assertThat(response.invoices().getFirst().finalAmount()).isEqualByComparingTo("1180");
    }

    private Customer customer() {
        Customer customer = new Customer();
        customer.setId("mongo-id");
        customer.setCustomerId("CUS-000001");
        customer.setExistingCustomerId("OLD-001");
        customer.setConnectionId("CONN-001");
        customer.setName("Test Customer");
        customer.setPhoneNumber("9999999999");
        customer.setAddress("Test Address");
        customer.setInternetSpeed("100 Mbps");
        customer.setDefaultAmount(new BigDecimal("799"));
        customer.setStatus(CustomerStatus.ACTIVE);
        return customer;
    }

    private Invoice invoice() {
        Invoice invoice = new Invoice();
        invoice.setId("invoice-id");
        invoice.setInvoiceNumber("NSPL-INV000001");
        invoice.setInvoiceDate(LocalDate.of(2026, 7, 2));
        invoice.setCustomerId("CUS-000001");
        invoice.setBillingStartDate(LocalDate.of(2026, 7, 1));
        invoice.setBillingEndDate(LocalDate.of(2026, 7, 31));
        invoice.setAmountType(AmountType.BEFORE_GST);
        invoice.setAmount(new BigDecimal("1000"));
        invoice.setGstPercentage(new BigDecimal("18"));
        invoice.setBaseAmount(new BigDecimal("1000.00"));
        invoice.setCgstAmount(new BigDecimal("90.00"));
        invoice.setSgstAmount(new BigDecimal("90.00"));
        invoice.setSubTotal(new BigDecimal("1180.00"));
        invoice.setRoundOff(new BigDecimal("0.00"));
        invoice.setFinalAmount(new BigDecimal("1180"));
        invoice.setPaymentMode("UPI");
        return invoice;
    }

    private CustomerRepository customerRepository(InvocationHandler invocationHandler) {
        return proxy(CustomerRepository.class, invocationHandler);
    }

    private InvoiceRepository invoiceRepository(InvocationHandler invocationHandler) {
        return proxy(InvoiceRepository.class, invocationHandler);
    }

    private <T> T proxy(Class<T> type, InvocationHandler invocationHandler) {
        return type.cast(Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                invocationHandler
        ));
    }

    private Object defaultValue(Class<?> returnType) {
        if (returnType.equals(boolean.class)) {
            return false;
        }
        if (returnType.equals(Optional.class)) {
            return Optional.empty();
        }
        if (returnType.equals(List.class)) {
            return List.of();
        }
        return null;
    }
}
