package com.pdf_invoice_generator.demo.model;

import java.math.BigDecimal;

public record Vehicle(
        String id,
        String make,
        String model,
        int year,
        String vin,
        BigDecimal price
) {}
