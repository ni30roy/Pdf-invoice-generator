package com.pdf_invoice_generator.demo.pdf;

import com.pdf_invoice_generator.demo.model.Dealer;
import com.pdf_invoice_generator.demo.model.Vehicle;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class InvoicePdfGenerator {

    public static byte[] buildInvoicePdf(
            String invoiceNumber,
            String transactionId,
            String customerName,
            Dealer dealer,
            Vehicle vehicle,
            BigDecimal taxRate // e.g., 0.10
    ) throws Exception {

        var now = LocalDateTime.now();
        var timestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BigDecimal subtotal = vehicle.price();
        BigDecimal tax = subtotal.multiply(taxRate).setScale(0, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDRectangle m = page.getMediaBox();
            float margin = 50;
            float y = m.getUpperRightY() - margin;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                // Header
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 20);
                cs.newLineAtOffset(margin, y);
                cs.showText("Vehicle Sale Invoice");
                cs.endText();

                y -= 25;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 10);
                cs.newLineAtOffset(margin, y);
                cs.showText("Invoice #: " + invoiceNumber + " Date: " + timestamp);
                cs.endText();

                y -= 20;

                // Dealer box
                y = drawBoxTitle(cs, "Dealer", margin, y);
                y = textBlock(cs, margin + 8, y,
                        dealer.name() + "\n" +
                                dealer.address() + "\n" +
                                "Phone: " + dealer.phone() + " Email: " + dealer.email());
                y -= 10;

                // Customer box
                y = drawBoxTitle(cs, "Bill To", margin, y);
                y = textBlock(cs, margin + 8, y, customerName);
                y -= 10;

                // Vehicle details
                y = drawBoxTitle(cs, "Vehicle", margin, y);
                y = textBlock(cs, margin + 8, y,
                        "Make/Model/Year: " + vehicle.make() + " " + vehicle.model() + " " + vehicle.year() + "\n" +
                                "VIN: " + vehicle.vin());

                y -= 15;

                // Amounts
                float left = margin;
                float right = m.getUpperRightX() - margin;

                y = drawAmountLine(cs, left, right, y, "Subtotal", safeCurrency(subtotal));
                y = drawAmountLine(cs, left, right, y, "Tax (10%)", safeCurrency(tax));
                y = drawAmountLineBold(cs, left, right, y, "Total", safeCurrency(total));

                // QR code (transactionId)
                BufferedImage qr = QrCodeUtil.makeQr(transactionId, 180, 180);
                PDImageXObject img = LosslessFactory.createFromImage(doc, qr);
                // Top-right corner placement
                float qrSize = 120;
                float qrX = m.getUpperRightX() - margin - 150;
                float qrY = m.getUpperRightY() - margin - qrSize;
                cs.drawImage(img, qrX, qrY, qrSize, qrSize);

                // Transaction ID text just below the QR
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 8);
                cs.newLineAtOffset(qrX, qrY - 12); // directly under QR
                cs.showText("Txn ID: " + transactionId);
                cs.endText();
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    private static String safeCurrency(BigDecimal amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        String s = nf.format(amount);
        return s.replace("\u20B9", "INR ");
    }

    private static float drawBoxTitle(PDPageContentStream cs, String title, float x, float y) throws Exception {
        y -= 14;
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
        cs.newLineAtOffset(x, y);
        cs.showText(title);
        cs.endText();
        return y - 8;
    }

    private static float textBlock(PDPageContentStream cs, float x, float y, String multiLine) throws Exception {
        final float lineHeight = 12f;
        cs.setFont(PDType1Font.HELVETICA, 10);
        for (String line : multiLine.split("\\n")) {
            cs.beginText();
            cs.newLineAtOffset(x, y);
            cs.showText(line);
            cs.endText();
            y -= lineHeight;
        }
        return y;
    }

    private static float drawAmountLine(PDPageContentStream cs, float left, float right, float y, String label, String value) throws Exception {
        y -= 14;
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA, 11);
        cs.newLineAtOffset(left, y);
        cs.showText(label);
        cs.endText();

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA, 11);
        cs.newLineAtOffset(right - 200, y);
        cs.showText(value);
        cs.endText();
        return y - 2;
    }

    private static float drawAmountLineBold(PDPageContentStream cs, float left, float right, float y, String label, String value) throws Exception {
        y -= 16;
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
        cs.newLineAtOffset(left, y);
        cs.showText(label);
        cs.endText();

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
        cs.newLineAtOffset(right - 200, y);
        cs.showText(value);
        cs.endText();
        return y - 6;
    }
}