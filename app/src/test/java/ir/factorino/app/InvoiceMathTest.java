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

    @Test public void calculatesDiscountedRow() {
        assertEquals(180L, InvoiceMath.rowAmount(2, 100, 10));
        assertEquals(0L, InvoiceMath.rowAmount(2, 100, 100));
    }

    @Test public void clampsRowDiscountToValidRange() {
        assertEquals(200L, InvoiceMath.rowAmount(2, 100, -5));
        assertEquals(0L, InvoiceMath.rowAmount(2, 100, 120));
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
