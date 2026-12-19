<div dir="rtl">

<p align="center"><img src="fastlane/metadata/android/en-US/images/icon.png" width="96" alt="نشان DPIMech"></p>

<h1 align="center">DPIMech for Android</h1>

<p align="center"><b>سایت‌ها و برنامه‌هایی را که سرویس‌دهندهٔ اینترنت با DPI مسدود می‌کند (یوتیوب، اینستاگرام، دیسکورد…)<br>روی گوشی خود باز کنید، بدون روت و بدون سرور راه‌دور.</b></p>

<p align="center">
<a href="https://github.com/halilkhrmn/dpimech-android/releases/latest"><img src="https://img.shields.io/github/v/release/halilkhrmn/dpimech-android?label=release" alt="آخرین نسخه"></a>
<a href="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml"><img src="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="GPL-3.0"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
</p>

<p align="center">
<a href="README.md">English</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.ru.md">Русский</a> · فارسی · <a href="README.ar.md">العربية</a> ·
<a href="https://halilkhrmn.github.io/dpimech-android/">وب‌سایت</a>
</p>

> **روی رایانه هم هست:** [DPIMech برای ویندوز، لینوکس و مک](https://github.com/halilkhrmn/dpimech)
> از همان راهبردها استفاده می‌کند. هر دو برنامه یک فهرست راهبرد مشترک دارند، پس آنچه روی
> سرویس‌دهندهٔ شما کار می‌کند در هر دو کار می‌کند.

> این ترجمه تازه است؛ اگر جایی نادرست یا نامفهوم است، لطفاً یک issue باز کنید.

## دریافت

<a href="https://f-droid.org/packages/io.github.halilkhrmn.dpimech/"><img src="https://f-droid.org/badge/get-it-on-fa.png" alt="دریافت از F-Droid" height="80"></a>

| | |
|---|---|
| **F-Droid** | از [F-Droid](https://f-droid.org/packages/io.github.halilkhrmn.dpimech/) نصب کنید؛ به‌روزرسانی‌ها از طریق برنامهٔ F-Droid می‌رسند. |
| **GitHub Releases** | فایل [`dpimech-<نسخه>-universal.apk`](https://github.com/halilkhrmn/dpimech-android/releases/latest) روی هر گوشی کار می‌کند. APKهای کوچک‌تر برای هر معماری (`arm64-v8a` برای بیشتر گوشی‌ها) و `SHA256SUMS` در همان نسخه هستند. |
| **Obtainium** | نشانی `https://github.com/halilkhrmn/dpimech-android` را اضافه کنید تا به‌روزرسانی‌ها خودکار برسند. |

اندروید ۸٫۰ یا جدیدتر.

## تصویرها

<p>
<img src="fastlane/metadata/android/fa/images/phoneScreenshots/1.png" width="19%" alt="خانه">
<img src="fastlane/metadata/android/fa/images/phoneScreenshots/2.png" width="19%" alt="راهنمای راه‌اندازی">
<img src="fastlane/metadata/android/fa/images/phoneScreenshots/3.png" width="19%" alt="آزمایشگاه راهبرد">
<img src="fastlane/metadata/android/fa/images/phoneScreenshots/4.png" width="19%" alt="تنظیمات">
<img src="fastlane/metadata/android/fa/images/phoneScreenshots/5.png" width="19%" alt="درباره">
</p>

## قابلیت‌ها

- **راهنمای راه‌اندازی:** سایت‌ها را انتخاب کنید؛ DPIMech اتصال شما را می‌آزماید و تنظیم کارآمد را روشن می‌کند.
- **کل گوشی یا برنامه‌های دلخواه:** همهٔ برنامه‌ها یا فقط برنامه‌هایی که انتخاب می‌کنید. راهبردها با
  سایت‌های انتخاب‌شده آزموده می‌شوند و راهبرد یافته‌شده برای همهٔ اتصال‌های برنامه‌ها کار می‌کند.
  «فقط همین سایت‌ها» در نمایه آن را به همان سایت‌ها محدود می‌کند. در حالت کل گوشی، DNS همهٔ
  برنامه‌ها به سرور DNS انتخاب‌شده در تنظیمات می‌رود.
- **آزمایشگاه راهبرد:** راهبردها را روی سایت‌های واقعی با دورهای تأیید می‌آزماید و نشان می‌دهد کدام روی
  سرویس‌دهندهٔ شما کار می‌کند.
- **چند راهبرد در یک نمایه:** آزمایشگاه می‌تواند هر سایت را جداگانه بیازماید و نمایه به هر سایت
  راهبرد خودش را می‌دهد. آزمون‌های قبلی برای هر نمایه نگه داشته می‌شوند. فهرست جامعه به‌طور پیش‌فرض
  از ByeByeDPI می‌آید؛ ByeDPIManager، نشانی خودتان یا یک فایل هم قابل انتخاب است.
- **راهبرد خودکار برای هر شبکه:** در Wi-Fi یا اپراتور همراه جدید، راهبرد کارآمد را پیدا می‌کند و به خاطر می‌سپارد.
- **DNS رمزگذاری‌شده (DoH)** برای برنامه‌هایی که دور زدن دارند (سروری از فهرست یا سرور خودتان)، و **مسدودسازی اختیاری QUIC** تا مرورگرها و
  یوتیوب از TCP استفاده کنند که دور زدن روی آن کار می‌کند.
- **حالت پراکسی** برای هر نمایه: به‌جای VPN، ByeDPI روی گوشی به‌صورت پراکسی SOCKS5 اجرا می‌شود
  (`127.0.0.1:1080`) برای برنامه‌هایی که تنظیم پراکسی دارند (تلگرام، فایرفاکس…). کنار VPN دیگر کار می‌کند.
- **مسدودسازی تبلیغات و ردیاب‌ها** برای هر نمایه (پیش‌فرض خاموش): فهرست‌های مسدودسازی به انتخاب
  شما مانند AdAway، فهرست‌های خودتان با نشانی، فهرست مجاز و نام‌های اخیراً مسدودشده. با DNS کار
  می‌کند، پس یک نمایه می‌تواند بدون دور زدن فقط مسدودکنندهٔ تبلیغات باشد. تبلیغاتی که از همان نشانی
  محتوا می‌آیند (یوتیوب، اینستاگرام) این‌گونه مسدود نمی‌شوند.
- **وضعیت زنده:** نمودار ترافیک، میانگین پینگ سایت‌ها و شمار DNS در صفحهٔ اصلی و اعلان.
- **ابزارک‌ها**، **میان‌برهایی** که نمایه را روشن و برنامه‌اش را باز می‌کنند، **کاشی تنظیمات سریع**.
- **بررسی سریع** یک سایت، **پشتیبان‌گیری** از نمایه‌ها در یک فایل، **شروع با روشن شدن گوشی** و VPN همیشه روشن اندروید.
- فارسی، العربية، English، Türkçe، Русский. Material You، روشن و تیره.

## چگونه کار می‌کند

بسیاری از سرویس‌دهندگان سایت‌های مسدود را از نخستین بسته‌های اتصال (نام دامنه در دست‌دهی TLS) می‌شناسند.
[ByeDPI](https://github.com/hufrea/byedpi) شکل این بسته‌ها را تغییر می‌دهد تا فیلتر آن‌ها را نشناسد، اما
سایت همچنان آن‌ها را می‌فهمد.

DPIMech از `VpnService` اندروید فقط برای گرفتن ترافیک برنامه‌های انتخاب‌شده روی گوشی استفاده می‌کند و آن را
از راه [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) به ByeDPI می‌دهد.

- **سرویس VPN نیست.** هر اتصال همچنان مستقیم به سایت می‌رود. از سرور هیچ‌کس دیگری عبور نمی‌کند و نشانی IP شما پنهان نمی‌شود.
- **سایت‌هایی که با نشانی IP مسدود شده‌اند مسدود می‌مانند.** در شبکه‌هایی که با فهرست سفید یا مسدودسازی IP
  کار می‌کنند، DPIMech ممکن است کمکی نکند.
- **در هر زمان یک VPN.** اندروید فقط یکی را اجازه می‌دهد.

### مجوزها

| مجوز | چرا |
|---|---|
| VPN (`BIND_VPN_SERVICE`) | گرفتن ترافیک برنامه‌های انتخاب‌شده روی گوشی |
| دیدن برنامه‌های نصب‌شده (`QUERY_ALL_PACKAGES`) | انتخاب برنامه در نمایه‌ها |
| اعلان‌ها | وضعیت، پیشرفت آزمون راهبرد، «دور زدن متوقف شد» |
| نادیده گرفتن بهینه‌سازی باتری (پرسیده می‌شود، اختیاری) | تا اندروید دور زدن را در پس‌زمینه متوقف نکند |
| اجرا هنگام روشن شدن (`RECEIVE_BOOT_COMPLETED`) | «شروع با روشن شدن گوشی» (تا خودتان روشن نکنید خاموش است) |

### درخواست‌های شبکه‌ای که خود برنامه انجام می‌دهد

- [ipwho.is](https://ipwho.is): نام سرویس‌دهندهٔ شما، برای حافظهٔ هر شبکه و پیشنهادها (نشانی IP شما را می‌بیند). در هر شبکهٔ تازه فقط با راهبرد خودکار، وگرنه فقط هنگام آزمون؛ خاموش کردن: تنظیمات ← «شناسایی سرویس‌دهندهٔ شبکه».
- فهرست‌های راهبرد در GitHub (مخزن نسخهٔ رایانه و فهرست انجمن).
- DNS over HTTPS به سرور DNS انتخاب‌شده در تنظیمات (به‌طور پیش‌فرض Cloudflare).
- سایت‌هایی که در آزمایشگاه راهبرد یا بررسی سریع می‌آزمایید.

بدون تحلیل، بدون گزارش خرابی، بدون تبلیغ.

### خودکارسازی (Key Mapper، Tasker…)

اگر در **تنظیمات ← اجازه به برنامه‌های دیگر برای روشن و خاموش کردن** اجازه دهید (پیش‌فرض خاموش؛ در این حالت این درخواست‌ها نادیده گرفته می‌شوند)، برنامه‌های دیگر می‌توانند DPIMech را روشن و خاموش کنند. آن‌ها یک **activity** اجرا می‌کنند (نه broadcast: اندروید ۱۲ به بعد اجازه نمی‌دهد broadcast وی‌پی‌ان را روشن کند)، مثلاً «Send intent» در Key Mapper با هدف *Activity*:

```
Action:  io.github.halilkhrmn.dpimech.action.START   (or .STOP, .TOGGLE)
Package: io.github.halilkhrmn.dpimech
Class:   io.github.halilkhrmn.dpimech.automation.AutomationActivity
Extra:   profile = <profile name>   (optional; String)
```

START نمایهٔ نام‌برده (یا انتخاب‌شده) را روشن می‌کند، STOP دور زدن را خاموش می‌کند و TOGGLE جابه‌جا می‌کند. مجوز VPN باید یک بار در برنامه داده شده باشد.

## ساختن

به JDK 17 یا بالاتر، Android SDK (پلتفرم 37) و NDK 29 نیاز دارید. همراه با زیرماژول‌ها کلون کنید:

```sh
git clone --recurse-submodules https://github.com/halilkhrmn/dpimech-android
cd dpimech-android
./gradlew :app:assembleDebug
```

آزمون‌ها، ساخت نسخهٔ انتشار و ساختار پروژه در [AGENTS.md](AGENTS.md) آمده‌اند. ساخت‌های انتشار بازتولیدپذیرند.

## حمایت

DPIMech رایگان است و رایگان می‌ماند. اگر به کارتان آمد و می‌خواهید از توسعهٔ آن حمایت کنید، می‌توانید کمک خود را با USDT بفرستید:

<img src="site/donate-usdt-trc20.png" width="140" alt="USDT TRC20 QR">

`TPyzVLPQz2wdbX7NmxxQayj8Zap5JKSD8j`

**شبکه: فقط Tron (TRC20).** سکه‌هایی که در شبکهٔ دیگری (ERC20، BEP20…) فرستاده شوند از بین می‌روند.

## سپاس

- [ByeDPI](https://github.com/hufrea/byedpi) از hufrea: موتور دور زدن.
- [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) از heiher: از TUN به SOCKS5.
- راهبردهای انجمن از [ByeDPIManager](https://github.com/romanvht/ByeDPIManager).
- لوگو، همان لوگوی نسخهٔ رایانه، را [Kim De Vries](https://www.artstation.com/kdevries21) با دست کشیده است (بدون هوش مصنوعی).

هر دو موتور از کد منبع درون APK ساخته می‌شوند؛ بعداً هیچ فایل اجرایی دانلود نمی‌شود.

## مجوز

[GPL-3.0-or-later](LICENSE).

</div>
