package org.learningfromexperience.shopflow.invoices;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceRenderer invoiceRenderer;

    public InvoiceController(InvoiceService invoiceService, InvoiceRenderer invoiceRenderer) {
        this.invoiceService = invoiceService;
        this.invoiceRenderer = invoiceRenderer;
    }

    @GetMapping(value = "/api/orders/{orderId}/invoice", produces = MediaType.TEXT_HTML_VALUE)
    public String invoice(@PathVariable("orderId") Long orderId) {
        return invoiceRenderer.render(invoiceService.orderForInvoice(orderId));
    }
}
