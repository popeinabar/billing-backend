package com.wifibillingmanager.invoice;

import java.time.LocalDate;
import java.util.List;

import com.wifibillingmanager.company.Company;
import com.wifibillingmanager.company.CompanyService;
import com.wifibillingmanager.company.CompanySnapshot;
import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.common.SequenceGeneratorService;
import com.wifibillingmanager.customer.Customer;
import com.wifibillingmanager.customer.CustomerRepository;

import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private static final String INVOICE_SEQUENCE = "invoice_sequence";

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final CompanyService companyService;
    private final SequenceGeneratorService sequenceGeneratorService;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            CustomerRepository customerRepository,
            CompanyService companyService,
            SequenceGeneratorService sequenceGeneratorService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.companyService = companyService;
        this.sequenceGeneratorService = sequenceGeneratorService;
    }

    public InvoiceResponse createInvoice(InvoiceRequest request) {
        Company company = getCompanyForInvoice();
        Customer customer = customerRepository.findByCustomerId(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(nextInvoiceNumber(company.getInvoicePrefix()));
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setCustomerId(customer.getCustomerId());
        invoice.setCustomerSnapshot(createCustomerSnapshot(customer));
        invoice.setCompanySnapshot(createCompanySnapshot(company));
        invoice.setBillingStartDate(request.billingStartDate());
        invoice.setBillingEndDate(request.billingEndDate());
        invoice.setDueDate(request.dueDate());
        invoice.setAmountType(request.amountType());
        invoice.setAmount(request.amount());
        applyGstCalculation(invoice, request);
        invoice.setPaymentMode(request.paymentMode().trim());

        return InvoiceMapper.toResponse(invoiceRepository.save(invoice));
    }

    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll()
                .stream()
                .map(InvoiceMapper::toResponse)
                .toList();
    }

    public InvoiceResponse getInvoiceByInvoiceNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .map(InvoiceMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceNumber));
    }

    private static final java.util.Set<String> VALID_STATUSES = java.util.Set.of("PENDING", "PAID", "OVERDUE");

    public InvoiceResponse updateStatus(String invoiceNumber, String status) {
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new com.wifibillingmanager.common.ValidationException(
                    "Invalid status. Allowed values: PENDING, PAID, OVERDUE");
        }
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceNumber));
        invoice.setStatus(status);
        return InvoiceMapper.toResponse(invoiceRepository.save(invoice));
    }

    public List<InvoiceResponse> getInvoicesByCustomerId(String customerId) {
        if (customerRepository.findByCustomerId(customerId).isEmpty()) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }

        return invoiceRepository.findByCustomerIdOrderByInvoiceDateDesc(customerId)
                .stream()
                .map(InvoiceMapper::toResponse)
                .toList();
    }

    private Company getCompanyForInvoice() {
        try {
            return companyService.getCompanyEntity();
        } catch (ResourceNotFoundException exception) {
            throw new ResourceNotFoundException("Company profile not found. Configure company profile before creating invoices.");
        }
    }

    private String nextInvoiceNumber(String invoicePrefix) {
        long nextValue = sequenceGeneratorService.getNextSequence(INVOICE_SEQUENCE);
        return invoicePrefix.trim() + "-INV" + String.format("%06d", nextValue);
    }

    private void applyGstCalculation(Invoice invoice, InvoiceRequest request) {
        InvoiceGstCalculation calculation = InvoiceGstCalculator.calculate(
                request.amountType(),
                request.amount()
        );

        invoice.setGstPercentage(calculation.gstPercentage());
        invoice.setBaseAmount(calculation.baseAmount());
        invoice.setCgstAmount(calculation.cgstAmount());
        invoice.setSgstAmount(calculation.sgstAmount());
        invoice.setSubTotal(calculation.subTotal());
        invoice.setRoundOff(calculation.roundOff());
        invoice.setFinalAmount(calculation.finalAmount());
    }

    private CustomerSnapshot createCustomerSnapshot(Customer customer) {
        CustomerSnapshot snapshot = new CustomerSnapshot();
        snapshot.setName(customer.getName());
        snapshot.setAddress(customer.getAddress());
        snapshot.setConnectionId(customer.getConnectionId());
        snapshot.setPhoneNumber(customer.getPhoneNumber());
        snapshot.setInternetSpeed(customer.getInternetSpeed());
        snapshot.setExistingCustomerId(customer.getExistingCustomerId());
        return snapshot;
    }

    private CompanySnapshot createCompanySnapshot(Company company) {
        CompanySnapshot snapshot = new CompanySnapshot();
        snapshot.setCompanyName(company.getCompanyName());
        snapshot.setGstNumber(company.getGstNumber());
        snapshot.setPanNumber(company.getPanNumber());
        snapshot.setAddress(company.getAddress());
        snapshot.setPhoneNumber(company.getPhoneNumber());
        snapshot.setEmail(company.getEmail());
        snapshot.setWebsite(company.getWebsite());
        snapshot.setUpiId(company.getUpiId());
        snapshot.setBankName(company.getBankName());
        snapshot.setAccountHolderName(company.getAccountHolderName());
        snapshot.setAccountNumber(company.getAccountNumber());
        snapshot.setIfscCode(company.getIfscCode());
        snapshot.setInvoicePrefix(company.getInvoicePrefix());
        snapshot.setGstPercentage(company.getGstPercentage());
        snapshot.setLogoPath(company.getLogoPath());
        snapshot.setQrCodePath(company.getQrCodePath());
        return snapshot;
    }

}
