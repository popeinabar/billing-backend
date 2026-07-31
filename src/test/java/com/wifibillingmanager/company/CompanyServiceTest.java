package com.wifibillingmanager.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.wifibillingmanager.common.DuplicateResourceException;
import com.wifibillingmanager.storage.StorageService;

import org.junit.jupiter.api.Test;

class CompanyServiceTest {

    @Test
    void createCompanyRejectsDuplicateProfile() {
        CompanyRepository companyRepository = companyRepository((proxy, method, args) -> {
            if (method.getName().equals("count")) {
                return 1L;
            }
            return defaultValue(method.getReturnType());
        });
        CompanyService companyService = new CompanyService(companyRepository, noopStorageService());

        assertThatThrownBy(() -> companyService.createCompany(request()))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Company profile already exists");
    }

    @Test
    void createCompanyStoresSingletonProfile() {
        List<Company> companies = new ArrayList<>();
        CompanyRepository companyRepository = companyRepository((proxy, method, args) -> {
            if (method.getName().equals("count")) {
                return (long) companies.size();
            }
            if (method.getName().equals("save")) {
                Company company = (Company) args[0];
                company.setId("company-id");
                companies.add(company);
                return company;
            }
            return defaultValue(method.getReturnType());
        });
        CompanyService companyService = new CompanyService(companyRepository, noopStorageService());

        CompanyResponse response = companyService.createCompany(request());

        assertThat(response.id()).isEqualTo("company-id");
        assertThat(response.companyName()).isEqualTo("Net Speed Pvt Ltd");
        assertThat(response.invoicePrefix()).isEqualTo("NSPL");
        assertThat(response.gstPercentage()).isEqualByComparingTo("18");
    }

    private CompanyRequest request() {
        return new CompanyRequest(
                "Net Speed Pvt Ltd",
                "27ABCDE1234F1Z5",
                "ABCDE1234F",
                "Company Address",
                "9999999999",
                "billing@example.com",
                "https://example.com",
                "net@upi",
                "Test Bank",
                "Net Speed Pvt Ltd",
                "1234567890",
                "TEST0001234",
                "NSPL",
                new BigDecimal("18"),
                "/logos/company.png",
                "/qr/company.png"
        );
    }

    private StorageService noopStorageService() {
        return new StorageService("target/test-storage") {
            @Override
            public void init() {}
        };
    }

    private CompanyRepository companyRepository(InvocationHandler invocationHandler) {
        return CompanyRepository.class.cast(Proxy.newProxyInstance(
                CompanyRepository.class.getClassLoader(),
                new Class<?>[]{CompanyRepository.class},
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
