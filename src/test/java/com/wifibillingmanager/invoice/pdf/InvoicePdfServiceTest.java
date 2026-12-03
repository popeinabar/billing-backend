package com.wifibillingmanager.invoice.pdf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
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
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

class InvoicePdfServiceTest {

    @Test
    void downloadGeneratesPdfWithoutSavingInvoiceOrReadingAnOldFile() {
        Invoice invoice = invoice();
        invoice.setPdfPath("/missing/old-invoice.pdf");
        InvoiceRepository repository = invoiceRepository((proxy, method, args) -> {
            if (method.getName().equals("findByInvoiceNumber")) {
                return Optional.of(invoice);
            }
            throw new AssertionError("Unexpected invoice repository call: " + method.getName());
        });
        InvoicePdfService service = new InvoicePdfService(renderService(repository));

        byte[] bytes = service.downloadPdf("NSPL-INV000001");

        assertThat(bytes).startsWith((byte) '%', (byte) 'P', (byte) 'D', (byte) 'F');
        assertThat(invoice.getPdfPath()).isEqualTo("/missing/old-invoice.pdf");
    }

    @Test
    void downloadThrowsWhenInvoiceNotFound() {
        InvoicePdfService service = new InvoicePdfService(renderService(
                invoiceRepository((proxy, method, args) -> Optional.empty())
        ));

        assertThatThrownBy(() -> service.downloadPdf("NSPL-INV999999"))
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
}
