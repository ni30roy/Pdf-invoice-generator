package com.pdf_invoice_generator.demo.controller;

import com.pdf_invoice_generator.demo.model.InvoiceRequest;
import com.pdf_invoice_generator.demo.repo.InMemoryData;
import com.pdf_invoice_generator.demo.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    @PostMapping(value = "/generate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<byte[]> generate(@Valid @RequestBody InvoiceRequest req) throws Exception {
        var dealer = InMemoryData.DEALERS.get(req.dealerId());
        if (dealer == null) {
            return ResponseEntity.badRequest().body(("Unknown dealerId: " + req.dealerId()).getBytes());
        }
        var vehicle = InMemoryData.VEHICLES.get(req.vehicleId());
        if (vehicle == null) {
            return ResponseEntity.badRequest().body(("Unknown vehicleId: " + req.vehicleId()).getBytes());
        }

        byte[] pdf = InvoiceService.generatePdf(req.customerName(), dealer, vehicle);

        String filename = "invoice_" + System.currentTimeMillis() + ".pdf";
        return ResponseEntity
                .ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
