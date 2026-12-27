# AGENTS.md — DPIMech for Android

Guide for anyone (human or AI agent) working on this repo. **Read this first, then `docs/PLAN.md`
and `docs/PROGRESS.md`.**

Android companion of the desktop app [halilkhrmn/dpimech](https://github.com/halilkhrmn/dpimech):
per-app DPI bypass through `VpnService` + ByeDPI, no root, no remote server.

## Project docs — keep them current

| File | What it holds | When to update |
|---|---|---|
| `AGENTS.md` | Rules, architecture, commands, file map | When structure, commands or conventions change |
| `docs/PLAN.md` | Product plan, feature scope, phases | When scope or phases change |
| `docs/PROGRESS.md` | Phase checklist + dated work log | **At the end of every work session** |
| `docs/DECISIONS.md` | Numbered decisions with reasons | Whenever a non-obvious choice is made |

Work-log entries: newest on top, `### YYYY-MM-DD — short title`, then bullets for *done*, *verified how*, *open/next*.

## Rules


- Each release: add `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` (≤ 500 bytes)
  before tagging; keep short descriptions ≤ 80 characters.

- Scope is fixed in `docs/PLAN.md`: ByeDPI only, no root mode, no remote tunnels, no Android TV.
  Ad blocking is DNS-only (block lists per profile); nothing that changes page content. List
  addresses live in `blocklists/catalog.json` (open licence, hosted on GitHub/GitLab/Codeberg,
  notes in all five languages; checked by `BlockListCatalogTest`), never in the code.
- Keep F-Droid compatible: no Google Play Services, Firebase, analytics or crash reporters; no
  executable downloads at runtime; native code only from pinned submodules.
- Strategy data comes from the desktop repo's `strategies/default.json`, site packs from its
  `strategies/domains.json`; do not fork the formats. Change packs there, then copy the file into
  `core/src/main/resources/strategies/`.
  If Android needs a change, change it there.
- User-visible strings go through Android resources (`values/`, `values-tr/`, `values-ru/`,
  `values-fa/`, `values-ar/`). Persian and Arabic are right-to-left: use start/end, not left/right.
- `README.md` is the main README and stays in English; `README.tr.md`, `README.ru.md`,
  `README.fa.md` and `README.ar.md` are translations of it. Change them together.

## Commands

Needs JDK 17+ (21 used), Android SDK with platform `android-37.0` and NDK `29.0.14206865`
(`local.properties` → `sdk.dir=…`, not committed). Clone with `--recurse-submodules`.

| What | Command |
|---|---|
| Core unit tests (pure JVM, fast) | `./gradlew :core:test` |
| Build engines for Linux | `./native/build-host.sh` → `build/host/ciadpi`, `build/host/hev/bin/hev-socks5-tunnel` |
| + real ciadpi integration test | `CIADPI=$PWD/build/host/ciadpi ./gradlew :core:test` |
| + end-to-end TUN test (root, IPv6) | `sudo -E env PATH=$PATH CIADPI=… HEV=… ./gradlew :core:test --tests '*TunnelEndToEndTest'` |
| Debug APK | `./gradlew :app:assembleDebug` |
| Lint | `./gradlew :app:lintDebug` |
| Screen renders (Robolectric) → `app/build/screenshots/` | `./gradlew :app:testDebugUnitTest` |
| Store images → `fastlane/` (after the renders) | `python3 tools/fastlane-images.py` (needs Pillow) |
| Release APKs (signed with `DPIMECH_*` env, else unsigned) | `./gradlew :app:assembleRelease` — see `docs/RELEASING.md` |

When Maven Central answers 429 (rate limit), add `--init-script tools/ci/maven-mirror.gradle.kts`
(Google's mirror of it; CI installs it always) and set `ROBOLECTRIC_REPO` to the same mirror.
`tools/fastlane-images.py` needs a Pillow with its C part (`pip install pillow` in a venv).

Tests that need `$CIADPI`/`$HEV`/root are skipped when those are missing; CI runs all of them
(`.github/workflows/ci.yml`) and fails if the end-to-end test was skipped.

## Architecture and file map

```
core/     pure Kotlin, no Android: everything that can be unit-tested
  StrategyFile      shared default.json (format 1); embedded copy in resources/strategies/
  ArgPolicy         ciadpi option allowlist (port of desktop argpolicy.rs, ByeDPI table)
  ByeDpiCommand     strategy → ciadpi argv: placeholders, managed options, domain filter
  DomainPack        shared domains.json (format 1, + Android package names); embedded copy, newest
                    download in use
  Isp               ISP table from desktop catalog.rs
  Lab, LabRunner    Strategy Lab: scoring (same order as desktop) and the runner
  LabHistory        the last Lab runs per profile (files/lab-history.json)
  OwnSite           the user's own sites (files/own-sites.json), joined to DomainPack.ALL
  DotClient         DNS over TLS to the user's own server
  SiteResolver      looks tested sites up with the DNS server from Settings, like the bypassed apps
  Socks5, SiteCheck SOCKS5 client for ciadpi; "does the site open" HTTPS check
  Watchdog          when to restart ciadpi (exit / failed health probes / give up)
  IspLookup, DnsCheck  provider detection (per-network memory key), DNS blocking check
  NetworkInfo       transport, mobile operator (MCC+MNC) and provider → per-network keys
  NetworkChoice     which real network is in use (Android 11 and older)
  CountryPreset     sites commonly blocked per country (whole-phone profile)
  AppSettings       language, DNS server, DoH, QUIC switch, automatic strategy, provider lookup,
                    wizard flag
  IpPacket, TunnelDns  UDP packet parse/build; TunnelFilter verdicts, DnsMessage, DohClient
  TrafficStats      traffic samples for the home chart and the notification
  Ping              average connect+TLS time of the profile's sites through ciadpi
  QuickCheck        one site, directly and through a short-lived ciadpi (Test tab)
  ProfileBackup     profiles to/from a file (Settings → Backup)
  Automation        START / STOP / TOGGLE from other apps (Key Mapper, Tasker): what to do
  CrashRecord, LogFile  previous run's end (last log lines, stack trace) for the next report
  Adblock           BlockList, BlockListCatalog (reads blocklists/catalog.json), list parser (hosts / domains / ||adblock^), DomainSet
                    (packed sorted names), DnsBlocker, DnsBlockAnswer (empty answers)
  Profile, SavedProfiles, VpnApps, TunnelConfig, OnlineSource
engine/   Android library: BypassVpnService (+ watchdog, network changes, stats), PacketFilter
          (TUN ↔ hev with DoH / QUIC switch), EngineStats, LiveProgress (Live Update
          notifications), StartMemory (last start, for always-on VPN), Ciadpi (process),
          TProxy (hev JNI), EngineState, NetworkIdentity (app-wide watcher of the real network, never the own VPN),
          SystemDns (the network's own DNS), EngineLog + CrashRecorder (log file, crash trace for
          the next report), VpnPermission (logged prepare(): it stops other VPN apps),
          AdblockStore (downloaded block lists, compiled), AdblockLog (count, recent blocks),
          AndroidEngineLauncher (Lab)
app/      Compose UI: bottom bar (Home, Test = Strategy Lab, Settings, About), first-start wizard,
          profile editor (+ AdblockUi: block lists, recently blocked), app picker; QS tile; widget/ (home-screen widget, per-widget profile in
          WidgetConfigActivity); shortcut/ (launcher shortcuts, ShortcutActivity); automation/ (AutomationActivity: other apps' START / STOP / TOGGLE); boot/ (start on boot); lab/ (LabService:
          Lab in a foreground service); repositories (profiles, settings, strategies, Lab)
native/   Android.mk/Application.mk for ndk-build; byedpi + hev-socks5-tunnel submodules (pinned:
          hev to a tag, byedpi to a reviewed commit after v0.17.3, DECISIONS #37)
art/      logo masters copied from the desktop repository
fastlane/ store listing (en-US, tr, ru, fa, ar) for F-Droid; images from tools/fastlane-images.py
blocklists/ catalog.json: the block lists offered for ad blocking (downloaded by the app from GitHub)
site/     landing page (plain HTML, same style and logo as the desktop page; deployed by pages.yml)
```

- The logo is the desktop app's hand-drawn chameleon by Kim De Vries (`crates/gui/assets/logo.svg`
  there; credit it in About, READMEs and the site). `art/logo.svg` + `art/logo-1024.png` are copies of
  the desktop masters (the PNG feeds `tools/fastlane-images.py`); the launcher icon and the in-app logo
  are vector drawables with the same path (white background); `site/logo.svg` and `favicon.ico` are
  the desktop files. If the desktop logo changes, copy these again.
- The two landing pages link to each other (Desktop / Android switcher); keep them in step.

- ciadpi runs as a **separate process** (`libciadpi.so` in nativeLibraryDir), one per profile or
  Lab test. hev-socks5-tunnel runs **in-process** through its JNI (it needs the TUN fd).
- DPIMech's own package is always outside the VPN, so ciadpi's sockets reach the network directly.
- The domain filter puts `--hosts <file>` at the start of every ciadpi group; when every group is
  limited, ciadpi adds an empty group, so other hosts pass untouched (checked by the ciadpi test).
