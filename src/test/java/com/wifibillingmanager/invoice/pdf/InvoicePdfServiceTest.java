package com.wifibillingmanager.invoice.pdf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.company.CompanyRepository;
import com.wifibillingmanager.company.CompanySnapshot;
import com.wifibillingmanager.invoice.CustomerSnapshot;
import com.wifibillingmanager.invoice.Invoice;
import com.wifibillingmanager.invoice.InvoiceRepository;
import com.wifibillingmanager.invoice.render.InvoiceRenderService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

class InvoicePdfServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void generatePdfCreatesPdfFileAndPersistsPdfPath() throws Exception {
        Invoice invoice = invoice();
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByInvoiceNumber")) {
                return Optional.of(invoice);
            }
            if (method.getName().equals("save")) {
                return args[0];
            }
            return defaultValue(method.getReturnType());
        });

        InvoicePdfService pdfService = new InvoicePdfService(
                renderService(invoiceRepository),
                invoiceRepository,
                tempDir.toString()
        );

        GeneratePdfResponse response = pdfService.generatePdf("NSPL-INV000001");

        assertThat(response.invoiceNumber()).isEqualTo("NSPL-INV000001");
        assertThat(response.pdfPath()).endsWith("NSPL-INV000001.pdf");
        assertThat(Files.exists(Path.of(response.pdfPath()))).isTrue();
        assertThat(Files.size(Path.of(response.pdfPath()))).isGreaterThan(0);
        assertThat(invoice.getPdfPath()).isEqualTo(response.pdfPath());
    }

    @Test
    void generatePdfOverwritesExistingPdfOnRegenerate() throws Exception {
        Invoice invoice = invoice();
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByInvoiceNumber")) {
                return Optional.of(invoice);
            }
            if (method.getName().equals("save")) {
                return args[0];
            }
            return defaultValue(method.getReturnType());
        });

        InvoicePdfService pdfService = new InvoicePdfService(
                renderService(invoiceRepository),
                invoiceRepository,
                tempDir.toString()
        );

        GeneratePdfResponse first = pdfService.generatePdf("NSPL-INV000001");
        long firstSize = Files.size(Path.of(first.pdfPath()));

        GeneratePdfResponse second = pdfService.generatePdf("NSPL-INV000001");

        assertThat(second.pdfPath()).isEqualTo(first.pdfPath());
        assertThat(Files.size(Path.of(second.pdfPath()))).isEqualTo(firstSize);
    }

    @Test
    void generatePdfThrowsWhenInvoiceNotFound() {
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByInvoiceNumber")) {
                return Optional.empty();
            }
            return defaultValue(method.getReturnType());
        });

        InvoicePdfService pdfService = new InvoicePdfService(
                renderService(invoiceRepository),
                invoiceRepository,
                tempDir.toString()
        );

        assertThatThrownBy(() -> pdfService.generatePdf("NSPL-INV999999"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("NSPL-INV999999");
    }

    @Test
    void downloadPdfReturnsBytesAfterGeneration() {
        Invoice invoice = invoice();
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByInvoiceNumber")) {
                return Optional.of(invoice);
            }
            if (method.getName().equals("save")) {
                return args[0];
            }
            return defaultValue(method.getReturnType());
        });

        InvoicePdfService pdfService = new InvoicePdfService(
                renderService(invoiceRepository),
                invoiceRepository,
                tempDir.toString()
        );

        pdfService.generatePdf("NSPL-INV000001");

        byte[] bytes = pdfService.downloadPdf("NSPL-INV000001");

        assertThat(bytes).isNotEmpty();
        assertThat(bytes[0]).isEqualTo((byte) '%');
        assertThat(new String(bytes, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void downloadPdfThrowsWhenPdfNotYetGenerated() {
        Invoice invoice = invoice();
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByInvoiceNumber")) {
                return Optional.of(invoice);
            }
            return defaultValue(method.getReturnType());
        });

        InvoicePdfService pdfService = new InvoicePdfService(
                renderService(invoiceRepository),
                invoiceRepository,
                tempDir.toString()
        );

        assertThatThrownBy(() -> pdfService.downloadPdf("NSPL-INV000001"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("PDF not yet generated");
    }

    @Test
    void downloadPdfThrowsWhenInvoiceNotFound() {
        InvoiceRepository invoiceRepository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByInvoiceNumber")) {
                return Optional.empty();
            }
            return defaultValue(method.getReturnType());
        });

        InvoicePdfService pdfService = new InvoicePdfService(
                renderService(invoiceRepository),
                invoiceRepository,
                tempDir.toString()
        );

        assertThatThrownBy(() -> pdfService.downloadPdf("NSPL-INV999999"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("NSPL-INV999999");
    }

    private Invoice invoice() {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("NSPL-INV000001");
        invoice.setInvoiceDate(LocalDate.of(2026, 7, 2));
        invoice.setCustomerSnapshot(customerSnapshot());
        invoice.setCompanySnapshot(companySnapshot());
        invoice.setBillingStartDate(LocalDate.of(2026, 7, 1));
        invoice.setBillingEndDate(LocalDate.of(2026, 7, 31));
        invoice.setDueDate(LocalDate.of(2026, 8, 10));
        invoice.setBaseAmount(new BigDecimal("1000.00"));
        invoice.setCgstAmount(new BigDecimal("90.00"));
        invoice.setSgstAmount(new BigDecimal("90.00"));
        invoice.setFinalAmount(new BigDecimal("1180"));
        return invoice;
    }

    private CustomerSnapshot customerSnapshot() {
        CustomerSnapshot snapshot = new CustomerSnapshot();
        snapshot.setName("Test Customer");
        return snapshot;
    }

    private CompanySnapshot companySnapshot() {
        CompanySnapshot snapshot = new CompanySnapshot();
        snapshot.setCompanyName("Net Speed Pvt Ltd");
        return snapshot;
    }

    private InvoiceRenderService renderService(InvoiceRepository invoiceRepository) {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setCharacterEncoding("UTF-8");

        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);

        CompanyRepository companyRepository = CompanyRepository.class.cast(Proxy.newProxyInstance(
                CompanyRepository.class.getClassLoader(),
                new Class<?>[]{CompanyRepository.class},
                (proxy, method, args) -> method.getReturnType().equals(List.class) ? List.of() : null
        ));
        return new InvoiceRenderService(invoiceRepository, templateEngine, companyRepository);
    }

    private InvoiceRepository invoiceRepository(InvocationHandler invocationHandler) {
        return InvoiceRepository.class.cast(Proxy.newProxyInstance(
                InvoiceRepository.class.getClassLoader(),
                new Class<?>[]{InvoiceRepository.class},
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
