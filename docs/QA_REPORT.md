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
