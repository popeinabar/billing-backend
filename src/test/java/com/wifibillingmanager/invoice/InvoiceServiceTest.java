package com.wifibillingmanager.invoice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.wifibillingmanager.common.SequenceGeneratorService;
import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.company.Company;
import com.wifibillingmanager.company.CompanyRepository;
import com.wifibillingmanager.company.CompanyService;
import com.wifibillingmanager.storage.StorageService;
import com.wifibillingmanager.customer.Customer;
import com.wifibillingmanager.customer.CustomerRepository;

import org.junit.jupiter.api.Test;

class InvoiceServiceTest {

    @Test
    void createInvoiceStoresDueDateAndSnapshots() {
        CustomerRepository customerRepository = customerRepository((proxy, method, args) -> {
            if (method.getName().equals("findByCustomerId")) {
                return Optional.of(customer());
            }
            return defaultValue(method.getReturnType());
        });
        CompanyRepository companyRepository = companyRepository((proxy, method, args) -> {
            if (method.getName().equals("findAll")) {
                return List.of(company());
            }
            return defaultValue(method.getReturnType());
        });
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("save")) {
                return args[0];
            }
            return defaultValue(method.getReturnType());
        });
        SequenceGeneratorService sequenceGeneratorService = new SequenceGeneratorService(null) {
            @Override
            public long getNextSequence(String sequenceName) {
                return 1L;
            }
        };
        InvoiceService invoiceService = new InvoiceService(
                invoiceRepository,
                customerRepository,
                new CompanyService(companyRepository, noopStorageService()),
                sequenceGeneratorService
        );

        InvoiceResponse response = invoiceService.createInvoice(new InvoiceRequest(
                "CUS-000001",
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31),
                LocalDate.of(2026, 8, 10),
                AmountType.BEFORE_GST,
                new BigDecimal("1000"),
                "UPI"
        ));

        assertThat(response.invoiceNumber()).isEqualTo("NSPL-INV000001");
        assertThat(response.dueDate()).isEqualTo(LocalDate.of(2026, 8, 10));
        assertThat(response.customerSnapshot().getInternetSpeed()).isEqualTo("100 Mbps");
        assertThat(response.customerSnapshot().getExistingCustomerId()).isEqualTo("OLD-001");
        assertThat(response.companySnapshot().getCompanyName()).isEqualTo("Net Speed Pvt Ltd");
        assertThat(response.companySnapshot().getGstPercentage()).isEqualByComparingTo("18");
        assertThat(response.finalAmount()).isEqualByComparingTo("1180");
    }

    @Test
    void createInvoiceUsesCompanyInvoicePrefix() {
        CustomerRepository customerRepository = customerRepository((proxy, method, args) -> {
            if (method.getName().equals("findByCustomerId")) {
                return Optional.of(customer());
            }
            return defaultValue(method.getReturnType());
        });
        CompanyRepository companyRepository = companyRepository((proxy, method, args) -> {
            if (method.getName().equals("findAll")) {
                Company company = company();
                company.setInvoicePrefix("FASTNET");
                return List.of(company);
            }
            return defaultValue(method.getReturnType());
        });
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("save")) {
                return args[0];
            }
            return defaultValue(method.getReturnType());
        });
        SequenceGeneratorService sequenceGeneratorService = new SequenceGeneratorService(null) {
            @Override
            public long getNextSequence(String sequenceName) {
                return 42L;
            }
        };
        InvoiceService invoiceService = new InvoiceService(
                invoiceRepository,
                customerRepository,
                new CompanyService(companyRepository, noopStorageService()),
                sequenceGeneratorService
        );

        InvoiceResponse response = invoiceService.createInvoice(invoiceRequest());

        assertThat(response.invoiceNumber()).isEqualTo("FASTNET-INV000042");
    }

    @Test
    void createInvoiceFailsClearlyWhenCompanyProfileDoesNotExist() {
        CustomerRepository customerRepository = customerRepository((proxy, method, args) -> {
            if (method.getName().equals("findByCustomerId")) {
                return Optional.of(customer());
            }
            return defaultValue(method.getReturnType());
        });
        CompanyRepository companyRepository = companyRepository((proxy, method, args) -> {
            if (method.getName().equals("findAll")) {
                return List.of();
            }
            return defaultValue(method.getReturnType());
        });
        InvoiceService invoiceService = new InvoiceService(
                invoiceRepository((proxy, method, args) -> defaultValue(method.getReturnType())),
                customerRepository,
                new CompanyService(companyRepository, noopStorageService()),
                new SequenceGeneratorService(null)
        );

        assertThatThrownBy(() -> invoiceService.createInvoice(invoiceRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Company profile not found. Configure company profile before creating invoices.");
    }

    private Customer customer() {
        Customer customer = new Customer();
        customer.setCustomerId("CUS-000001");
        customer.setExistingCustomerId("OLD-001");
        customer.setConnectionId("CONN-001");
        customer.setName("Test Customer");
        customer.setAddress("Test Address");
        customer.setPhoneNumber("9999999999");
        customer.setInternetSpeed("100 Mbps");
        return customer;
    }

    private Company company() {
        Company company = new Company();
        company.setCompanyName("Net Speed Pvt Ltd");
        company.setGstNumber("27ABCDE1234F1Z5");
        company.setPanNumber("ABCDE1234F");
        company.setAddress("Company Address");
        company.setPhoneNumber("8888888888");
        company.setEmail("billing@example.com");
        company.setWebsite("https://example.com");
        company.setUpiId("net@upi");
        company.setBankName("Test Bank");
        company.setAccountHolderName("Net Speed Pvt Ltd");
        company.setAccountNumber("1234567890");
        company.setIfscCode("TEST0001234");
        company.setInvoicePrefix("NSPL");
        company.setGstPercentage(new BigDecimal("18"));
        company.setLogoPath("/logos/company.png");
        company.setQrCodePath("/qr/company.png");
        return company;
    }

    private InvoiceRequest invoiceRequest() {
        return new InvoiceRequest(
                "CUS-000001",
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31),
                LocalDate.of(2026, 8, 10),
                AmountType.BEFORE_GST,
                new BigDecimal("1000"),
                "UPI"
        );
    }

    private CustomerRepository customerRepository(InvocationHandler invocationHandler) {
        return proxy(CustomerRepository.class, invocationHandler);
    }

    private CompanyRepository companyRepository(InvocationHandler invocationHandler) {
        return proxy(CompanyRepository.class, invocationHandler);
    }

    private StorageService noopStorageService() {
        return new StorageService("target/test-storage") {
            @Override
            public void init() {}
        };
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
        if (returnType.equals(long.class)) {
            return 0L;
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
