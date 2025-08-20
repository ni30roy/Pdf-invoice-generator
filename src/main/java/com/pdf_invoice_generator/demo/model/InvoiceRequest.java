package com.pdf_invoice_generator.demo.model;

import jakarta.validation.constraints.NotBlank;

public record InvoiceRequest(
        @NotBlank String dealerId,
        @NotBlank String vehicleId,
        @NotBlank String customerName
) {}
