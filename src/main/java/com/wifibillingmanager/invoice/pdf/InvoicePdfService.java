package com.wifibillingmanager.invoice.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.jsoup.Jsoup;
import org.jsoup.helper.W3CDom;
import org.jsoup.nodes.Document;
import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.invoice.Invoice;
import com.wifibillingmanager.invoice.InvoiceRepository;
import com.wifibillingmanager.invoice.render.InvoiceRenderService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class InvoicePdfService {

    private final InvoiceRenderService invoiceRenderService;
    private final InvoiceRepository invoiceRepository;
    private final String storagePath;

    public InvoicePdfService(
            InvoiceRenderService invoiceRenderService,
            InvoiceRepository invoiceRepository,
            @Value("${app.pdf.storage-path}") String storagePath
    ) {
        this.invoiceRenderService = invoiceRenderService;
        this.invoiceRepository = invoiceRepository;
        this.storagePath = storagePath;
    }

    public GeneratePdfResponse generatePdf(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceNumber));

        String html = invoiceRenderService.renderInvoiceHtml(invoiceNumber, true);
        byte[] pdfBytes = renderPdf(html);

        String relativePath = savePdf(invoiceNumber, pdfBytes);

        invoice.setPdfPath(relativePath);
        invoiceRepository.save(invoice);

        return new GeneratePdfResponse(invoiceNumber, relativePath);
    }

    public byte[] downloadPdf(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceNumber));

        if (invoice.getPdfPath() == null) {
            throw new ResourceNotFoundException("PDF not yet generated for invoice: " + invoiceNumber);
        }

        Path pdfFile = Paths.get(invoice.getPdfPath());
        if (!Files.exists(pdfFile)) {
            throw new ResourceNotFoundException("PDF file not found on disk for invoice: " + invoiceNumber);
        }

        try {
            return Files.readAllBytes(pdfFile);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read PDF for invoice: " + invoiceNumber, e);
        }
    }

    private byte[] renderPdf(String html) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            buildPdf(toXhtml(html), outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to render PDF", e);
        }
    }

    private void buildPdf(org.w3c.dom.Document xhtmlDocument, OutputStream outputStream) {
        try {
            new PdfRendererBuilder()
                    .withW3cDocument(xhtmlDocument, null)
                    .toStream(outputStream)
                    .run();
        } catch (Exception e) {
            throw new RuntimeException("Failed to build PDF", e);
        }
    }

    private org.w3c.dom.Document toXhtml(String html) {
        Document jsoupDocument = Jsoup.parse(html);
        jsoupDocument.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
        return new W3CDom().fromJsoup(jsoupDocument);
    }

    private String savePdf(String invoiceNumber, byte[] pdfBytes) {
        try {
            Path directory = Paths.get(storagePath).toAbsolutePath();
            Files.createDirectories(directory);

            Path pdfFile = directory.resolve(invoiceNumber + ".pdf");
            Files.write(pdfFile, pdfBytes);

            return pdfFile.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save PDF for invoice: " + invoiceNumber, e);
        }
    }
}
