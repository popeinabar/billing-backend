package com.wifibillingmanager.invoice;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import com.wifibillingmanager.invoice.pdf.GeneratePdfResponse;
import com.wifibillingmanager.invoice.pdf.InvoicePdfService;
import com.wifibillingmanager.invoice.render.InvoiceRenderService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceRenderService invoiceRenderService;
    private final InvoicePdfService invoicePdfService;

    public InvoiceController(
            InvoiceService invoiceService,
            InvoiceRenderService invoiceRenderService,
            InvoicePdfService invoicePdfService
    ) {
        this.invoiceService = invoiceService;
        this.invoiceRenderService = invoiceRenderService;
        this.invoicePdfService = invoicePdfService;
    }

    @GetMapping
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices() {
        return ResponseEntity.ok(invoiceService.getAllInvoices());
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> createInvoice(@Valid @RequestBody InvoiceRequest request) {
        InvoiceResponse response = invoiceService.createInvoice(request);
        return ResponseEntity
                .created(URI.create("/api/invoices/" + response.invoiceNumber()))
                .body(response);
    }

    @GetMapping("/{invoiceNumber}")
    public ResponseEntity<InvoiceResponse> getInvoiceByInvoiceNumber(
            @PathVariable String invoiceNumber
    ) {
        return ResponseEntity.ok(invoiceService.getInvoiceByInvoiceNumber(invoiceNumber));
    }

    @GetMapping(value = "/{invoiceNumber}/preview", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> previewInvoice(
            @PathVariable String invoiceNumber
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(invoiceRenderService.renderInvoiceHtml(invoiceNumber));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByCustomerId(
            @PathVariable String customerId
    ) {
        return ResponseEntity.ok(invoiceService.getInvoicesByCustomerId(customerId));
    }

    @PatchMapping("/{invoiceNumber}/status")
    public ResponseEntity<InvoiceResponse> updateStatus(
            @PathVariable String invoiceNumber,
            @RequestBody java.util.Map<String, String> body
    ) {
        return ResponseEntity.ok(invoiceService.updateStatus(invoiceNumber, body.get("status")));
    }

    @PostMapping("/{invoiceNumber}/generate-pdf")
    public ResponseEntity<GeneratePdfResponse> generatePdf(
            @PathVariable String invoiceNumber
    ) {
        // Older frontend builds call this endpoint before downloading.
        invoiceService.getInvoiceByInvoiceNumber(invoiceNumber);
        return ResponseEntity.ok(new GeneratePdfResponse(invoiceNumber, null));
    }

    @GetMapping("/{invoiceNumber}/download")
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable String invoiceNumber
    ) {
        byte[] pdfBytes = invoicePdfService.downloadPdf(invoiceNumber);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + invoiceNumber + ".pdf\"")
                .body(pdfBytes);
    }
}
