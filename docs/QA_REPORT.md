# Factorino v2 — QA status

## Implemented, not yet runtime-verified
- Added unit-test cases for row discounts: NONE, PERCENT and AMOUNT.
- Added safe clamping for negative quantity/price and discount values outside valid bounds.
- Added additive SQLite schema v11 migration helper and wired it into the existing database helper.
- Added migration columns for store/customer/product relations and row calculation snapshots.
- Added indexes and supporting settings/media/sequence/audit/migration tables.
- Corrected `store_settings` to use a surrogate row ID plus `UNIQUE(store_id, setting_key)`, allowing multiple settings per store.
- Legacy tax data is intentionally retained for historical records.

## Required verification
- GitHub Actions build and unit-test result: pending confirmation.
- Migration from a real schema-v10 database copy: not yet executed.
- Fresh-install schema creation: not yet executed on Android runtime.
- Physical-device installation and UI testing: not performed.
- PDF, printing, stamp, backup and restore regression: not performed.

## Known remaining work
- Remove tax from the new invoice UI and new invoice calculations without rewriting historical invoice totals.
- Connected per-row discount selector with NONE, PERCENT and AMOUNT modes; validation prevents row discount exceeding its subtotal.
- Updated the on-screen invoice table to the approved RTL order: product code, product name, quantity, unit price, total price, discount.
- Updated invoice persistence, edit loading, preview and PDF row calculations to use explicit discount mode/value snapshots.
- PDF export now keeps the saved invoice total instead of recalculating and overwriting historical totals.
- PDF table now includes all six approved columns.
- Complete migration validation, then continue separating database and feature logic from MainActivity.


## Backup/restore hardening — source review
- Restore now validates the backup app marker, supported version range (v1–v2), and presence/type of all required arrays before beginning any destructive database transaction.
- Restore clears all datasets represented by the backup, including customers and units, and clears store-scoped settings/media/sequence rows to avoid stale data surviving a replacement restore.
- After importing, invoice-to-store/customer and item-to-product references are reconstructed from the restored records.
- Customer upsert during invoice save no longer uses `CONFLICT_REPLACE`, avoiding deletion/recreation of an existing customer row.
- Source changes are committed, but this is a source-level review only. No Android build, real database migration, backup round-trip, or device test is claimed.
- Latest code commits: `aa0ff6f74822034e598c25b4ee644361cc3bf18a`, `2814288a086a5ebbd0eeb3d15f77c86ff0db6d43`, `0f61ec5e5d0079f54239ba1f96d508d0e0ff9507`, `4476da7127b49ad1ef9a8b6bfeb16bf8564a5460`.
