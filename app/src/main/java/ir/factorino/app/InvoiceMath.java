package ir.factorino.app;

/** Pure invoice math and localized number parsing used by the form and PDF. */
public final class InvoiceMath {
    private InvoiceMath() {}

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

    public static long rowAmount(long quantity, long unitPrice, double discountPercent) {
        double safePercent = Double.isNaN(discountPercent) || Double.isInfinite(discountPercent) ? 0.0 : discountPercent;
        double percent = Math.max(0.0, Math.min(100.0, safePercent));
        return Math.round((double) Math.max(0L, quantity)
                * (double) Math.max(0L, unitPrice) * (100.0 - percent) / 100.0);
    }

    public static long finalAmount(long subtotal, long discount, long shipping) {
        long safeSubtotal = Math.max(0L, subtotal);
        long safeDiscount = Math.max(0L, Math.min(safeSubtotal, discount));
        return safeSubtotal - safeDiscount + Math.max(0L, shipping);
    }

    public static long balance(long total, long paid) {
        return Math.max(0L, Math.max(0L, total) - Math.max(0L, paid));
    }
}
