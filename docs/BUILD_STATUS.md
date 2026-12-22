# Build status — Factorino v2

## Current target
- Branch: `factorino-v2`
- Android versionName: `0.2.0`
- Android versionCode: `3`
- Scope: first implementation slice for schema v11 and invoice calculation contracts.

## Implemented in this branch
- Added `DatabaseV11Migration`, an additive/idempotent schema migration helper.
- Wired schema migration into the existing SQLiteOpenHelper for both fresh databases and upgrades.
- Bumped the SQLite user version from 10 to 11.
- Added store/customer/product references and row-discount snapshot columns.
- Added settings, media metadata, numbering, migration ledger and audit tables.
- Backfilled legacy invoice store/customer references where matching records exist.
- Backfilled row subtotal/discount/total snapshots from legacy quantity, price and percentage discount.
- Kept legacy invoice tax column and historical values intact; removal from new invoice UI/business flow remains pending.
- Added calculation support for NONE, PERCENT and AMOUNT line discount modes and unit tests.
- Connected row-level discount mode/value entry to invoice save and edit flows.
- Updated invoice table, preview and PDF to show the approved six-column order and calculate fixed-amount discounts.
- PDF export preserves the previously saved invoice total, avoiding unintended changes to historical totals.

## Build and device status
- GitHub Actions workflow is configured to run on pushes to all branches.
- A workflow run for the latest commit has not been returned by the available run lookup; build success is therefore **not confirmed**.
- No APK artifact has been verified or downloaded.
- No installation or physical-device test has been performed.

## Next checks
1. Confirm GitHub Actions run and inspect test/build logs.
2. Run migration tests against copies of schema-v10 databases with representative records.
3. Verify that invoice/store/customer links and historical totals are preserved.
4. Only then proceed to removing tax from the new invoice flow and correcting the invoice table layout.


## Build failure investigation
- GitHub Actions run 139 reached Java compilation and failed on an extra closing brace before `DatabaseV11Migration.apply(d)` in the SQLite upgrade method.
- The misplaced brace was removed in commit `374275d530c70a1791fb8ef10f0f23bdb51e5ae9`.
- A new successful build has not yet been observed; APK remains unverified.


## آخرین اصلاح — نسخه پشتیبان v2
- فایل پشتیبان اکنون با `version: 2` صادر می‌شود و اطلاعات تخفیف هر ردیف را کامل نگه می‌دارد: نوع تخفیف (NONE/PERCENT/AMOUNT)، مقدار، مبلغ محاسبه‌شده، جمع قبل از تخفیف و جمع بعد از تخفیف.
- بازیابی نسخه v2 این فیلدها را برمی‌گرداند؛ بازیابی نسخه‌های قدیمی‌تر نیز با محاسبه سازگار برای ردیف‌های فاقد فیلدهای جدید انجام می‌شود.
- اصلاح در commit `cb4638b199f1765c744ca2656163be894c30ee3b` روی شاخه `factorino-v2`.
- وضعیت اعتبارسنجی: کد ثبت شده است؛ اجرای build کامل Android/Gradle و آزمون واقعی backup/restore هنوز تأیید نشده است. APK نسخه `0.2.0` ساخته‌شده یا قابل نصب اعلام نمی‌شود.


## اصلاح ارتباط رکوردها و کد یکتای کالا
- هنگام ذخیره فاکتور، شناسه فروشگاه انتخاب‌شده در `invoices.store_id` ثبت/به‌روزرسانی می‌شود.
- پس از ثبت مشتری، شناسه متناظر در `invoices.customer_id` ذخیره می‌شود.
- هنگام درج ردیف فاکتور، در صورت تطبیق کد کالا با کالای بانک، `invoice_items.product_id` نیز ثبت می‌شود؛ متن/کد/قیمت snapshot ردیف همچنان مستقل حفظ می‌شود.
- در فرم بانک کالا، کد کالا اجباری و تکرار آن (بدون حساسیت به بزرگی/کوچکی حروف) رد می‌شود.
- Commitهای کد: `a27e2de6988d03e0a2c781a027c3f7f0dafa8e81` و `c5e97ef3647deb60f29052d6bd82afd16e381040`.
- این اصلاحات در سورس ثبت شده‌اند؛ هنوز build کامل، آزمون دیتابیس روی دستگاه و تست رگرسیون تأیید نشده‌اند. نسخه هدف همچنان `0.2.0` و APK ساخته‌شده/قابل نصب تأیید نشده است.


## ایمن‌سازی ارجاع مشتری و بازیابی روابط
- ذخیره مشتری دیگر از سیاست SQLite `REPLACE` استفاده نمی‌کند؛ چون REPLACE می‌تواند رکورد موجود را حذف و شناسه‌ای تازه ایجاد کند و ارجاع فاکتورهای قبلی را بی‌اعتبار کند. اکنون درج با `IGNORE` و سپس به‌روزرسانی اطلاعات مشتری انجام می‌شود.
- پس از بازیابی نسخه پشتیبان، ارتباط شناسه‌ای فاکتورها با فروشگاه‌ها و مشتریان و ارتباط ردیف‌ها با کالاهای بازیابی‌شده دوباره برقرار می‌شود.
- Commitهای کد: `aa0ff6f74822034e598c25b4ee644361cc3bf18a` و `2814288a086a5ebbd0eeb3d15f77c86ff0db6d43`.
- اعتبارسنجی: تغییرات سورس ثبت شده‌اند؛ هنوز تست واقعی restore و اجرای build اندروید انجام/تأیید نشده است. نسخه هدف `0.2.0`؛ APK ساخته‌شده یا قابل نصب تأیید نشده.


## اصلاح مسیر PDF و چاپ — hotfix پس از 0.2.0
- دکمه PDF/اشتراک اکنون فاکتور را بدون خروج زودهنگام از فرم ذخیره می‌کند؛ PDF پس از ساخت برای نمایش باز می‌شود و مسیر اشتراک‌گذاری جداگانه است.
- مسیر چاپ اکنون PDF تازه‌ای از فاکتور فعلی تولید می‌کند و سپس سرویس چاپ اندروید را فراخوانی می‌کند؛ خطاهای تولید PDF وضعیت چاپ معلق را پاک می‌کنند.
- Commitهای اصلاح: `3e4dace4342ea74c1944bd68ebf99de40a353d67` و `1cbba433f09b5619cded4897a1d790a635299197`.
- این اصلاح‌ها هنوز build و تست دستگاهی نشده‌اند. نسخه 0.2.0 که قبلاً CI آن موفق بود، قبل از این hotfixها ساخته شده؛ APK جدید نباید تا تأیید CI منتشر شود.
