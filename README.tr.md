<p align="center"><img src="fastlane/metadata/android/en-US/images/icon.png" width="96" alt="DPIMech logosu"></p>

<h1 align="center">DPIMech for Android</h1>

<p align="center"><b>İnternet sağlayıcının DPI ile engellediği siteleri ve uygulamaları (Discord, YouTube, Roblox…)<br>telefonunda aç. Root ya da uzak sunucu gerekmez.</b></p>

<p align="center">
<a href="https://github.com/halilkhrmn/dpimech-android/releases/latest"><img src="https://img.shields.io/github/v/release/halilkhrmn/dpimech-android?label=s%C3%BCr%C3%BCm" alt="Son sürüm"></a>
<a href="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml"><img src="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/lisans-GPL--3.0-blue" alt="GPL-3.0"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
</p>

<p align="center">
<a href="README.md">English</a> · Türkçe · <a href="README.ru.md">Русский</a> · <a href="README.fa.md">فارسی</a> · <a href="README.ar.md">العربية</a> ·
<a href="https://halilkhrmn.github.io/dpimech-android/">Web sitesi</a>
</p>

> **Bilgisayarda da var:** [Windows, Linux ve macOS için DPIMech](https://github.com/halilkhrmn/dpimech).
> İki uygulama aynı strateji listesini kullanır; sağlayıcında çalışan strateji ikisinde de çalışır.

## İndir

<a href="https://f-droid.org/packages/io.github.halilkhrmn.dpimech/"><img src="https://f-droid.org/badge/get-it-on-tr.png" alt="F-Droid'den edinin" height="80"></a>

| | |
|---|---|
| **F-Droid** | [F-Droid](https://f-droid.org/packages/io.github.halilkhrmn.dpimech/) üzerinden kur; güncellemeler F-Droid uygulamasıyla gelir. |
| **GitHub Releases** | [`dpimech-<sürüm>-universal.apk`](https://github.com/halilkhrmn/dpimech-android/releases/latest) her telefonda çalışır. Aynı sürümde mimariye özel daha küçük APK'lar (çoğu telefon için `arm64-v8a`) ve `SHA256SUMS` dosyası da var. |
| **Obtainium** | Güncellemeleri otomatik almak için `https://github.com/halilkhrmn/dpimech-android` adresini ekle. |

Android 8.0 ve üstü.

## Ekran görüntüleri

<p>
<img src="fastlane/metadata/android/tr/images/phoneScreenshots/1.png" width="19%" alt="Ana sayfa">
<img src="fastlane/metadata/android/tr/images/phoneScreenshots/2.png" width="19%" alt="Kurulum sihirbazı">
<img src="fastlane/metadata/android/tr/images/phoneScreenshots/3.png" width="19%" alt="Strateji Laboratuvarı">
<img src="fastlane/metadata/android/tr/images/phoneScreenshots/4.png" width="19%" alt="Ayarlar">
<img src="fastlane/metadata/android/tr/images/phoneScreenshots/5.png" width="19%" alt="Hakkında">
</p>

## Özellikler

- **Kurulum sihirbazı:** siteleri seç; DPIMech bağlantını test eder ve çalışanı açar.
- **Tüm telefon ya da seçili uygulamalar:** tüm uygulamalar ya da yalnızca seçtiklerin (ör. Discord).
  Seçtiğin siteler stratejiyi test etmek için kullanılır; bulunan strateji uygulamaların tüm
  bağlantılarında çalışır. Profildeki "Yalnızca bu siteler" bunu o sitelerle sınırlar. Tüm telefon
  modunda bütün uygulamaların DNS sorguları Ayarlar'da seçilen DNS sunucusuna gider.
- **Strateji Laboratuvarı:** stratejileri gerçek sitelerde doğrulama turlarıyla dener ve sağlayıcında
  hangisinin çalıştığını gösterir. Bilinen sağlayıcıların önerileri önce denenir.
- **Tek profilde birden çok strateji:** Laboratuvar her siteyi ayrı test edebilir; profil sonra her
  siteye kendi stratejisini uygular. Önceki testler profil başına saklanır. Topluluk listesi
  varsayılan olarak ByeByeDPI'ın listesinden gelir; ByeDPIManager, kendi adresin ya da bir dosya da seçilebilir.
- **Ağa göre otomatik strateji:** yeni bir Wi-Fi'da ya da mobil operatörde çalışanı bulur ve hatırlar.
- Atlatılan uygulamalar için **şifreli DNS (DoH)** (listeden bir sunucu ya da kendi sunucun). İsteğe bağlı **QUIC engeli**, tarayıcıları ve
  YouTube'u atlatmanın çalıştığı TCP'ye geçirir.
- Profil başına **proxy modu**: VPN yerine ByeDPI telefonda SOCKS5 proxy olarak çalışır
  (`127.0.0.1:1080`); proxy ayarı olan uygulamalar (Telegram, Firefox…) içindir. Başka bir VPN'le birlikte çalışır.
- Profil başına **reklam ve izleyici engelleme** (varsayılan kapalı): AdAway gibi seçtiğiniz
  engelleme listeleri, adresiyle eklediğiniz kendi listeleriniz, izin listesi ve son engellenen
  adresler. DNS ile çalışır, bu yüzden bir profil atlatma olmadan yalnızca reklam engelleyici de
  olabilir. İçerikle aynı adresten gelen reklamlar (YouTube, Instagram) bu yolla engellenemez.
- **Canlı durum:** ana ekranda ve bildirimde trafik grafiği, sitelerinin ortalama ping'i ve DNS sayıları.
- **Widget'lar** (istersen her profile bir tane), profili açıp uygulamasını başlatan **kısayollar**,
  **Hızlı Ayarlar kutucuğu**.
- Yeni sürüm gerekmeden güncellenen stratejiler ve topluluk listesi, DNS engeli kontrolü, motoru
  yeniden başlatan bekçi, günlük ve sorun bildirme.
- Tek bir siteyi **hızlı kontrol** (doğrudan ve atlatmayla), profillerin bir dosyaya **yedeği**,
  **telefon açılınca başlatma** ve Android'in her zaman açık VPN'i.
- Türkçe, English, Русский, فارسی, العربية (Farsça ve Arapça yeni: düzeltmelere açığız).
  Material You, açık ve koyu tema.

## Nasıl çalışır

Birçok sağlayıcı engelli siteleri bağlantının ilk paketlerinden, yani TLS el sıkışmasındaki alan
adından tanır. [ByeDPI](https://github.com/hufrea/byedpi) bu paketlerin görünüşünü değiştirir;
filtre onları tanımaz ama site anlamaya devam eder.

DPIMech, Android'in `VpnService` özelliğini yalnızca seçilen uygulamaların trafiğini telefonda
yakalamak için kullanır. Trafiği [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel)
üzerinden ByeDPI'ye verir.

- **VPN hizmeti değildir.** Her bağlantı yine doğrudan siteye gider. Hiçbir şey başkasının sunucusundan
  geçmez ve IP adresin gizlenmez.
- **IP adresiyle engellenen siteler engelli kalır.** Telefondaki bir yöntem bunu aşamaz.
- **Aynı anda tek VPN.** Android yalnızca birine izin verir; başka bir VPN ya da VPN tabanlı reklam
  engelleyici DPIMech ile birlikte çalışamaz.

### İzinler

| İzin | Neden |
|---|---|
| VPN (`BIND_VPN_SERVICE`) | seçilen uygulamaların trafiğini telefonda yakalamak |
| Yüklü uygulamaları görme (`QUERY_ALL_PACKAGES`) | uygulamaya özel profillerdeki uygulama seçici |
| Bildirimler | durum, strateji testi ilerlemesi, "atlatma durdu" |
| Pil optimizasyonunu yok sayma (sorulur, isteğe bağlı) | Android atlatmayı arka planda durdurmasın |
| Açılışta çalışma (`RECEIVE_BOOT_COMPLETED`) | "Telefon açılınca başlat" (siz açmadıkça kapalı) |

### Uygulamanın kendi yaptığı ağ istekleri

- [ipwho.is](https://ipwho.is): sağlayıcının adı; ağa göre hafıza ve öneriler için (IP adresini görür). Her yeni ağda yalnızca otomatik strateji açıkken, yoksa sadece test başlatınca; Ayarlar → "Ağ sağlayıcısını sorgula" ile kapatılır.
- GitHub'daki strateji listeleri (masaüstü deposu ve topluluk listesi).
- Ayarlarda seçilen DNS sunucusuna DNS over HTTPS (varsayılan Cloudflare).
- Strateji Laboratuvarı sırasında test ettiğin siteler.

Analitik yok, hata raporu gönderimi yok, reklam yok.

### Otomasyon (Key Mapper, Tasker…)

**Ayarlar → Diğer uygulamalar açıp kapatabilsin** açıkken (varsayılan kapalı; kapalıyken bu istekler yok sayılır) diğer uygulamalar DPIMech'i açıp kapatabilir. Bir **activity** başlatırlar (broadcast değil: Android 12+ broadcast ile VPN başlatmaya izin vermiyor), ör. Key Mapper'da "Send intent", hedef *Activity*:

```
Action:  io.github.halilkhrmn.dpimech.action.START   (or .STOP, .TOGGLE)
Package: io.github.halilkhrmn.dpimech
Class:   io.github.halilkhrmn.dpimech.automation.AutomationActivity
Extra:   profile = <profile name>   (optional; String)
```

START adı verilen (ya da seçili) profili açar, STOP atlatmayı kapatır, TOGGLE değiştirir. VPN izninin uygulamada bir kez verilmiş olması gerekir.

## Derleme

JDK 17+, Android SDK (platform 37) ve NDK 29 gerekir. Alt modüllerle birlikte klonla:

```sh
git clone --recurse-submodules https://github.com/halilkhrmn/dpimech-android
cd dpimech-android
./gradlew :app:assembleDebug
```

Testler, release derlemesi ve proje yapısı [AGENTS.md](AGENTS.md) dosyasında. İmzalama için
[docs/RELEASING.md](docs/RELEASING.md), plan için [docs/PLAN.md](docs/PLAN.md). Release derlemeleri
yeniden üretilebilir (reproducible).

## Destek

DPIMech ücretsizdir ve öyle kalacak. İşine yaradıysa ve geliştirilmesine destek olmak istersen USDT ile bağış gönderebilirsin:

<img src="site/donate-usdt-trc20.png" width="140" alt="USDT TRC20 QR">

`TPyzVLPQz2wdbX7NmxxQayj8Zap5JKSD8j`

**Ağ: yalnızca Tron (TRC20).** Başka bir ağdan (ERC20, BEP20…) gönderilen coinler kaybolur.

## Teşekkürler

- [ByeDPI](https://github.com/hufrea/byedpi) (hufrea): atlatma motoru.
- [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) (heiher): TUN'dan SOCKS5'e.
- Topluluk stratejileri: [ByeDPIManager](https://github.com/romanvht/ByeDPIManager).
- Masaüstü uygulamasıyla aynı logo [Kim De Vries](https://www.artstation.com/kdevries21) tarafından elle çizildi (yapay zekâ kullanılmadı).

İki motor da APK'nın içinde kaynak koddan derlenir; sonradan çalıştırılabilir dosya indirilmez.

## Lisans

[GPL-3.0-or-later](LICENSE).
