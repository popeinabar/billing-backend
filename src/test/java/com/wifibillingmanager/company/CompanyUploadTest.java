package com.wifibillingmanager.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.storage.StorageService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class CompanyUploadTest {

    @TempDir
    Path tempDir;

    @Test
    void uploadLogoSavesFileAndUpdatesCompany() {
        Company company = existingCompany();
        List<Company> saved = new ArrayList<>();

        CompanyRepository repo = companyRepo((proxy, method, args) -> {
            if (method.getName().equals("findAll")) return List.of(company);
            if (method.getName().equals("save")) { saved.add((Company) args[0]); return args[0]; }
            return null;
        });

        StorageService storageService = new StorageService(tempDir.toString());
        storageService.init();
        CompanyService service = new CompanyService(repo, storageService);

        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", new byte[]{1, 2, 3});
        UploadLogoResponse response = service.uploadLogo(file);

        assertThat(response.message()).isEqualTo("Logo uploaded successfully");
        assertThat(response.logoPath()).endsWith("company-logo.png");
        assertThat(saved.get(0).getLogoPath()).endsWith("company-logo.png");
    }

    @Test
    void uploadQrSavesFileAndUpdatesCompany() {
        Company company = existingCompany();
        List<Company> saved = new ArrayList<>();

        CompanyRepository repo = companyRepo((proxy, method, args) -> {
            if (method.getName().equals("findAll")) return List.of(company);
            if (method.getName().equals("save")) { saved.add((Company) args[0]); return args[0]; }
            return null;
        });

        StorageService storageService = new StorageService(tempDir.toString());
        storageService.init();
        CompanyService service = new CompanyService(repo, storageService);

        MockMultipartFile file = new MockMultipartFile("file", "qr.png", "image/png", new byte[]{4, 5, 6});
        UploadQrResponse response = service.uploadQr(file);

        assertThat(response.message()).isEqualTo("QR code uploaded successfully");
        assertThat(response.qrCodePath()).endsWith("company-qr.png");
        assertThat(saved.get(0).getQrCodePath()).endsWith("company-qr.png");
    }

    @Test
    void uploadLogoThrowsWhenNoCompanyExists() {
        CompanyRepository repo = companyRepo((proxy, method, args) -> {
            if (method.getName().equals("findAll")) return List.of();
            return null;
        });

        StorageService storageService = new StorageService(tempDir.toString());
        storageService.init();
        CompanyService service = new CompanyService(repo, storageService);

        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", new byte[]{1});
        assertThatThrownBy(() -> service.uploadLogo(file))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void uploadQrThrowsWhenNoCompanyExists() {
        CompanyRepository repo = companyRepo((proxy, method, args) -> {
            if (method.getName().equals("findAll")) return List.of();
            return null;
        });

        StorageService storageService = new StorageService(tempDir.toString());
        storageService.init();
        CompanyService service = new CompanyService(repo, storageService);

        MockMultipartFile file = new MockMultipartFile("file", "qr.png", "image/png", new byte[]{1});
        assertThatThrownBy(() -> service.uploadQr(file))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Company existingCompany() {
        Company c = new Company();
        c.setId("company-id");
        c.setCompanyName("Test Co");
        c.setGstNumber("GST123");
        c.setPanNumber("PAN123");
        c.setAddress("Addr");
        c.setPhoneNumber("9999999999");
        c.setEmail("test@test.com");
        c.setInvoicePrefix("INV");
        c.setGstPercentage(new BigDecimal("18"));
        return c;
    }

    private CompanyRepository companyRepo(InvocationHandler handler) {
        return CompanyRepository.class.cast(Proxy.newProxyInstance(
                CompanyRepository.class.getClassLoader(),
                new Class<?>[]{CompanyRepository.class},
                handler
        ));
    }
}
