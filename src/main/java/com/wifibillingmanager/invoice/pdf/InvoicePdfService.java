package com.wifibillingmanager.invoice.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.jsoup.Jsoup;
import org.jsoup.helper.W3CDom;
import org.jsoup.nodes.Document;
import com.wifibillingmanager.invoice.render.InvoiceRenderService;

import org.springframework.stereotype.Service;

@Service
public class InvoicePdfService {

    private final InvoiceRenderService invoiceRenderService;

    public InvoicePdfService(InvoiceRenderService invoiceRenderService) {
        this.invoiceRenderService = invoiceRenderService;
    }

    public byte[] downloadPdf(String invoiceNumber) {
        return renderPdf(invoiceRenderService.renderInvoiceHtml(invoiceNumber, true));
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
}
