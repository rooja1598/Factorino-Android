# Factorino v2 — معماری هدف

## هدف
بازآرایی تدریجی اپلیکیشن بومی اندروید فاکتورینو بدون شکستن داده‌های نسخه موجود. زبان فعلی Java حفظ می‌شود؛ رابط XML و ViewBinding مبنای توسعه است. شاخه `main` مرجع نسخه فعلی و دست‌نخورده باقی می‌ماند.

## اصول غیرقابل‌مذاکره
- Native Android؛ بدون WebView.
- جداسازی رابط، منطق کسب‌وکار، دسترسی داده و سرویس‌های سند.
- حفظ سازگاری داده‌های موجود و مهاجرت افزایشی و غیرمخرب.
- محاسبات مالی فقط در لایه Domain؛ UI منبع حقیقت محاسبات نیست.
- تمام مبلغ‌ها با واحد تومان و نوع صحیح ۶۴ بیتی ذخیره و محاسبه شوند.
- حذف کامل مالیات از رابط و منطق نسخه جدید؛ داده تاریخی مالیات در رکوردهای قدیمی بدون بازنویسی مبلغ نهایی حفظ شود.
- ترتیب جدول فاکتور از راست به چپ: کد کالا، نام محصول، تعداد، قیمت واحد، قیمت کل، تخفیف.
- تخفیف هر ردیف از نوع NONE، PERCENT یا AMOUNT است.
- هر تغییر ساختاری همراه تست واحد/مهاجرت و مستندات باشد.

## لایه‌ها و مسئولیت‌ها

### app
- نقطه ورود، پیکربندی برنامه، تزریق وابستگی‌ها و ناوبری سطح بالا.
- Activityها فقط میزبان UI باشند؛ منطق کسب‌وکار و SQL در Activity قرار نگیرد.

### core/common
- نتیجه عملیات، خطاهای دامنه، ابزارهای رشته/عدد/تاریخ و قراردادهای مشترک.

### core/domain
- مدل‌های دامنه و UseCaseها.
- موتور محاسبات فاکتور و اعتبارسنجی مستقل از Android و SQLite.

### core/database
- SQLiteOpenHelper فعلی در گام اول به این لایه منتقل شود.
- تعریف schema، DAO/Queryها، transactionها و migrationها.
- Room فقط در صورت توجیه فنی و با برنامه مهاجرت مستقل؛ مهاجرت اجباری به Room در این فاز انجام نشود.

### core/data
- Repositoryها، Mapperها و DataSourceها.
- پنهان‌سازی جزئیات SQLite از لایه‌های بالاتر.

### core/ui
- اجزای بصری مشترک، قالب RTL، تم و ابزارهای نمایش.

### feature modules
- home، stores، customers، products، invoices، preview، stamp، pdf، sharing، reports، backup و settings.
- هر feature شامل UI، ViewModel/Controller سبک، قراردادهای ورودی و خروجی و تست مرتبط باشد.
- در صورت فعلی‌بودن معماری Java، الگوی ViewModel تنها در صورت وجود وابستگی سازگار اضافه شود؛ انتقال زبان یا چارچوب هم‌زمان با بازآرایی انجام نشود.

## نقشه انتقال از کد فعلی
- MainActivity و navigation: app + feature/home
- کلاس داخلی SQLiteOpenHelper: core/database
- InvoiceMath: core/domain/calculation
- ItemRow و فرم ردیف: feature/invoices
- saveInvoice و fillInvoice: feature/invoices + Repository/UseCase
- stores و storeDialog: feature/stores
- customers: feature/customers
- products و productDialog: feature/products
- manageUnits: feature/units
- exportPdf: feature/pdf
- startSystemPrint: feature/sharing
- createBackup و importBackup: feature/backup
- مهر و امضا: feature/stamp و core/data
- reports: feature/reports
- settings: feature/settings

## ترتیب اجرا
1. تثبیت قراردادهای دامنه و تست‌های InvoiceMath.
2. جداسازی لایه دیتابیس و Repository بدون تغییر رفتار کاربر.
3. مهاجرت SQLite نسخه ۱۰ به ۱۱ با حفظ داده‌ها.
4. انتقال محاسبات به Domain و تثبیت تخفیف ردیفی.
5. اصلاح جدول فاکتور و حذف مالیات از جریان جدید.
6. انتقال تدریجی featureها و افزودن تست‌های رگرسیون.
7. ساخت و بررسی APK در CI؛ تست دستگاهی جداگانه.

## نسخه‌بندی
این فاز معماری و پایگاه داده با هدف نسخه 0.2.0 پیش می‌رود. این شماره هدف است، نه ادعای وجود APK. نسخه فقط پس از build موفق و انتشار artifact به‌عنوان APK ساخته‌شده گزارش می‌شود؛ نصب و تست دستگاهی نیز جداگانه ثبت می‌شود.
