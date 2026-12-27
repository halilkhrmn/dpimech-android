# Decisions

Numbered, never renumbered. Superseded decisions stay, marked **Superseded by #N**.

## 1. Separate repository (2026-10-01)
Desktop and Android have different release cycles, toolchains (Cargo vs Gradle/NDK) and stores.
IzzyOnDroid takes the APK from the repo's latest release and F-Droid follows tags; desktop installers and
tags in the same repo would confuse both. The shared strategy list is fetched by URL from the desktop repo,
so nothing is lost by splitting.

## 2. ByeDPI as the only engine (2026-10-01)
Without root, Android offers no packet-level hooks (no WinDivert/NFQUEUE equivalent), so zapret/nfqws is out.
ByeDPI works as a local SOCKS5 server, runs the same `bye_dpi` strategies as desktop, and is proven on
Android (ByeByeDPI and others). sing-box/Xray fragment add little over ByeDPI for this purpose and would
make the APK much larger.

## 3. hev-socks5-tunnel for TUN → SOCKS5 (2026-10-01)
Small C library, MIT, handles TCP and UDP, already paired with ByeDPI in several Android apps.

## 4. No remote tunnels, no root mode, no Android TV (2026-10-01)
Scope is DPI bypass for selected apps only. WARP/WireGuard/VLESS, a root mode and TV support were
considered and dropped by the owner. Keeps the app small and free of the F-Droid NonFreeNet anti-feature.

## 5. Engines bundled and built from source (2026-10-01)
Unlike desktop (#7 there), Android engines are compiled into the APK from pinned submodules.
F-Droid forbids downloading executables at runtime, and Android cannot run downloaded binaries cleanly anyway.

## 6. Kotlin + Jetpack Compose + Material 3 Expressive, minSdk 26 (2026-10-01)
Current Android UI toolkit, dynamic colour on Android 12+. API 26 covers almost all phones in use while
keeping notification channels, adaptive icons and modern `VpnService` behaviour available.

## 7. Application ID `io.github.halilkhrmn.dpimech` (2026-10-01)
Based on a domain the owner controls (GitHub Pages), as F-Droid prefers. Cannot change after first release.

## 8. ciadpi runs as a child process, hev-socks5-tunnel in-process (2026-10-01)
ciadpi keeps its settings in globals and is written as a program (`main`, getopt), so running it twice
in one process needs patches (other apps start a fresh process per run for this reason). As an
executable packaged as `libciadpi.so` it lands in nativeLibraryDir, the one place apps may execute
from; each profile and each Strategy Lab test gets its own clean instance that can be killed and
restarted, and a crash does not take the VPN service with it. Needs `extractNativeLibs`
(`jniLibs.useLegacyPackaging = true`). hev-socks5-tunnel must own the TUN file descriptor, so it runs
in-process through its upstream JNI (`PKGNAME`/`CLSNAME` set in `native/Application.mk`).

## 9. Own package outside the VPN instead of `protect()` (2026-10-01)
ciadpi's sockets belong to DPIMech's uid. Keeping DPIMech itself out of the VPN (it is never in the
allow-list; it is always in the deny-list) stops traffic loops without passing every socket back to
Kotlin for `VpnService.protect()`. ciadpi's `--protect-path` stays a managed option for later use.

## 10. ndk-build as a Gradle task, not CMake (2026-10-01)
hev-socks5-tunnel and its third-party parts maintain `Android.mk` files upstream; rewriting them as
CMake would have to track every upstream change. A small Gradle task runs `ndk-build` and feeds the
result to `jniLibs`, which also lets the ciadpi executable be packaged (AGP only packages shared
libraries from `externalNativeBuild`). 16 KB page alignment and `-ffile-prefix-map` are set for
Android 15+ devices and reproducible builds.

## 11. compileSdk 37, targetSdk 36, stable Material 3 (2026-10-01)
androidx.core 1.19 needs compileSdk 37. targetSdk stays at 36 until Android 17 behaviour changes are
tested on a phone. Material 3 Expressive components are alpha only (material3 1.5.0-alphaXX); stable
material3 from the Compose BOM is used, with dynamic colour.

## 12. Linux tests for the engines (2026-10-01)
Real-world testing needs a phone, but the data path can be checked on Linux: core tests run the real
ciadpi with `ByeDpiCommand` output (domain filter, groups), and an end-to-end test routes one uid
through a TUN → hev-socks5-tunnel → ciadpi, the same chain as on Android. CI runs both (root and
IPv6 needed for the second).

## 13. DNS: check and advise now, own DoH resolver later (2026-10-01)
Bypassed apps send DNS as plain UDP to 1.1.1.1 through hev-socks5-tunnel and ciadpi. Some providers
answer every port-53 query themselves, and a VPN app cannot point Android's resolver at a local DoH
server (port 53 cannot be bound, the system resolver only talks to addresses on the VPN). hev's
`mapdns` only moves resolution into ciadpi, which uses the network's DNS. A real DoH path needs a
SOCKS5 front in the app or a ciadpi patch; both were left for later. For now the Strategy Lab checks
the phone's DNS and UDP 53 to the tunnel's server against DNS over HTTPS (1.1.1.1, as on desktop)
and, on a mismatch, advises Android's Private DNS, which encrypts DNS for the VPN network as well.

## 14. Per-network memory is per provider (AS number), not per Wi-Fi name (2026-10-01)
Reading the Wi-Fi name (SSID) needs the location permission on Android 10+ and location turned on.
What decides which strategy works is the provider's DPI, so the memory is keyed by the provider's AS
number from the same ipwho.is lookup the Lab uses. Two Wi-Fi networks of the same provider share a
strategy, which is what the user wants anyway.

## 15. QUIC switch postponed: needs a ciadpi change (2026-10-01)
Dropping UDP/443 for bypassed apps cannot be expressed with ciadpi 0.17 groups: when every group is
limited, ciadpi appends a catch-all group, so a datagram always finds one; `--no-udp` drops all UDP
(DNS, Discord voice). A small patch in ciadpi (or upstream option) is needed; apps fall back to TCP
on their own when QUIC is blocked, so this is not urgent.

## 16. Whole phone with the country's blocked sites is the default setup (2026-10-01)
Most users want "blocked sites open", not a per-app setup. The wizard therefore suggests a profile
for every app (`ALL_EXCEPT` with no exceptions) that is limited to the sites commonly blocked in the
user's country (`CountryPreset`, country from the ISP lookup or the phone's locale). Because the
domain filter scopes every ciadpi group, other traffic passes through untouched. Per-app profiles
stay available. Country lists are kept short and only name widely reported blocks.

