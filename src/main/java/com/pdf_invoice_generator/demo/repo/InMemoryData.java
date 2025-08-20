package com.pdf_invoice_generator.demo.repo;

import com.pdf_invoice_generator.demo.model.Dealer;
import com.pdf_invoice_generator.demo.model.Vehicle;

import java.math.BigDecimal;
import java.util.Map;

public class InMemoryData {
    public static final Map<String, Dealer> DEALERS = Map.of(
            "D001", new Dealer("D001", "Hema Motors", "12 MG Road, Bengaluru 560001", "+91-80-1234-5678", "sales@sunrisemotors.com"),
            "D002", new Dealer("D002", "Nitish Auto",  "44 NH66, Mangaluru 575001",     "+91-824-222-3333", "hello@coastalauto.com"),
            "D003", new Dealer("D003", "Munnu Auto",  "44 NH661, Bhavnagar 575001",     "+91-824-343-3323", "hello@munnuauto.com")
    );

    public static final Map<String, Vehicle> VEHICLES = Map.of(
            "V100", new Vehicle("V100", "Maruti", "Baleno", 2024, "MBAL24XYZ12345678", new BigDecimal("735000")),
            "V200", new Vehicle("V200", "Hyundai", "Creta", 2025, "HCRT25ABC98765432", new BigDecimal("1399000")),
            "V300", new Vehicle("V300", "BMW", "I7", 2025, "HYKS3888383838432", new BigDecimal("13932322"))
    );
}

