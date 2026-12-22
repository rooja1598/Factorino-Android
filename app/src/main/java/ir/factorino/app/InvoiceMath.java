package ir.factorino.app;

/** Pure invoice calculations and localized number parsing. Currency is integer Toman. */
public final class InvoiceMath {
    private InvoiceMath() {}

    public enum DiscountType { NONE, PERCENT, AMOUNT }

    public static final class RowResult {
        public final long subtotal;
        public final long discountAmount;
        public final long total;

        private RowResult(long subtotal, long discountAmount, long total) {
            this.subtotal = subtotal;
            this.discountAmount = discountAmount;
            this.total = total;
        }
    }

    private static String normalizeDigits(String input) {
        if (input == null) return "";
        StringBuilder out = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (ch >= '۰' && ch <= '۹') out.append((char) ('0' + ch - '۰'));
            else if (ch >= '٠' && ch <= '٩') out.append((char) ('0' + ch - '٠'));
            else if (ch == '٫') out.append('.');
            else if (ch == '−') out.append('-');
            else out.append(ch);
        }
        return out.toString();
    }

    public static long parseAmount(String input) {
        try {
            String value = normalizeDigits(input).replace(",", "").replace("٬", "");
            value = value.replaceAll("[^0-9-]", "");
            if (value.isEmpty() || value.equals("-")) return 0L;
            return Long.parseLong(value);
        } catch (RuntimeException ignored) {
            return 0L;
        }
    }

    public static double parsePercent(String input) {
        try {
            String value = normalizeDigits(input).trim()
                    .replace("٪", "").replace("%", "")
                    .replace(",", ".");
            if (value.isEmpty() || value.equals(".") || value.equals("-")) return 0.0;
            double parsed = Double.parseDouble(value);
            return Double.isNaN(parsed) || Double.isInfinite(parsed) ? 0.0 : parsed;
        } catch (RuntimeException ignored) {
            return 0.0;
        }
    }

    /** Calculates a row with an explicit discount mode. Invalid/negative inputs are clamped safely. */
    public static RowResult calculateRow(long quantity, long unitPrice,
                                         DiscountType discountType, long discountValue) {
        long safeQuantity = Math.max(0L, quantity);
        long safePrice = Math.max(0L, unitPrice);
        long subtotal = multiplySaturated(safeQuantity, safePrice);
        DiscountType type = discountType == null ? DiscountType.NONE : discountType;
        long discount = 0L;
        if (type == DiscountType.AMOUNT) {
            discount = Math.min(subtotal, Math.max(0L, discountValue));
        } else if (type == DiscountType.PERCENT) {
            long percent = Math.max(0L, Math.min(100L, discountValue));
            discount = Math.round((double) subtotal * percent / 100.0);
            discount = Math.min(subtotal, Math.max(0L, discount));
        }
        return new RowResult(subtotal, discount, subtotal - discount);
    }

    /** Backward-compatible percentage helper retained for existing call sites. */
    public static long rowAmount(long quantity, long unitPrice, double discountPercent) {
        double safePercent = Double.isNaN(discountPercent) || Double.isInfinite(discountPercent)
                ? 0.0 : discountPercent;
        double percent = Math.max(0.0, Math.min(100.0, safePercent));
        long subtotal = multiplySaturated(Math.max(0L, quantity), Math.max(0L, unitPrice));
        long discount = Math.round((double) subtotal * percent / 100.0);
        return subtotal - Math.min(subtotal, Math.max(0L, discount));
    }

    public static long finalAmount(long subtotal, long discount, long shipping) {
        long safeSubtotal = Math.max(0L, subtotal);
        long safeDiscount = Math.max(0L, Math.min(safeSubtotal, discount));
        return addSaturated(safeSubtotal - safeDiscount, Math.max(0L, shipping));
    }

    public static long balance(long total, long paid) {
        return Math.max(0L, Math.max(0L, total) - Math.max(0L, paid));
    }

    private static long multiplySaturated(long a, long b) {
        try { return Math.multiplyExact(a, b); }
        catch (ArithmeticException overflow) { return Long.MAX_VALUE; }
    }

    private static long addSaturated(long a, long b) {
        try { return Math.addExact(a, b); }
        catch (ArithmeticException overflow) { return Long.MAX_VALUE; }
    }
}