## 17. AppCompat for the in-app language (2026-10-01)
Android 13+ has per-app languages built in; older versions need AppCompat's
`setApplicationLocales` and its locale holder service. That is the one reason for the AppCompat
dependency (no Google services involved, F-Droid compatible).

## 18. Screens checked with Robolectric screenshots (2026-10-01)
The dev container has no emulator (no KVM). Robolectric with native graphics and Roborazzi renders
the Compose screens on the JVM; the images are looked at by hand and uploaded by CI. They are not
compared against references yet, so they catch crashes and let a reviewer see layout changes.

## 19. Reproducible builds from the start (2026-10-01)
IzzyOnDroid and F-Droid can verify that a published APK was built from the tagged source. NDK build
ids and PNG crunching were the only differences found; both are off. The release workflow builds
clean with JDK 17 (the verifiers' default) and keeps `version-control-info.textproto`.

## 20. IzzyOnDroid's AI policy is an open question for the owner (2026-10-01)
IzzyOnDroid rejects apps whose code was written by generative AI and treats hidden AI use as a
reason for rejection. This code was written with an AI assistant, so the listing cannot be prepared
"around" that: the request must say so honestly, or another channel must be used. Options are in
docs/IZZYONDROID.md; the choice is the owner's.

## 21. Mobile operator from MCC+MNC before the provider lookup (2026-10-01)
On mobile data Android gives the operator code and name without any permission, so the provider is
known at once and also offline. `NetworkInfo` keys the memory by AS number when ipwho.is answers and
by `mobile:<MCC+MNC>` otherwise. The Android ISP table adds Türkiye's operator codes and Türk
Telekom's mobile AS (20978); the desktop table should get the AS number too.

## 22. No QR profile sharing (2026-10-01)
Dropped by the owner. It would have needed a profile format agreed with the desktop app and a
camera/QR dependency for little gain; profiles are quick to make with the wizard and the Lab.
Phase 3 is the home-screen widget and shortcuts.

## 23. DoH and the QUIC switch through a packet filter in front of hev (2026-10-01)
Decisions #13 and #15 left both waiting for a ciadpi change. Instead, when either is on, the TUN
is not given to hev-socks5-tunnel directly: the service reads it (non-blocking, `poll`) and hands
hev one end of an `AF_UNIX SOCK_SEQPACKET` pair, which hev reads and writes like a TUN (one packet
per read/write). Each packet the apps send is checked: UDP to port 53 (any server, so hard-coded
resolvers are covered too) is answered over DNS over HTTPS by DPIMech itself, outside the VPN;
UDP to port 443 is dropped when the QUIC switch is on; everything else goes to hev unchanged.
DoH uses the chosen DNS server's endpoint by IP (no lookup needed first); unknown servers use
Cloudflare. When DoH fails the query falls back to the old path (plain DNS through ciadpi), and
after three failures in a row DoH rests for a minute so lookups do not wait for timeouts. With
both switches off nothing changes (hev gets the TUN), so the copy costs nothing for those users.
The filter is Kotlin, not native code, to keep "native code only from pinned submodules".

## 24. Always-on VPN replays the last start request (2026-10-01)
When Android starts the VPN service for always-on VPN (or restarts it), the intent carries no
profile, and the engine module does not know the app's profile store. The service therefore keeps
its own copy of the last start request (`StartMemory`: profile JSON and switches) and replays it.
Changes made to a profile while the bypass is off reach the copy the next time the app turns the
bypass on. "Start when the phone starts" is a separate switch in the app for people who do not
want to change system settings; it uses the app's current profile.

## 25. Country presets only where blocks are widely reported (2026-10-02)
The owner chose Iran, Kazakhstan, Belarus and Egypt, with Persian and Arabic as new languages.
Searching for reports (Freedom House, news sites, 2025–2026) gave:
- **Iran:** YouTube, Instagram, X, Facebook and Signal blocked for years. Iran also filters by IP
  address and whitelists, so ByeDPI helps only where SNI/DPI is used; the Persian texts say so.
- **Belarus:** YouTube and Discord (with Telegram, TikTok, Twitch) blocked in January 2025.
- **Egypt:** Roblox banned officially; Discord blocked with DPI (January 2026).
- **Kazakhstan:** no widely reported blocks of these services (Roblox was discussed and not
  blocked). No preset; Kazakhstan gets the generic list, and the wizard no longer names a country
  without its own list, so it does not promise "the sites blocked in Kazakhstan".
No Telegram pack: its apps talk to IP addresses where DPI tricks rarely help. Persian and Arabic
were translated by the AI assistant; the READMEs ask native speakers for corrections. Both are
right-to-left; the Compose UI mirrors itself (checked with store renders).

## 26. Site packs from the desktop repository (2026-10-02)
The packs moved from code in both apps to `strategies/domains.json` in the desktop repository
(its DECISIONS #43 and #46; a first `packs.json` attempt was dropped for the desktop's file): domains, probe hosts, translated names, countries and `android_packages`, which desktop ignores. The APK
ships a copy and downloads the newest file together with the strategy lists, so a new site or a
changed domain reaches phones without a release. The file is plain data: every host must be a
lower-case DNS name (it goes into ciadpi's host list), package names are checked, ids are unique;
a file that fails, or has another `format`, is ignored and the previous list stays. Profiles store
pack ids, so a pack removed upstream simply adds no domains; its extra domains are kept.

## 27. Provider lookup only when it is used, and a switch (2026-10-03)
F-Droid's static review (fdroiddata!50840) noted that the phone's IP address went to ipwho.is on
first start, before the wizard, even for people who never use the automatic strategy or the Lab,
with no way to turn it off. Now `NetworkIdentity` looks the provider up on each new network only
when the automatic strategy is on and the wizard is done; a test the user starts (Lab, wizard's
"Test") may look it up too; Settings → "Look up the network provider" turns every lookup off.
Without it the per-network memory still tells mobile operators apart (MCC+MNC); on Wi-Fi the
profile's own strategy is used. The store texts and READMEs say what goes to ipwho.is, GitHub and the DNS server,
and "no tracking" became "no analytics".

## 28. Sites pick the strategy; the bypass covers every connection (2026-11-07)
The wizard and new profiles used the domain filter: only the chosen sites got the bypass. That
missed every domain the packs do not list. On a Turkish line pornhub.com opened but stayed half
loaded, because its CDN (`phncdn.com`) is blocked too; Discord and others add domains over time.
Now the sites are what the Lab, the automatic strategy and the ping test with, and the strategy
found works for all connections of the profile's apps (whole phone or chosen apps). "Only these
sites" stays in the profile editor, off for new profiles; saved profiles keep their setting. On the
whole phone this touches every app, so the wizard says to turn the filter on if an app or site
breaks (fake-packet strategies can upset some servers).

## 29. The desktop app's hand-drawn logo (2026-11-07)
The desktop app replaced the pixel octopus with a chameleon by Kim De Vries, drawn by hand (its
DECISIONS #51). Android follows: the launcher icon (adaptive, white background, themed icon), the
logo in the wizard and About, the store icon and feature graphic, and the site use it. The SVG has a
single path, so the app draws it as a vector drawable (sharp at every size, no PNG per density).
The fallback colour scheme (no wallpaper colours) uses the logo's green instead of the purple.

## 30. The network's own DNS: a choice and the fallback (2026-11-16)
Some providers block third-party DNS (Google, Cloudflare, their DoH too); then every bypassed app
lost name resolution (issue #35). The network's own resolver always answers, so it is offered as a
DNS choice and used automatically when DNS over HTTPS gets no answer. It is asked from outside the
VPN (DPIMech is not in its own tunnel), through Android's resolver where possible, so Private DNS
still applies. Trade-offs: without Private DNS it is unencrypted, and where blocking is done in DNS
(e.g. Turkey) its answers can be the blocked ones; the default stays Cloudflare over HTTPS. With DoH
off and a fixed server, queries still pass through the tunnel as before (no fallback there).


## 31. The log survives a crash, on the phone only (2026-11-23)
A report from Android 9 said the app closes when a profile is turned on, but its log held nothing:
the log lived only in memory and died with the app. Crash reporters are out (F-Droid, no
telemetry), so DPIMech keeps the evidence locally: the log is also written to a small file in the
app's own storage (128 KB at most), an uncaught exception writes its stack trace, and turning a
profile on leaves a mark until it finishes (a crash in native code, such as hev, leaves only that).
At the next start the previous run's last lines and the trace go into the log once, so the next
"Report a problem" carries them; nothing is sent by itself. Starting a profile now catches
`Throwable`, not only `Exception`: an `Error` there (e.g. a class missing on an old Android) shows
as "start failed" instead of closing the app.

## 32. Ask for the VPN permission only when the user turns DPIMech on (2026-11-24)
Once the user has allowed DPIMech, `VpnService.prepare()` is not just a question: Android hands the
VPN to the calling app and stops whichever other VPN app was running, even if DPIMech then starts
nothing. A user of DuckDuckGo's App Tracking Protection saw it turn off now and then (issue #38).
The home-screen widget called prepare() on every redraw; it now uses the last known answer, and
prepare() runs only on a user's action (button, tile, widget tap, shortcut, start on boot), through
`VpnPermission`, which logs every call. DPIMech also logs when another app's VPN turns on or off,
and "Report a problem" takes the log from the file, so these lines survive the app being closed in
the background.

## 33. Ad and tracker blocking by DNS, per profile (2026-11-26)
The owner asked for an ad blocker that lives in the profile, not in Settings, so a profile can be
an ad blocker only and switching profiles turns it on or off. DPIMech already answers the apps' DNS
in the packet filter (DoH, system DNS), so blocking is a lookup before the answer: a name on the
profile's lists gets `0.0.0.0` / `::` (no records for other types) and the app fails at once.
- **Lists:** picked one by one like AdAway, plus any list added by its address. No list address is
  in the code: the lists on offer are in `blocklists/catalog.json` in this repository, which the app
  downloads from GitHub (a CI debug build reads its own branch's copy). The owner's rule: only lists
  with an open licence hosted on GitHub (or GitLab, Codeberg); `BlockListCatalogTest` checks it.
  Today: HaGeZi Light/Normal/Pro (GPL-3.0), AdGuard DNS filter (GPL-3.0, GitHub Pages), StevenBlack
  (MIT), 1Hosts Lite (MPL-2.0); OISD and Peter Lowe's list were dropped (own sites). A list is
  fetched from its source only when a profile ticks it; HaGeZi Normal is ticked when a profile turns
  blocking on. Lists are data downloaded at runtime (F-Droid allows that, as for AdAway), kept
  compiled (a sorted, packed name set: ~4 MB for 200 000 names, loads in milliseconds) and fetched
  again after a week with the automatic list update. The parser reads hosts files, domain lists and
  the DNS part of the adblock syntax (`||name^`, `@@||name^`); anything else is skipped.
- **Per profile:** on/off (off by default), the lists, and a "Never block" allowlist. The recently
  blocked names (kept in memory, with the app that asked on Android 10+) have an "Allow" button
  that adds to the running profile's allowlist.
- **Bypass off:** a new profile switch; then ciadpi runs with no options (it only relays), and the
  automatic strategy and the ping are skipped.
- **The DNS address:** with blocking and DoH on, the apps are told DPIMech's own address
  (`198.18.0.2`), not e.g. `1.1.1.1`: Chrome sees a well-known server and switches to its own DoH,
  past the blocking. With DoH off the real server stays and unanswered queries go through the
  tunnel as before.
- **Limits, said in the UI:** ads served from the content's own address (YouTube, Instagram) cannot
  be blocked by DNS; a browser's own secure DNS or Android's Private DNS goes around it; only the
  profile's apps are covered. Nothing changes page content (no cosmetic filtering, no TLS
  interception).

## 34. The user's own DoH server (2026-11-27)
Issue #40: the servers in the list are blocked on some networks. Settings → DNS now ends with
"Your own DoH server…"; the setting then holds the typed `https://` address itself (no new field,
so it reaches the engine, the always-on restart and backups as before). It is always asked over
HTTPS (the DoH switch is fixed on), the apps get the tunnel's own DNS address (`198.18.0.2`) as for
the system DNS, and the network's own DNS stays the fallback. The address is checked as typed
(`https://`, a server name or IPv4 address, optional port; `/dns-query` added when there is no
path). DPIMech is outside its VPN, so the server's name is looked up by the network's DNS.

## 35. Donations by USDT (TRC20) through the landing page (2026-12-04)
GitHub Sponsors needs a bank account and tax forms; the owner chose a crypto address instead.
`FUNDING.yml` has only a `custom` link to the landing page's Support section, so the address lives
in one place on the web (plus the READMEs) and can change without touching the app. The network
(TRC20) is written next to the address everywhere, because coins sent on another network are lost.
Nothing about donations is in the app, which keeps the F-Droid listing free of anti-features.

## 36. Proxy mode per profile (2026-12-04)
Issue #45 asked for ByeByeDPI's proxy mode. A profile's "Connection" is now VPN (as before) or
Proxy: no VpnService, ciadpi listens on `127.0.0.1:<port>` (1080 by default, 1024–65535) with the
profile's strategy, and the user sets that SOCKS5 address in the apps that have a proxy setting
(Telegram, Firefox…). Why: it runs next to another VPN app (Android allows one; see #38) and needs
no VPN permission. What it cannot do, said in the editor: apps without a proxy setting are not
covered, and ad blocking, DoH and the QUIC switch need the VPN (hidden for proxy profiles). Only
127.0.0.1 is used, so other devices cannot reach it; any app on the phone can, like ByeByeDPI's.
The home screen shows the address with a copy button instead of the traffic chart; the port is
checked before start ("not free" says another app has it). Ping, the watchdog, the automatic
strategy and per-network memory work as in VPN mode.

## 37. ByeDPI from a reviewed commit after v0.17.3 (2026-12-09)
23 of the 60 strategies in the community list (ByeDPIManager) use `-A …,c` ("conn": try the next
group when the connection itself fails). ByeDPI v0.17.3, the newest release, does not know `c`, so
they stopped at start (`invalid value: -A t,r,s,c`, exit 255) in the Lab (issues #43, #52), while
ByeByeDPI, built from newer ByeDPI code, runs them. The submodule now points at commit 97bdf6b
(2026-12-04, about 50 commits after v0.17.3, no newer release). Checked before the move: the host
build runs all 60 community strategies (23 failed before), our `ArgPolicy` accepts all of them,
and the ciadpi integration tests (domain filter: `--hosts` per group and the empty last group; Lab
runs) pass unchanged. F-Droid builds submodules at the pinned commit, so nothing changes there.
Back to a tag when ByeDPI publishes the next release.

## 38. Several strategies in one profile; the community list's source (2026-12-09)
Issue #52 asked for both.
- **A strategy per site:** a profile may give a site (a pack or a typed domain) its own strategy,
  `Profile.perSite` + `siteStrategies`; everything else keeps the profile's strategy. It needs no
  second ciadpi: ByeDPI picks, per connection, the first group whose hosts match, so each site's
  strategy becomes a group limited to that site (`--hosts`, also after each of its own `-A`),
  separated by `-A n` (a new group without a trigger), and the profile's strategy comes last for
  all other hosts. Checked with the real ciadpi (`CiadpiIntegrationTest.eachSiteGetsItsOwnStrategy`:
  two sites, two methods, other hosts untouched). The Lab's "Each site separately" runs a full test
  per site (about n times as long, said next to the switch) and "Use" saves all of them; the editor
  shows each site's strategy and lets the user pick or clear one. The automatic strategy and the
  per-network memory still change only the profile's own strategy.
- **Community list source:** Settings → "Community list source": ByeByeDPI's list (the new
  default; same author and licence as ByeDPIManager's, and its first strategies worked better for
  the reporter), ByeDPIManager's, an own `https://` address or a file on the phone (kept readable,
  read again by "Update"). The choice is remembered (`AppSettings.communitySource`); the list's
  origin is shown next to its strategies.

## 39. Own sites, own DNS servers (DoT, plain) and smaller #52 fixes (2026-12-09)
- **Own sites:** a name and its domains, kept on the phone (`files/own-sites.json`), offered in the
  site picker first, next to the shared packs, with ids `own-…`, so profiles, the wizard and the Lab
  use them like packs. One site no longer waits for a `domains.json` change and a release. They are
  not in profile backups (another phone does not have them).
- **DNS:** "Your own DNS over TLS server…" (`tls://host[:port]`, RFC 7858 on one kept TLS
  connection, the certificate checked against the name, system DNS as fallback) and "Your own DNS
  server (address)…" (an IPv4 address, plain DNS through the bypass; no DoH for it, since its DoH
  address is unknown). DNS over QUIC is left out: it needs a QUIC library, which would make the app
  much bigger.
- **Small ones:** with per-site strategies the profile's own strategy is titled "for the other sites",
  and "Each site separately" also sets it (the best of the tested ones); the Settings message sits
  above the bottom bar; an unreadable community list file says so in the user's language.

## 40. Control from other apps through an activity, off by default (2026-12-17)

Issue #55 asks for intents to turn DPIMech on, off or toggle it (Key Mapper, Tasker). An exported
`AutomationActivity` (invisible, like the shortcut one) takes `…action.START`, `STOP` and `TOGGLE`
with an optional `profile` extra (id or name). An activity, not a broadcast receiver: since
Android 12 a background broadcast may not start a foreground service, and the VPN is one; an
activity start may, and Key Mapper, Tasker and MacroDroid can all start one. Exported means any app
on the phone could call it, so it does nothing unless the user turns on **Allow other apps to turn
it on and off** in Settings (off by default). Without the VPN permission the main screen opens and
asks, as for shortcuts. The decision itself is `core/Automation.decide` (unit-tested).

## 41. The real network is watched on its own, not as the app's default network (2026-12-23)

A mailed report (0.10.0) showed "another app's VPN is on" right after every start. Android shows a
VPN app its **own** VPN as its default network, although the app is outside it
(`NetworkCapabilities.satisfiedByUids`: the owner always matches). `NetworkIdentity` followed the
default network and skipped VPNs, so while the bypass was on every change between Wi-Fi and mobile
data was missed: no switch to that network's strategy, system DNS asked over the old network, IPv6
routed as on the old one. Now one callback follows the best network that is not a VPN
(`registerBestMatchingNetworkCallback`; before Android 12 all of them, `core/NetworkChoice` picks),
and the default callback only tells other apps' VPNs (`ownerUid`). Under another app's VPN no
network is published and nothing is asked past it from ipwho.is.

A network has several keys (`AS…` and, on mobile data, `mobile:<MCC+MNC>`): a strategy known under
either is used, so one SIM is not tested twice. An automatic test stops when the phone moves to
another network, and that one is looked at instead.

## 42. Tests look sites up with the DNS server from Settings (2026-12-27)

The Strategy Lab, the site check, the automatic strategy and the ping gave ciadpi a site's **name**,
so ciadpi asked the phone's own DNS. The bypassed apps do not: DPIMech answers them from the server
in Settings. Where a provider forges DNS answers, a test then connected to the wrong address and
every strategy looked broken, also those that work for the apps (found while answering issue #60).
Now `core/SiteResolver` asks the chosen server the way the VPN does (DoH, DoT or plain) before the
test and ciadpi gets the address (at most two are tried). The domain filter still works, it reads
the name from the TLS hello. Without an answer the name is used as before. Profiles in proxy mode
and "System DNS" keep the phone's DNS, and so does the check without bypass, which shows what the
network does by itself.

Issue #60 also asked for the techniques of other projects. Not added: raw packets (need root),
built-in IP address lists (need constant upkeep) and a local certificate (a security risk).
