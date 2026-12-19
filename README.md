<p align="center"><img src="fastlane/metadata/android/en-US/images/icon.png" width="96" alt="DPIMech logo"></p>

<h1 align="center">DPIMech for Android</h1>

<p align="center"><b>Open the sites and apps your internet provider blocks with DPI (Discord, YouTube, Roblox…)<br>on your phone, without root and without a remote server.</b></p>

<p align="center">
<a href="https://github.com/halilkhrmn/dpimech-android/releases/latest"><img src="https://img.shields.io/github/v/release/halilkhrmn/dpimech-android?label=release" alt="Latest release"></a>
<a href="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml"><img src="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="GPL-3.0"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
</p>

<p align="center">
English · <a href="README.tr.md">Türkçe</a> · <a href="README.ru.md">Русский</a> · <a href="README.fa.md">فارسی</a> · <a href="README.ar.md">العربية</a> ·
<a href="https://halilkhrmn.github.io/dpimech-android/">Website</a>
</p>

> **Also on the computer:** [DPIMech for Windows, Linux and macOS](https://github.com/halilkhrmn/dpimech)
> uses the same strategies. Both apps share one strategy list, so what works on your provider
> works in both.

## Download

<a href="https://f-droid.org/packages/io.github.halilkhrmn.dpimech/"><img src="https://f-droid.org/badge/get-it-on.png" alt="Get it on F-Droid" height="80"></a>

| | |
|---|---|
| **F-Droid** | Install from [F-Droid](https://f-droid.org/packages/io.github.halilkhrmn.dpimech/); updates come through the F-Droid app. |
| **GitHub Releases** | [`dpimech-<version>-universal.apk`](https://github.com/halilkhrmn/dpimech-android/releases/latest) works on every phone. Smaller per-architecture APKs (`arm64-v8a` for most phones) and `SHA256SUMS` are in the same release. |
| **Obtainium** | Add `https://github.com/halilkhrmn/dpimech-android` to get updates automatically. |

Android 8.0 or newer.

## Screenshots

<p>
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="19%" alt="Home">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="19%" alt="Setup wizard">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="19%" alt="Strategy Lab">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="19%" alt="Settings">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="19%" alt="About">
</p>

## Features

- **Setup wizard:** pick the sites, DPIMech tests your connection and turns on what works.
- **Whole phone or chosen apps:** every app, or only the apps you pick (e.g. Discord). The sites
  you choose are what strategies are tested with; the one found then works for all of the apps'
  connections. "Only these sites" in a profile limits it to those sites. In whole-phone mode every
  app's DNS goes to the DNS server chosen in Settings.
- **Strategy Lab:** tests strategies against real sites, with confirmation rounds, and shows which
  one works on your provider. Presets for known providers are tried first.
- **Several strategies in one profile:** the Lab can test each site on its own, and the profile then
  gives every site its own strategy. Earlier Lab runs are kept per profile. The community list comes
  from ByeByeDPI's list by default, or ByeDPIManager's, your own address or a file.
- **Automatic strategy per network:** on a new Wi-Fi or mobile operator it finds what works and
  remembers it.
- **Encrypted DNS (DoH)** for the bypassed apps (a server from the list or your own), and an optional **QUIC block** so browsers and
  YouTube use TCP, where the bypass works.
- **Proxy mode** per profile: instead of the VPN, ByeDPI runs as a SOCKS5 proxy on the phone
  (`127.0.0.1:1080`) for apps with a proxy setting (Telegram, Firefox…). It runs next to another VPN.
- **Ad and tracker blocking** per profile (off by default): AdAway-style block lists you pick,
  your own lists by address, an allowlist, and the names blocked recently. It works by DNS, so a
  profile can also be an ad blocker only, without the bypass. Ads served from the content's own
  address (YouTube, Instagram) cannot be blocked this way.
- **Live status:** traffic chart, average ping of your sites and DNS counts on the home screen and
  in the notification.
- **Widgets** (one per profile if you like), **launcher shortcuts** that turn a profile on and open
  its app, **Quick Settings tile**.
- **Quick check** of one site (directly and through the bypass), **profile backup** to a file,
  **start on boot** and Android's always-on VPN.
- Strategies updated without a new release, plus a community list; DNS blocking check; watchdog
  that restarts the engine; logs and problem report.
- English, Türkçe, Русский, فارسی, العربية (Persian and Arabic are new: corrections welcome).
  Material You, light and dark.

## How it works

Many providers recognise blocked sites by reading the first packets of a connection (the domain
name in the TLS handshake). [ByeDPI](https://github.com/hufrea/byedpi) changes how those packets
look, so the filter does not recognise them, while the site still understands them.

DPIMech uses Android's `VpnService` only to catch the chosen apps' traffic on the phone and hands
it to ByeDPI through [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel).

- **Not a VPN service.** Every connection still goes straight to the site. Nothing passes through
  anyone else's server, and your IP address is not hidden.
- **Sites blocked by IP address stay blocked.** No local trick helps there.
- **One VPN at a time.** Android allows only one, so another VPN or a VPN-based ad blocker cannot
  run together with DPIMech.

### Permissions

| Permission | Why |
|---|---|
| VPN (`BIND_VPN_SERVICE`) | catch the chosen apps' traffic on the phone |
| See installed apps (`QUERY_ALL_PACKAGES`) | the app picker for per-app profiles |
| Notifications | status, strategy test progress, "bypass stopped" |
| Ignore battery optimisation (asked, optional) | so Android does not stop the bypass in the background |
| Run at startup (`RECEIVE_BOOT_COMPLETED`) | "Start when the phone starts" (off unless you turn it on) |

### Network requests made by the app itself

- [ipwho.is](https://ipwho.is): your provider's name, for the per-network memory and the presets (it sees your IP address). On each new network only with the automatic strategy, otherwise only when you run a test; off in Settings → "Look up the network provider".
- The strategy lists on GitHub (desktop repository and community list).
- DNS over HTTPS to the DNS server chosen in Settings (Cloudflare by default).
- The sites you test, during the Strategy Lab.

No analytics, no crash reporting, no ads.

### Automation (Key Mapper, Tasker…)

Other apps can turn DPIMech on and off once you allow it in **Settings → Allow other apps to turn it on and off** (off by default; while off, such requests are ignored). They start an **activity** (not a broadcast: Android 12+ does not let a broadcast start the VPN), e.g. Key Mapper's "Send intent" with target *Activity*:

```
Action:  io.github.halilkhrmn.dpimech.action.START   (or .STOP, .TOGGLE)
Package: io.github.halilkhrmn.dpimech
Class:   io.github.halilkhrmn.dpimech.automation.AutomationActivity
Extra:   profile = <profile name>   (optional; String)
```

START turns the named (or selected) profile on, STOP turns the bypass off, TOGGLE switches. The VPN permission must have been given once in the app.

## Building

You need JDK 17+, the Android SDK (platform 37) and NDK 29. Clone with submodules:

```sh
git clone --recurse-submodules https://github.com/halilkhrmn/dpimech-android
cd dpimech-android
./gradlew :app:assembleDebug
```

Tests, release builds and the project layout are described in [AGENTS.md](AGENTS.md).
[docs/RELEASING.md](docs/RELEASING.md) covers signing and [docs/PLAN.md](docs/PLAN.md) the plan.
Release builds are reproducible.

## Support

DPIMech is free and stays free. If it helps you and you want to support its development, you can send a donation in USDT:

<img src="site/donate-usdt-trc20.png" width="140" alt="USDT TRC20 QR">

`TPyzVLPQz2wdbX7NmxxQayj8Zap5JKSD8j`

**Network: Tron (TRC20) only.** Coins sent on another network (ERC20, BEP20…) are lost.

## Credits

- [ByeDPI](https://github.com/hufrea/byedpi) by hufrea: the bypass engine.
- [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) by heiher: TUN to SOCKS5.
- Community strategies from [ByeDPIManager](https://github.com/romanvht/ByeDPIManager).
- The logo, the same as the desktop app's, is by [Kim De Vries](https://www.artstation.com/kdevries21), drawn by hand (no AI).

Both engines are built from source inside the APK; nothing executable is downloaded later.

## Licence

[GPL-3.0-or-later](LICENSE).
