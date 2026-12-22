package ir.factorino.app;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class InvoiceMathTest {
    @Test public void parsesPersianAndArabicAmounts() {
        assertEquals(12345L, InvoiceMath.parseAmount("۱۲٬۳۴۵"));
        assertEquals(67890L, InvoiceMath.parseAmount("٦٧,٨٩٠"));
    }

    @Test public void parsesPersianDecimalPercent() {
        assertEquals(12.5, InvoiceMath.parsePercent("۱۲٫۵٪"), 0.0001);
        assertEquals(7.5, InvoiceMath.parsePercent("٧,٥%"), 0.0001);
    }

    @Test public void rejectsNonFiniteDiscountInput() {
        assertEquals(0.0, InvoiceMath.parsePercent("NaN"), 0.0001);
        assertEquals(200L, InvoiceMath.rowAmount(2, 100, Double.NaN));
    }

    @Test public void calculatesLegacyPercentageRow() {
        assertEquals(180L, InvoiceMath.rowAmount(2, 100, 10));
        assertEquals(0L, InvoiceMath.rowAmount(2, 100, 100));
    }

    @Test public void calculatesPercentDiscountRow() {
        InvoiceMath.RowResult row = InvoiceMath.calculateRow(
                2, 500000, InvoiceMath.DiscountType.PERCENT, 10);
        assertEquals(1000000L, row.subtotal);
        assertEquals(100000L, row.discountAmount);
        assertEquals(900000L, row.total);
    }

    @Test public void calculatesAmountDiscountRow() {
        InvoiceMath.RowResult row = InvoiceMath.calculateRow(
                2, 500000, InvoiceMath.DiscountType.AMOUNT, 150000);
        assertEquals(1000000L, row.subtotal);
        assertEquals(150000L, row.discountAmount);
        assertEquals(850000L, row.total);
    }

    @Test public void clampsDiscountAndRejectsNegativeInputs() {
        InvoiceMath.RowResult percent = InvoiceMath.calculateRow(
                -2, 100, InvoiceMath.DiscountType.PERCENT, 150);
        assertEquals(0L, percent.subtotal);
        assertEquals(0L, percent.total);

        InvoiceMath.RowResult amount = InvoiceMath.calculateRow(
                2, 100, InvoiceMath.DiscountType.AMOUNT, 9999);
        assertEquals(200L, amount.subtotal);
        assertEquals(200L, amount.discountAmount);
        assertEquals(0L, amount.total);
    }

    @Test public void noDiscountPreservesSubtotal() {
        InvoiceMath.RowResult row = InvoiceMath.calculateRow(
                3, 250, InvoiceMath.DiscountType.NONE, 500);
        assertEquals(750L, row.subtotal);
        assertEquals(0L, row.discountAmount);
        assertEquals(750L, row.total);
    }

    @Test public void finalAmountSubtractsDiscountAndAddsShipping() {
        assertEquals(950L, InvoiceMath.finalAmount(1000, 100, 50));
        assertEquals(50L, InvoiceMath.finalAmount(1000, 1200, 50));
    }

    @Test public void paymentChangesBalanceButNotFinalAmount() {
        long total = InvoiceMath.finalAmount(1000, 100, 50);
        assertEquals(950L, total);
        assertEquals(750L, InvoiceMath.balance(total, 200));
        assertEquals(0L, InvoiceMath.balance(total, 1000));
    }
}
