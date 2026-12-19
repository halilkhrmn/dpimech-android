<p align="center"><img src="fastlane/metadata/android/en-US/images/icon.png" width="96" alt="Логотип DPIMech"></p>

<h1 align="center">DPIMech for Android</h1>

<p align="center"><b>Открывайте сайты и приложения, которые провайдер блокирует через DPI (Discord, YouTube, Roblox…),<br>прямо на телефоне — без root и без удалённого сервера.</b></p>

<p align="center">
<a href="https://github.com/halilkhrmn/dpimech-android/releases/latest"><img src="https://img.shields.io/github/v/release/halilkhrmn/dpimech-android?label=%D0%B2%D0%B5%D1%80%D1%81%D0%B8%D1%8F" alt="Последняя версия"></a>
<a href="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml"><img src="https://github.com/halilkhrmn/dpimech-android/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="GPL-3.0"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
</p>

<p align="center">
<a href="README.md">English</a> · <a href="README.tr.md">Türkçe</a> · Русский · <a href="README.fa.md">فارسی</a> · <a href="README.ar.md">العربية</a> ·
<a href="https://halilkhrmn.github.io/dpimech-android/">Сайт</a>
</p>

> **Есть и для компьютера:** [DPIMech для Windows, Linux и macOS](https://github.com/halilkhrmn/dpimech).
> Оба приложения используют один список стратегий: что работает у вашего провайдера, работает в обоих.

## Скачать

<a href="https://f-droid.org/packages/io.github.halilkhrmn.dpimech/"><img src="https://f-droid.org/badge/get-it-on-ru.png" alt="Скачать на F-Droid" height="80"></a>

| | |
|---|---|
| **F-Droid** | Установите из [F-Droid](https://f-droid.org/packages/io.github.halilkhrmn.dpimech/); обновления приходят через приложение F-Droid. |
| **GitHub Releases** | [`dpimech-<версия>-universal.apk`](https://github.com/halilkhrmn/dpimech-android/releases/latest) работает на любом телефоне. В том же выпуске есть APK поменьше для отдельных архитектур (`arm64-v8a` для большинства телефонов) и `SHA256SUMS`. |
| **Obtainium** | Добавьте `https://github.com/halilkhrmn/dpimech-android`, чтобы получать обновления автоматически. |

Android 8.0 и новее.

## Скриншоты

<p>
<img src="fastlane/metadata/android/ru/images/phoneScreenshots/1.png" width="19%" alt="Главный экран">
<img src="fastlane/metadata/android/ru/images/phoneScreenshots/2.png" width="19%" alt="Мастер настройки">
<img src="fastlane/metadata/android/ru/images/phoneScreenshots/3.png" width="19%" alt="Лаборатория стратегий">
<img src="fastlane/metadata/android/ru/images/phoneScreenshots/4.png" width="19%" alt="Настройки">
<img src="fastlane/metadata/android/ru/images/phoneScreenshots/5.png" width="19%" alt="О приложении">
</p>

## Возможности

- **Мастер настройки:** выберите сайты — DPIMech проверит подключение и включит то, что работает.
- **Весь телефон или выбранные приложения:** все приложения или только выбранные (например, Discord).
  На выбранных сайтах проверяются стратегии; найденная работает для всех соединений приложений.
  «Только эти сайты» в профиле ограничивает её этими сайтами. В режиме «весь телефон» DNS всех
  приложений идёт на DNS-сервер, выбранный в настройках.
- **Лаборатория стратегий:** проверяет стратегии на реальных сайтах с повторными раундами и показывает,
  что работает у вашего провайдера. Пресеты для известных провайдеров проверяются первыми.
- **Несколько стратегий в одном профиле:** Лаборатория может проверить каждый сайт отдельно, и профиль
  даёт каждому сайту свою стратегию. Прошлые тесты хранятся для каждого профиля. Список сообщества
  по умолчанию берётся у ByeByeDPI; можно выбрать ByeDPIManager, свой адрес или файл.
- **Автостратегия для каждой сети:** в новой сети Wi-Fi или у нового оператора находит рабочую
  стратегию и запоминает её.
- **Шифрованный DNS (DoH)** для приложений с обходом (сервер из списка или свой) и **блокировка QUIC** по желанию, чтобы браузеры и
  YouTube шли через TCP, где обход работает.
- **Режим прокси** в профиле: вместо VPN ByeDPI работает как SOCKS5-прокси на телефоне
  (`127.0.0.1:1080`) для приложений с настройкой прокси (Telegram, Firefox…). Работает вместе с другим VPN.
- **Блокировка рекламы и трекеров** в профиле (по умолчанию выключена): списки блокировки на выбор,
  как в AdAway, свои списки по адресу, список исключений и недавно заблокированные имена. Работает
  через DNS, поэтому профиль может быть и просто блокировщиком рекламы, без обхода. Рекламу с того же
  адреса, что и контент (YouTube, Instagram), так не заблокировать.
- **Состояние в реальном времени:** график трафика, средний пинг сайтов и счётчики DNS на главном
  экране и в уведомлении.
- **Виджеты** (можно по одному на профиль), **ярлыки**, которые включают профиль и открывают его
  приложение, **плитка быстрых настроек**.
- Стратегии обновляются без нового выпуска, есть список сообщества; проверка блокировки через DNS;
  перезапуск движка при сбое; журнал и отчёт о проблеме.
- **Быстрая проверка** одного сайта (напрямую и через обход), **резервная копия** профилей в файл,
  **запуск при включении** и постоянная VPN Android.
- Русский, English, Türkçe, فارسی, العربية (персидский и арабский новые: исправления приветствуются).
  Material You, светлая и тёмная тема.

## Как это работает

Многие провайдеры узнают заблокированные сайты по первым пакетам соединения (имени домена в
TLS-рукопожатии). [ByeDPI](https://github.com/hufrea/byedpi) меняет вид этих пакетов: фильтр их не
распознаёт, а сайт по-прежнему понимает.

DPIMech использует `VpnService` Android только для перехвата трафика выбранных приложений на телефоне
и передаёт его в ByeDPI через [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel).

- **Это не VPN-сервис.** Каждое соединение идёт напрямую к сайту. Ничего не проходит через чужие
  серверы, IP-адрес не скрывается.
- **Сайты, заблокированные по IP, остаются заблокированными.** Локальные приёмы здесь не помогают.
- **Одна VPN одновременно.** Android допускает только одну, поэтому другая VPN или блокировщик рекламы
  на основе VPN не могут работать вместе с DPIMech.

### Разрешения

| Разрешение | Зачем |
|---|---|
| VPN (`BIND_VPN_SERVICE`) | перехват трафика выбранных приложений на телефоне |
| Список установленных приложений (`QUERY_ALL_PACKAGES`) | выбор приложений для профилей |
| Уведомления | состояние, ход теста стратегий, «обход остановлен» |
| Игнорировать оптимизацию батареи (по запросу, необязательно) | чтобы Android не останавливал обход в фоне |
| Запуск при включении (`RECEIVE_BOOT_COMPLETED`) | «Запускать при включении телефона» (выключено, пока вы не включите) |

### Сетевые запросы самого приложения

- [ipwho.is](https://ipwho.is): название провайдера — для памяти по сетям и пресетов (сервис видит ваш IP). В каждой новой сети — только при автоматической стратегии, иначе только при запуске теста; отключается: Настройки → «Определять провайдера».
- Списки стратегий на GitHub (репозиторий версии для компьютера и список сообщества).
- DNS over HTTPS к DNS-серверу, выбранному в настройках (по умолчанию Cloudflare).
- Сайты, которые вы проверяете в лаборатории стратегий.

Никакой аналитики, отчётов о сбоях и рекламы.

### Автоматизация (Key Mapper, Tasker…)

Другие приложения могут включать и выключать DPIMech, если это разрешено в **Настройки → Разрешить другим приложениям включать и выключать** (по умолчанию выключено; тогда такие запросы игнорируются). Они запускают **activity** (не broadcast: Android 12+ не даёт запустить VPN из broadcast), например «Send intent» в Key Mapper с целью *Activity*:

```
Action:  io.github.halilkhrmn.dpimech.action.START   (or .STOP, .TOGGLE)
Package: io.github.halilkhrmn.dpimech
Class:   io.github.halilkhrmn.dpimech.automation.AutomationActivity
Extra:   profile = <profile name>   (optional; String)
```

START включает указанный (или выбранный) профиль, STOP выключает обход, TOGGLE переключает. Разрешение VPN должно быть выдано в приложении хотя бы раз.

## Сборка

Нужны JDK 17+, Android SDK (платформа 37) и NDK 29. Клонируйте вместе с подмодулями:

```sh
git clone --recurse-submodules https://github.com/halilkhrmn/dpimech-android
cd dpimech-android
./gradlew :app:assembleDebug
```

Тесты, release-сборка и устройство проекта описаны в [AGENTS.md](AGENTS.md), подпись — в
[docs/RELEASING.md](docs/RELEASING.md), план — в [docs/PLAN.md](docs/PLAN.md). Release-сборки
воспроизводимы.

## Поддержка

DPIMech бесплатен и останется бесплатным. Если он вам помог и вы хотите поддержать разработку, можно отправить пожертвование в USDT:

<img src="site/donate-usdt-trc20.png" width="140" alt="USDT TRC20 QR">

`TPyzVLPQz2wdbX7NmxxQayj8Zap5JKSD8j`

**Сеть: только Tron (TRC20).** Монеты, отправленные в другой сети (ERC20, BEP20…), будут потеряны.

## Благодарности

- [ByeDPI](https://github.com/hufrea/byedpi) (hufrea): движок обхода.
- [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) (heiher): TUN → SOCKS5.
- Стратегии сообщества из [ByeDPIManager](https://github.com/romanvht/ByeDPIManager).
- Логотип, как у версии для компьютера, нарисовал от руки [Kim De Vries](https://www.artstation.com/kdevries21) (без ИИ).

Оба движка собираются из исходного кода внутри APK; исполняемые файлы потом не загружаются.

## Лицензия

[GPL-3.0-or-later](LICENSE).
