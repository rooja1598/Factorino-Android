package ir.factorino.app;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/**
 * Idempotent additive migration from the legacy Factorino schema to schema 11.
 * Legacy columns (including historical invoice tax) are intentionally retained.
 */
public final class DatabaseV11Migration {
    private DatabaseV11Migration() {}

    public static void apply(SQLiteDatabase db) {
        addColumn(db, "invoices", "store_id", "INTEGER");
        addColumn(db, "invoices", "customer_id", "INTEGER");
        addColumn(db, "products", "store_id", "INTEGER");
        addColumn(db, "customers", "store_id", "INTEGER");

        addColumn(db, "invoice_items", "product_id", "INTEGER");
        addColumn(db, "invoice_items", "discount_type", "TEXT NOT NULL DEFAULT 'PERCENT'");
        addColumn(db, "invoice_items", "discount_value", "INTEGER NOT NULL DEFAULT 0");
        addColumn(db, "invoice_items", "discount_amount", "INTEGER NOT NULL DEFAULT 0");
        addColumn(db, "invoice_items", "line_subtotal", "INTEGER NOT NULL DEFAULT 0");
        addColumn(db, "invoice_items", "line_total", "INTEGER NOT NULL DEFAULT 0");

        db.execSQL("UPDATE invoice_items SET discount_value = CAST(ROUND(COALESCE(discount_percent, 0)) AS INTEGER) " +
                "WHERE discount_value = 0 AND COALESCE(discount_percent, 0) <> 0");
        db.execSQL("UPDATE invoice_items SET discount_type = CASE " +
                "WHEN COALESCE(discount_percent, 0) > 0 THEN 'PERCENT' ELSE 'NONE' END " +
                "WHERE discount_amount = 0 AND line_subtotal = 0 AND line_total = 0");

        // Preserve the legacy row economics as explicit v11 snapshots.
        db.execSQL("UPDATE invoice_items SET line_subtotal = " +
                "MAX(0, COALESCE(qty, 0)) * MAX(0, COALESCE(price, 0)) " +
                "WHERE line_subtotal = 0");
        db.execSQL("UPDATE invoice_items SET discount_amount = CAST(ROUND(" +
                "line_subtotal * MIN(100.0, MAX(0.0, COALESCE(discount_percent, 0))) / 100.0) AS INTEGER) " +
                "WHERE discount_amount = 0 AND line_subtotal > 0");
        db.execSQL("UPDATE invoice_items SET line_total = MAX(0, line_subtotal - discount_amount) " +
                "WHERE line_total = 0 AND line_subtotal > 0");

        // Ensure every legacy invoice store label has a store row before resolving IDs.
        db.execSQL("INSERT OR IGNORE INTO stores(name) " +
                "SELECT DISTINCT TRIM(store) FROM invoices " +
                "WHERE store IS NOT NULL AND TRIM(store) <> ''");
        db.execSQL("UPDATE invoices SET store_id = (" +
                "SELECT s.id FROM stores s WHERE s.name = TRIM(invoices.store) LIMIT 1) " +
                "WHERE store_id IS NULL AND store IS NOT NULL");
        db.execSQL("UPDATE invoices SET customer_id = (" +
                "SELECT c.id FROM customers c WHERE c.name = invoices.customer " +
                "AND COALESCE(c.phone, '') = COALESCE(invoices.phone, '') LIMIT 1) " +
                "WHERE customer_id IS NULL AND customer IS NOT NULL AND TRIM(customer) <> ''");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_invoices_store_id ON invoices(store_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_invoice_items_invoice_id ON invoice_items(invoice_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_products_store_code ON products(store_id, code)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_customers_store_phone ON customers(store_id, phone)");

        db.execSQL("CREATE TABLE IF NOT EXISTS store_settings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, store_id INTEGER NOT NULL, " +
                "setting_key TEXT NOT NULL, setting_value TEXT, " +
                "UNIQUE(store_id, setting_key))");
        db.execSQL("CREATE TABLE IF NOT EXISTS app_settings (" +
                "setting_key TEXT PRIMARY KEY, setting_value TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS media_files (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, store_id INTEGER, media_type TEXT NOT NULL, " +
                "relative_path TEXT NOT NULL, sha256 TEXT, missing INTEGER NOT NULL DEFAULT 0, created_at INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS number_sequences (" +
                "store_id INTEGER PRIMARY KEY, next_number INTEGER NOT NULL DEFAULT 1)");
        db.execSQL("CREATE TABLE IF NOT EXISTS audit_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, event_type TEXT NOT NULL, details TEXT, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS schema_migrations (" +
                "version INTEGER PRIMARY KEY, applied_at INTEGER NOT NULL)");
        db.execSQL("INSERT OR IGNORE INTO schema_migrations(version, applied_at) VALUES(11, strftime('%s','now'))");
    }

    private static void addColumn(SQLiteDatabase db, String table, String column, String definition) {
        if (hasColumn(db, table, column)) return;
        db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
    }

    private static boolean hasColumn(SQLiteDatabase db, String table, String column) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int nameIndex = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (nameIndex >= 0 && column.equalsIgnoreCase(cursor.getString(nameIndex))) return true;
            }
        }
        return false;
    }
}
