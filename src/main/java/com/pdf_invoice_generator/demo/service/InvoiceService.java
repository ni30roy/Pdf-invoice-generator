package com.pdf_invoice_generator.demo.service;

import com.pdf_invoice_generator.demo.model.Dealer;
import com.pdf_invoice_generator.demo.model.Vehicle;
import com.pdf_invoice_generator.demo.pdf.InvoicePdfGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class InvoiceService {

    public static String nextInvoiceNumber() {
        // e.g. INV-20250820-7C3A (date + short rand)
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        return "INV-" + date + "-" + suffix;
    }

    public static String nextTransactionId() {
        return UUID.randomUUID().toString();
    }

    public static byte[] generatePdf(String customerName, Dealer dealer, Vehicle vehicle) throws Exception {
        String invoiceNo = nextInvoiceNumber();
        String txId = nextTransactionId();
        return InvoicePdfGenerator.buildInvoicePdf(
                invoiceNo, txId, customerName, dealer, vehicle, new BigDecimal("0.10"));
    }
}
