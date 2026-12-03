package com.wifibillingmanager.invoice.render;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.company.Company;
import com.wifibillingmanager.company.CompanyRepository;
import com.wifibillingmanager.company.CompanySnapshot;
import com.wifibillingmanager.invoice.CustomerSnapshot;
import com.wifibillingmanager.invoice.Invoice;
import com.wifibillingmanager.invoice.InvoiceRepository;

import com.wifibillingmanager.storage.CloudinaryImages;

import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class InvoiceRenderService {

    private static final String TEMPLATE_NAME = "invoice/invoice";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter BILLING_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH);

    private final InvoiceRepository invoiceRepository;
    private final SpringTemplateEngine templateEngine;
    private final CompanyRepository companyRepository;

    public InvoiceRenderService(
            InvoiceRepository invoiceRepository,
            SpringTemplateEngine templateEngine,
            CompanyRepository companyRepository
    ) {
        this.invoiceRepository = invoiceRepository;
        this.templateEngine = templateEngine;
        this.companyRepository = companyRepository;
    }

    public String renderInvoiceHtml(String invoiceNumber) {
        return renderInvoiceHtml(invoiceNumber, false);
    }

    public String renderInvoiceHtml(String invoiceNumber, boolean forPdf) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceNumber));

        Context context = new Context();
        context.setVariable("invoice", toViewModel(invoice, forPdf));
        return templateEngine.process(TEMPLATE_NAME, context);
    }

    private InvoiceViewModel toViewModel(Invoice invoice, boolean forPdf) {
        CustomerSnapshot customerSnapshot = invoice.getCustomerSnapshot();
        CompanySnapshot companySnapshot = invoice.getCompanySnapshot();

        return new InvoiceViewModel(
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getCompanyName()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getAddress()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getPhoneNumber()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getEmail()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getWebsite()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getGstNumber()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getPanNumber()),
                valueOrBlank(invoice.getInvoiceNumber()),
                date(invoice.getInvoiceDate()),
                date(invoice.getDueDate()),
                date(invoice.getBillingStartDate()),
                date(invoice.getBillingEndDate()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getName()),
                valueOrBlank(invoice.getCustomerId()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getExistingCustomerId()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getConnectionId()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getInternetSpeed()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getPhoneNumber()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getAddress()),
                amountInWords(invoice.getFinalAmount()),
                billingPeriod(invoice.getBillingStartDate(), invoice.getBillingEndDate()),
                money(invoice.getBaseAmount()),
                money(invoice.getCgstAmount()),
                money(invoice.getSgstAmount()),
                money(invoice.getRoundOff()),
                money(invoice.getFinalAmount()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getBankName()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getAccountHolderName()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getAccountNumber()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getIfscCode()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getUpiId()),
                "Payment is due on or before the due date. Please include the invoice number with your payment.",
                "Thank you for your business.",
                imageUrl(currentLogoPath(companySnapshot), forPdf),
                imageUrl(currentQrCodePath(companySnapshot), forPdf)
        );
    }

    private String billingPeriod(LocalDate startDate, LocalDate endDate) {
        return billingDate(startDate) + " to " + billingDate(endDate);
    }

    private String date(LocalDate value) {
        if (value == null) {
            return "";
        }
        return DATE_FORMATTER.format(value);
    }

    private String billingDate(LocalDate value) {
        if (value == null) {
            return "";
        }
        return BILLING_DATE_FORMATTER.format(value);
    }

    private String amountInWords(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        long rupees = amount.longValue();
        return toWords(rupees) + " Rupees Only";
    }

    private String toWords(long n) {
        if (n == 0) return "Zero";
        String[] ones = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
                "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
                "Seventeen", "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};
        if (n < 20)        return ones[(int) n];
        if (n < 100)       return tens[(int) (n / 10)] + (n % 10 != 0 ? " " + ones[(int) (n % 10)] : "");
        if (n < 1000)      return ones[(int) (n / 100)] + " Hundred" + (n % 100 != 0 ? " " + toWords(n % 100) : "");
        if (n < 100000)    return toWords(n / 1000) + " Thousand" + (n % 1000 != 0 ? " " + toWords(n % 1000) : "");
        if (n < 10000000)  return toWords(n / 100000) + " Lakh" + (n % 100000 != 0 ? " " + toWords(n % 100000) : "");
        return toWords(n / 10000000) + " Crore" + (n % 10000000 != 0 ? " " + toWords(n % 10000000) : "");
    }

    private String money(BigDecimal value) {
        if (value == null) {
            return "";
        }

        return value.toPlainString();
    }

    private String valueOrBlank(String value) {
        return value == null ? "" : value;
    }

    private String currentLogoPath(CompanySnapshot snapshot) {
        return companyRepository.findAll().stream()
                .findFirst()
                .map(Company::getLogoPath)
                .filter(p -> p != null && !p.isBlank())
                .orElse(snapshot == null ? null : snapshot.getLogoPath());
    }

    private String currentQrCodePath(CompanySnapshot snapshot) {
        return companyRepository.findAll().stream()
                .findFirst()
                .map(Company::getQrCodePath)
                .filter(p -> p != null && !p.isBlank())
                .orElse(snapshot == null ? null : snapshot.getQrCodePath());
    }

    private String imageUrl(String path, boolean forPdf) {
        if (path == null || path.isBlank()) {
            return null;
        }
        if (CloudinaryImages.isDeliveryUrl(path)) {
            if (!forPdf) {
                return path;
            }
            try {
                var image = CloudinaryImages.load(path);
                return image == null ? null : "data:" + image.contentType()
                        + ";base64," + Base64.getEncoder().encodeToString(image.bytes());
            } catch (IOException ex) {
                return null;
            }
        }
        java.nio.file.Path p = Paths.get(path);
        if (!Files.exists(p)) {
            return null;
        }
        if (forPdf) {
            return p.toAbsolutePath().toUri().toString();
        }
        return "/api/company/image?path=" + java.net.URLEncoder.encode(p.toAbsolutePath().toString(), java.nio.charset.StandardCharsets.UTF_8);
    }
}
