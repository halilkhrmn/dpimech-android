<div dir="rtl">

<p align="center"><img src="fastlane/metadata/android/en-US/images/icon.png" width="96" alt="شعار DPIMech"></p>

<h1 align="center">DPIMech for Android</h1>

<p align="center"><b>افتح المواقع والتطبيقات التي يحجبها مزوّد الإنترنت عبر DPI (ديسكورد، روبلوكس، يوتيوب…)<br>على هاتفك، بلا روت وبلا خادم بعيد.</b></p>

<p align="center">
<a href="https://github.com/halilkhrmn/dpimech-android/releases/latest"><img src="https://img.shields.io/github/v/release/halilkhrmn/dpimech-android?label=release" alt="أحدث إصدار"></a>
<a href="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml"><img src="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="GPL-3.0"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
</p>

<p align="center">
<a href="README.md">English</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.ru.md">Русский</a> · <a href="README.fa.md">فارسی</a> · العربية ·
<a href="https://halilkhrmn.github.io/dpimech-android/">الموقع</a>
</p>

> **متوفر للحاسوب أيضًا:** [DPIMech لويندوز ولينكس وماك](https://github.com/halilkhrmn/dpimech)
> يستخدم الاستراتيجيات نفسها. يتشارك التطبيقان قائمة استراتيجيات واحدة، فما يعمل لدى مزوّدك يعمل في كليهما.

> هذه الترجمة جديدة؛ إن وجدت خطأ أو عبارة غير واضحة فافتح بلاغًا (issue) من فضلك.

## التنزيل

<a href="https://f-droid.org/packages/io.github.halilkhrmn.dpimech/"><img src="https://f-droid.org/badge/get-it-on-ar.png" alt="احصل عليه من F-Droid" height="80"></a>

| | |
|---|---|
| **F-Droid** | ثبّته من [F-Droid](https://f-droid.org/packages/io.github.halilkhrmn.dpimech/)؛ تصل التحديثات عبر تطبيق F-Droid. |
| **GitHub Releases** | الملف [`dpimech-<الإصدار>-universal.apk`](https://github.com/halilkhrmn/dpimech-android/releases/latest) يعمل على كل الهواتف. ملفات APK أصغر لكل معمارية (`arm64-v8a` لمعظم الهواتف) و`SHA256SUMS` موجودة في الإصدار نفسه. |
| **Obtainium** | أضف `https://github.com/halilkhrmn/dpimech-android` لتصلك التحديثات تلقائيًا. |

أندرويد 8.0 أو أحدث.

## لقطات الشاشة

<p>
<img src="fastlane/metadata/android/ar/images/phoneScreenshots/1.png" width="19%" alt="الرئيسية">
<img src="fastlane/metadata/android/ar/images/phoneScreenshots/2.png" width="19%" alt="معالج الإعداد">
<img src="fastlane/metadata/android/ar/images/phoneScreenshots/3.png" width="19%" alt="مختبر الاستراتيجيات">
<img src="fastlane/metadata/android/ar/images/phoneScreenshots/4.png" width="19%" alt="الإعدادات">
<img src="fastlane/metadata/android/ar/images/phoneScreenshots/5.png" width="19%" alt="حول">
</p>

## الميزات

- **معالج إعداد:** اختر المواقع، فيختبر DPIMech اتصالك ويشغّل ما يعمل.
- **الهاتف كله أو تطبيقات مختارة:** كل التطبيقات أو التي تختارها فقط (مثل ديسكورد). تُختبر الاستراتيجيات
  على المواقع المختارة، ثم تعمل الاستراتيجية الموجودة لكل اتصالات التطبيقات. ويقصرها خيار
  «هذه المواقع فقط» في الملف على تلك المواقع. وفي وضع الهاتف كله يذهب DNS لكل التطبيقات إلى
  خادم DNS المختار في الإعدادات.
- **مختبر الاستراتيجيات:** يختبر الاستراتيجيات على مواقع حقيقية مع جولات تأكيد، ويُظهر أيها يعمل لدى مزوّدك.
- **عدة استراتيجيات في ملف واحد:** يمكن للمختبر اختبار كل موقع على حدة، ثم يعطي الملف كل موقع
  استراتيجيته. تُحفظ الاختبارات السابقة لكل ملف. تأتي قائمة المجتمع افتراضيًا من ByeByeDPI؛ ويمكن
  اختيار ByeDPIManager أو عنوانك الخاص أو ملف.
- **استراتيجية تلقائية لكل شبكة:** على شبكة Wi-Fi أو مشغّل جوال جديد تجد ما يعمل وتحفظه.
- **DNS مشفّر (DoH)** للتطبيقات التي تحصل على التجاوز (خادم من القائمة أو خادمك الخاص)، و**حجب اختياري لـ QUIC** حتى تستخدم المتصفحات ويوتيوب
  بروتوكول TCP حيث يعمل التجاوز.
- **وضع الوكيل** لكل ملف: بدل VPN يعمل ByeDPI كوكيل SOCKS5 على الهاتف
  (`127.0.0.1:1080`) للتطبيقات التي فيها إعداد وكيل (تيليغرام، فايرفوكس…). يعمل بجانب VPN آخر.
- **حجب الإعلانات وأدوات التتبع** لكل ملف (مطفأ افتراضيًا): قوائم حجب تختارها كما في AdAway،
  وقوائمك الخاصة بعنوانها، وقائمة سماح، والأسماء المحجوبة مؤخرًا. يعمل عبر DNS، لذا يمكن أن يكون
  الملف حاجبًا للإعلانات فقط دون تجاوز. لا يمكن حجب الإعلانات القادمة من عنوان المحتوى نفسه
  (يوتيوب، إنستغرام) بهذه الطريقة.
- **حالة مباشرة:** مخطط الحركة ومتوسط زمن الاستجابة للمواقع وعدد استعلامات DNS في الشاشة الرئيسية والإشعار.
- **أدوات** (أداة لكل ملف إن شئت)، و**اختصارات** تشغّل ملفًا وتفتح تطبيقه، و**مربع الإعدادات السريعة**.
- **فحص سريع** لموقع واحد، و**نسخ احتياطي** للملفات في ملف، و**البدء عند تشغيل الهاتف** وVPN دائم التشغيل في أندرويد.
- العربية، فارسی، English، Türkçe، Русский. Material You، فاتح وداكن.

## كيف يعمل

يتعرّف كثير من المزوّدين على المواقع المحجوبة من الحزم الأولى للاتصال (اسم النطاق في مصافحة TLS).
يغيّر [ByeDPI](https://github.com/hufrea/byedpi) شكل هذه الحزم فلا يتعرّف عليها المرشّح، بينما يفهمها الموقع.

يستخدم DPIMech خدمة `VpnService` في أندرويد فقط لالتقاط حركة التطبيقات المختارة على الهاتف، ويمرّرها إلى
ByeDPI عبر [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel).

- **ليس خدمة VPN.** يذهب كل اتصال مباشرة إلى الموقع. لا يمر شيء عبر خادم أي أحد آخر، ولا يُخفى عنوان IP الخاص بك.
- **تبقى المواقع المحجوبة بعنوان IP محجوبة.** لا تنفع أي حيلة محلية هنا.
- **شبكة VPN واحدة في الوقت نفسه.** يسمح أندرويد بواحدة فقط.

### الأذونات

| الإذن | السبب |
|---|---|
| VPN (`BIND_VPN_SERVICE`) | التقاط حركة التطبيقات المختارة على الهاتف |
| رؤية التطبيقات المثبّتة (`QUERY_ALL_PACKAGES`) | اختيار التطبيقات في الملفات |
| الإشعارات | الحالة، تقدّم اختبار الاستراتيجيات، «توقّف التجاوز» |
| تجاهل تحسين البطارية (يُطلب، اختياري) | حتى لا يوقف أندرويد التجاوز في الخلفية |
| التشغيل عند الإقلاع (`RECEIVE_BOOT_COMPLETED`) | «البدء عند تشغيل الهاتف» (متوقف ما لم تفعّله) |

### طلبات الشبكة التي يجريها التطبيق نفسه

- [ipwho.is](https://ipwho.is): اسم مزوّدك، لذاكرة كل شبكة والإعدادات المقترحة (يرى عنوان IP الخاص بك). في كل شبكة جديدة فقط مع الاستراتيجية التلقائية، وإلا فعند الاختبار فقط؛ الإيقاف: الإعدادات ← «التعرّف على مزوّد الشبكة».
- قوائم الاستراتيجيات على GitHub (مستودع نسخة الحاسوب وقائمة المجتمع).
- DNS over HTTPS إلى خادم DNS المختار في الإعدادات (Cloudflare افتراضيًا).
- المواقع التي تختبرها في مختبر الاستراتيجيات أو الفحص السريع.

لا تحليلات، ولا تقارير أعطال، ولا إعلانات.

### الأتمتة (Key Mapper وTasker…)

يمكن للتطبيقات الأخرى تشغيل DPIMech وإيقافه إذا سمحت بذلك في **الإعدادات ← السماح للتطبيقات الأخرى بالتشغيل والإيقاف** (متوقف افتراضيًا؛ وعندها تُتجاهل هذه الطلبات). تبدأ هذه التطبيقات **activity** (وليس broadcast: لا يسمح Android 12+ بتشغيل VPN من broadcast)، مثل «Send intent» في Key Mapper بهدف *Activity*:

```
Action:  io.github.halilkhrmn.dpimech.action.START   (or .STOP, .TOGGLE)
Package: io.github.halilkhrmn.dpimech
Class:   io.github.halilkhrmn.dpimech.automation.AutomationActivity
Extra:   profile = <profile name>   (optional; String)
```

يشغّل START الملف المسمّى (أو المحدد)، ويوقف STOP التجاوز، ويبدّل TOGGLE بينهما. يجب منح إذن VPN مرة واحدة في التطبيق.

## البناء

تحتاج JDK 17 أو أحدث، وAndroid SDK (المنصة 37) وNDK 29. انسخ المستودع مع الوحدات الفرعية:

```sh
git clone --recurse-submodules https://github.com/halilkhrmn/dpimech-android
cd dpimech-android
./gradlew :app:assembleDebug
```

الاختبارات وبناء الإصدارات وبنية المشروع موضحة في [AGENTS.md](AGENTS.md). بناء الإصدارات قابل لإعادة الإنتاج.

## الدعم

DPIMech مجاني وسيبقى مجانيًا. إذا أفادك وأردت دعم تطويره، يمكنك إرسال تبرع بعملة USDT:

<img src="site/donate-usdt-trc20.png" width="140" alt="USDT TRC20 QR">

`TPyzVLPQz2wdbX7NmxxQayj8Zap5JKSD8j`

**الشبكة: Tron (TRC20) فقط.** العملات المرسلة عبر شبكة أخرى (ERC20، BEP20…) تضيع.

## شكر وتقدير

- [ByeDPI](https://github.com/hufrea/byedpi) من hufrea: محرّك التجاوز.
- [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) من heiher: من TUN إلى SOCKS5.
- استراتيجيات المجتمع من [ByeDPIManager](https://github.com/romanvht/ByeDPIManager).
- الشعار، وهو نفسه في نسخة الحاسوب، رسمه [Kim De Vries](https://www.artstation.com/kdevries21) باليد (دون ذكاء اصطناعي).

يُبنى المحرّكان من الشيفرة المصدرية داخل ملف APK؛ لا يُنزَّل أي ملف تنفيذي لاحقًا.

## الرخصة

[GPL-3.0-or-later](LICENSE).

</div>
