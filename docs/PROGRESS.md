# Progress

## Phases

- [x] **Phase 1 — Core:** native build, VpnService, profiles, per-app bypass, hostlist, strategy list, QS tile
  - [x] Gradle skeleton (core / engine / app), version catalog, wrapper, CI workflow
  - [x] `core`: strategy file, argument policy, ciadpi command, packs, ISP table, Lab scoring, profiles
  - [x] Native: byedpi (v0.17.3, since 2026-12-09 commit 97bdf6b) + hev-socks5-tunnel 2.18.0 submodules, ndk-build for 4 ABIs
  - [x] Linux tests: real ciadpi (domain filter), TUN end-to-end (CI)
  - [x] `engine`: VpnService, ciadpi process, hev JNI, foreground notification with stop
  - [x] `app`: home, profile editor (packs, domains, strategy, apps, domain filter), app picker
  - [x] Remote strategy list (default.json) + community list, cached
  - [x] Quick Settings tile
  - [x] Landing page (GitHub Pages), desktop logo as launcher icon
  - [x] First test on a real phone (CI APK): works, Discord opens (2026-10-01)
  - [x] Release signing: workflow and docs ready; owner adds the keystore secrets
- [ ] **Phase 2 — Smarts:** Strategy Lab, ISP detection, per-network memory, DNS, watchdog, QUIC switch, wizard
  - [x] Strategy Lab (core runner + screen), tested against real ciadpi and a fake-DPI server
  - [x] ISP detection (ipwho.is), ISP presets marked and tested first
  - [x] Watchdog: restart on exit at once, after two failed SOCKS5 probes when hung
  - [x] Per-network memory (per provider AS number), strategy swapped on network change
  - [x] DNS check (system DNS and UDP 53 vs DNS over HTTPS) with Private DNS advice
  - [x] DoH inside the tunnel (packet filter, DECISIONS #23) — check on a phone
  - [x] QUIC switch (same packet filter, DECISIONS #23) — check on a phone
  - [x] Easy mode: first-start wizard, whole-phone country preset, "use the best and turn on"
  - [x] Automatic strategy per network (background test, switch, remember)
- [x] **Phase 3 — Extras:** widget, shortcuts (QR sharing dropped)
  - [x] Home-screen widget: ON/OFF at a glance, active profile, next-profile button
  - [x] Launcher shortcuts per profile ("turn on and open the app"), pin from the profile editor
- [x] **Phase 3b — Live status and more shortcuts** (PLAN.md) — check on a phone
  - [x] Modern home: one hero card, live traffic chart, stat tiles
  - [x] Ongoing notification with traffic, DNS, QUIC, restarts and uptime
  - [x] Lab and automatic test in a foreground service with a progress (Live Update) notification
  - [x] Average ping of the profile's sites in the notification and on home (refresh button)
  - [x] Per-profile widgets with a configure screen
  - [x] Long-press shortcuts: Turn off (while on), profiles, Strategy test, Logs
- [x] **v0.2.0** (PLAN.md 4b), released 2026-10-02
  - [x] Start on boot, always-on VPN, automatic list update, "next profile" in the notification
  - [x] Profile export / import
  - [x] Quick site check
  - [x] More countries (Iran, Belarus, Egypt; not Kazakhstan, DECISIONS #25) + Persian and Arabic (app, README, store)
  - [x] Site packs shared with the desktop app (`domains.json`, DECISIONS #26)
- [ ] **Phase 4 — Release:** GitHub Releases, IzzyOnDroid, F-Droid
  - [x] Fastlane metadata (en/tr/ru), store images, reproducible release build
  - [x] First signed release: v0.1.0 (2026-10-01), reproducible (apksigcopier compare)
  - [x] v0.2.0 (versionCode 2), 2026-10-02
  - [x] v0.2.1 (versionCode 3): provider lookup switch for the F-Droid review
  - [x] v0.3.0 (versionCode 4): sites pick the strategy, desktop logo; released 2026-11-07
  - [x] v0.4.0 (versionCode 5): site list with search, 18 more sites, two DNS servers, chameleon
    status icon; released 2026-11-15
  - [x] v0.5.0 (versionCode 6): system DNS and the automatic fallback to it (#35); released
    2026-11-16
  - [x] v0.6.0 (versionCode 7): ad and tracker blocking per profile, VPN permission only on the
    user's action (#38), the log survives a crash; released 2026-11-26
  - [x] v0.6.1 (versionCode 8): starts on Android 8–10 again, your own DoH server (#40), Gradle
    retries on Maven Central's 429; released 2026-11-27
  - [x] v0.6.2 (versionCode 9): "System DNS" keeps away from Cloudflare in the Lab too, no DoH
    counts with it (#42); released 2026-11-28
  - [x] v0.7.0 (versionCode 10): proxy mode per profile (#45); released 2026-12-04
  - [ ] v0.8.0 (versionCode 11): ByeDPI after v0.17.3 (community strategies), Lab history per
    profile, kept scroll places (#52), automatic strategy fix (#48); prepared 2026-12-09
  - [ ] IzzyOnDroid request (decide on the AI policy first, docs/IZZYONDROID.md)
  - [x] F-Droid metadata draft (`docs/fdroid/`), linted, F-Droid-style build checked
  - [x] F-Droid merge request: fdroiddata!50840, pipeline green, reproducible build verified;
    review done (commit hash, only 0.2.0, category VPN & Proxy), waiting for F-Droid's test
  - [x] F-Droid: merged by the reviewers, app published (2026-11): https://f-droid.org/packages/io.github.halilkhrmn.dpimech/

## Work log

### 2026-12-27 — Tests use the DNS server from Settings; 0.10.1 prepared

- Done: the Lab, the site check, the automatic strategy and the ping look sites up like the bypassed
  apps do (`SiteResolver`, DECISIONS #42); versionCode 14 / 0.10.1, changelog 14, store image 5.
- Verified: core tests with the real ciadpi (a site the phone's DNS does not know is found through the
  resolver, the domain filter still applies), app tests, lint.
- Open/next: try both 0.10.1 changes on a phone (Wi-Fi ↔ mobile data, a Strategy Lab run) with the CI
  debug APK, then PR, merge and tag v0.10.1. Issue #60 waits for the reporter's answer.

### 2026-12-23 — Network changes while the bypass is on

- Done: from a mailed report (0.10.0, Samsung A14, France): DPIMech took its own VPN for another
  app's and missed Wi-Fi ↔ mobile data changes while on (DECISIONS #41). Also: the provider lookup is
  tried again after a failure, one SIM is no longer tested twice, turning off is logged, and the next
  start says when Android ended the app while the bypass was on, with Android's reason (11+).
- Verified: `NetworkIdentityTest` (Android's callbacks played by hand), `NetworkInfoTest`; core + app
  tests, app and engine lint. Not yet tried on a phone.
- Open/next: try Wi-Fi ↔ mobile data on a phone with the CI debug APK, then 0.10.1.

### 2026-12-19 — 0.10.0 released

- Done: versionCode 13 / 0.10.0; changelog 13 and a store description note (control from other
  apps) in five languages; About store image re-rendered.
- Verified: core + app tests; #55 reporter confirmed START / STOP / TOGGLE with Key Mapper on the
  debug build.
- Released: tag v0.10.0.

### 2026-12-17 — Control from other apps (#55); full log in issue reports (#56)

- Done: `AutomationActivity` with START / STOP / TOGGLE actions and an optional `profile` extra,
  behind a new Settings switch (off by default); README section "Automation" in five languages;
  DECISIONS #40. Issue links cut very long log lines, so one of them cannot empty the log (#56).
  #49 closed (no answer); #56 asked for details.
- Verified: `AutomationTest`, `ProblemReportTest.oneHugeLineDoesNotEmptyTheLog`; Settings renders;
  core + app tests, app and engine lint.
- Open/next: #55 reporter tries the CI debug APK; then a release.

### 2026-12-09 — 0.9.0 released

- Done: versionCode 12 / 0.9.0 (0.8.0 was not published, so 0.9.0 carries it too); changelog 12 and a
  store description bullet (several strategies per profile, own sites, own DNS) in five languages;
  About store image re-rendered.
- Verified: core + app tests; reporter of #52 confirmed the per-site result lists on the debug build.
- Released: tag v0.9.0 on main; release workflow green, five APKs + SHA256SUMS published.

### 2026-12-09 — Each-site Lab: every site's full result list (#52)

- Done: "Each site separately" keeps every site's tested strategies (best 20, also in the history);
  the Lab shows one collapsible group per site with all its results and a "Use for <site>" button
  that changes only that site's strategy in the profile (the reporter's #24 vs #14 case: same
  score, only one plays YouTube video).
- Verified: `LabHistoryTest.eachSiteRunsKeepEverySitesResults`; render `lab_each_site_groups_tr`;
  core + app tests, app and engine lint.
- Open/next: reporter tries the CI debug APK; then 0.9.0.

### 2026-12-09 — Own sites, own DoT and plain DNS, small #52 fixes
- From the reporter's next messages on #52.
- Done (DECISIONS #39): `OwnSite` + `DomainPack.OWN` (core), `OwnSites` (app), the site picker's
  "Add your own site" (first in the list, edit and delete); `DotClient` (core), `AppSettings.customDot`
  / `isCustomPlain`, the engine's DoT upstream and plain own server; the DNS list's "own DoT" and
  "own server (address)"; snackbar above the bottom bar; translated unreadable-file error; per-site
  label and main strategy.
- Verified: `OwnSiteTest`, `OwnDnsTest`, `DotTlsTest` (a real TLS server on this machine: three
  queries on one connection, a wrong certificate name refused), all core and app tests, lint;
  renders `site_picker_own_tr`, `dns_choices_tr`. Two dialog renders were dropped: Robolectric never
  goes idle with a text field in a dialog (a test limit, not an app fault). DoT to a public server
  could not be tried here (port 853 is closed in this container).

### 2026-12-09 — Several strategies in one profile; community list source (#52)
- The reporter confirmed points 1–3 of #52 with the test APK, then asked for these two.
- Done (DECISIONS #38): `Profile.perSite` / `siteStrategies`, `ByeDpiCommand.SiteGroup` (one ciadpi,
  a host-limited group per site, profile strategy last), the engine writes a hosts file per site;
  the Lab's "Each site separately" (progress counts all sites, current site shown) with one card
  of results and "Use them in <profile>"; history keeps these runs too; the editor's "A strategy
  for each site" list. Settings → "Community list source" (ByeByeDPI default, ByeDPIManager, own
  address, file). Problem reports list the site strategies. Strings in five languages; READMEs.
- Verified: `SiteGroupsTest`, `CommunitySourceTest`, `CiadpiIntegrationTest` (3 tests, real ciadpi:
  each site its own method, others untouched), all core and app tests, app and engine lint,
  locally; renders `lab_each_site_tr`, `profile_editor_per_site_tr`, `settings_full_tr`.
- Next: the owner looks at the renders; then the test APK goes to #52; release after its answer.

### 2026-12-09 — 0.8.0 prepared
- Done: versionCode 11, versionName 0.8.0; `changelogs/11.txt` in five languages (≤ 500 bytes);
  About store screenshot 0.8.0. #52 answered with the test APK.
- Next: merge, tag `v0.8.0`.

### 2026-12-09 — Community strategies start again; Lab history; scroll places (#52)
- #52 (semek123), from Russia:
  - Done (DECISIONS #37): byedpi submodule → 97bdf6b. Before the move: host ciadpi starts all 60
    community strategies (23 stopped with `invalid value: -A t,r,s,c` on v0.17.3), `ArgPolicy`
    accepts all of them, and `CiadpiIntegrationTest` and `LabIntegrationTest` pass with it.
  - Done: the Lab keeps its finished runs per profile (`LabHistory`, `files/lab-history.json`,
    the last 5 runs with their 20 best results). They are listed under the Lab as "Earlier tests
    for <profile>" (time, network, best); a tap shows the results, and "Use" applies them with the
    run's sites and network. Deleted profiles' runs are dropped.
  - Done: Home, Test and Settings keep their scroll place when Logs, the editor or the wizard is
    opened and closed (the states live in `MainActivity`).
  - Answered: one strategy per profile, chosen for all its sites (asked in point 4).
- #49 answered (asked what does not work; update to 0.7.0); #50, #51 were closed as duplicates
  (#50 has unrelated TikTok links). #48 is closed; its fix (2026-12-05) ships with this release.
- Verified: core tests with the real ciadpi (`CIADPI=…`), `LabHistoryTest`, app unit tests and
  renders (new `lab_history_tr`), app and engine lint, locally; CI.

### 2026-12-05 — Automatic strategy after a profile switch (#48)
- Why: #48 (with steps and a stack trace): switching profiles while the automatic strategy was
  testing crashed the app with `RejectedExecutionException` when the new profile failed to start
  and the service shut its worker down; the test thread then handed its result to a dead executor.
  Looking at it: the old profile's test was not cancelled by a switch either, so its strategy could
  be saved into the profile that runs next.
- Done: background threads (watchdog, automatic strategy, network and IPv6 watchers) and the start,
  stop and revoke paths hand work to the worker through `onWorker`, which drops and logs it after
  the service stopped. The automatic strategy is cancelled when another profile (or none) runs and
  applies its result only to the profile it tested.
- Verified: engine compiled, engine lint clean locally; CI. Not reproduced on a phone.
- Open: the reporter's other profile exited with 255 at start; asked for its strategy or a report.

### 2026-12-04 — 0.7.0 prepared
- Done: versionCode 10, versionName 0.7.0; `changelogs/10.txt` in five languages (≤ 500 bytes); the
  store descriptions list proxy mode (all under 4000 characters); About store screenshot 0.7.0.
  The test APK went to #45; the owner chose to release without waiting for its reporter.
- Released: #47 merged (7f2b8b1, with main's donations change merged in; proxy mode became
  DECISIONS #36), tag v0.7.0; release workflow run 47428778885 built the signed APKs.

### 2026-12-04 — Proxy mode (#45)
- Done (DECISIONS #36): `Profile.proxy` / `proxyPort`; the engine skips the VPN and the packet
  filter for proxy profiles, checks the port, shows the address in the notification and in
  `EngineState.Running.proxyPort`; no VPN permission asked for them (button, tile, widget,
  shortcut, boot). Editor: "Connection: VPN / Proxy" with the port; app list and ad blocking hidden
  in proxy mode. Home: "Proxy mode" card with the address and a copy button; the profile line says
  "Proxy 127.0.0.1:1080". Problem reports show `PROXY :port`. Strings in five languages; READMEs.
- Verified: `ProxyProfileTest`, app compiled, engine lint, `:app:testDebugUnitTest` with two new
  renders (`home_proxy_tr`, `profile_editor_proxy_tr`), locally. Not checked on a phone.
- Next: the owner looks at the renders; then the test APK goes to #45.
### 2026-12-04 — Donations (USDT TRC20)

- Done: `.github/FUNDING.yml` (Sponsor button → landing page `#support`), "Support" section with
  the USDT (TRC20) address and QR code on the landing page and in all five READMEs
  (DECISIONS #35). QR image: `site/donate-usdt-trc20.png`.
- Verified: the QR image decodes back to the address (OpenCV).
- Open: nothing in the app itself; F-Droid's `Donate`/`Bitcoin`-style fields left out for now.

### 2026-11-28 — 0.6.2 prepared
- Done: versionCode 9, versionName 0.6.2; `changelogs/9.txt` in five languages (≤ 500 bytes); the
  About store screenshot rendered again (0.6.2). #42 answered (the bug is confirmed there) and
  closed; #43 asked for details and an update.
- Released: #44 merged (0d3cbb2), tag v0.6.2; release workflow run 46179548725 built the signed
  APKs and `SHA256SUMS`.

### 2026-11-28 — "System DNS" really keeps away from Cloudflare (#42)
- Why: a user in Russia picked "System DNS" (Cloudflare does not work there) but saw Cloudflare
  in use. The tunnel itself was right (with System DNS nothing goes to Cloudflare, no fallback to
  it), but two things were not:
  - the Strategy Lab's DNS check always asked `1.1.1.1` over plain UDP (`TunnelConfig`'s default,
    not the setting) and Cloudflare DoH as the reference;
  - home and the notification showed DoH counts ("0/120") with System DNS.
- Done: the DNS check uses the server chosen in Settings and runs only for a fixed server from the
  list (skipped, and logged, with System DNS or the user's own DoH server); with System DNS the
  stats say DoH is off.
- Verified: app compiled, `:app:testDebugUnitTest`, `:core:test`, engine lint, locally.
- Open: asked the user on #42 for a report with System DNS and QUIC blocking on, and where they
  saw Cloudflare; their "images work, video does not" sounds like QUIC or the video servers, not DNS.

### 2026-11-27 — Google's Maven Central mirror; store images again
- Why: the Gradle retry alone was not enough: Maven Central kept answering 429 for three minutes
  (CI run 45988770333).
- Done: `tools/ci/maven-mirror.gradle.kts` points Gradle's Maven Central at Google's mirror
  (`maven-central.storage-download.googleapis.com`); every workflow installs it into
  `~/.gradle/init.d`, and Robolectric's downloads use it too. The repo's build files are unchanged,
  so F-Droid builds as before. With it the screen tests ran in this container for the first time:
  store screenshots rendered again; only Settings (4: the DoH hint with the fallback) and About
  (5: 0.6.1) changed, so only those were kept (other files differed only in PNG encoding).
- Verified: `:core:test` and `:app:testDebugUnitTest` locally through the mirror; CI.

### 2026-11-27 — Your own DoH server (#40); 0.6.1 prepared
- Done (DECISIONS #34): "Your own DoH server…" in Settings → DNS with a checked address field;
  `AppSettings.isCustomDoh` / `customDoh`, `DohClient.urlFor` and `TunnelConfig.announcedDns` know
  it; the engine always uses DoH for it. Strings in five languages; READMEs mention it.
- #38 answered (0.6.0 is out) and closed.
- Release: versionCode 8, versionName 0.6.1; `changelogs/8.txt` in five languages.
- Verified: `CustomDohTest` (address checks, URL, announced address); app compiled and engine lint
  clean locally; the rest by CI. Not checked on a phone.
- Released: #41 merged (1f8cea1), tag v0.6.1; release workflow run 45991254789 built the signed
  APKs and `SHA256SUMS`. #40 answered (closed by the PR).
- Verified on Android 9 (Xiaomi Mi 6, Türk Telekom) with the CI debug APK: the profile starts,
  ping 6/6 sites open. Seen in that log, not looked into yet: DoH to 1.1.1.1 failed at once and
  the network's DNS took over, but it timed out now and then (`system DNS: Poll timed out`); and
  "another app's VPN is on" right after DPIMech's own start (Android 9 may report DPIMech's own VPN).

### 2026-11-27 — CI: Gradle again after Maven Central's 429
- Why: Maven Central answers "429 Too Many Requests" now and then to GitHub's shared runners; a job
  then died while fetching dependencies, before any test ran (e.g. CI run 45978707359, attempt 1).
- Done: `tools/gradle-retry.sh` runs `./gradlew` and, only when the log shows a 429 and no failed
  test or lint error, waits 60 s and runs it again (at most 3 runs). Used by every Gradle step of
  `ci.yml` and `release.yml`.
- Verified: the script against a fake `gradlew` (a 429 runs three times, a failed test once); CI.

### 2026-11-27 — Android 8–10 could not start with DoH or the QUIC switch on
- Found by the crash log (DECISIONS #31): Mücahid's report from 0.6.0 (Xiaomi Mi 6, Android 9) shows
  `start failed: NoSuchMethodError: ... Os.fcntlInt`. The packet filter (DoH, QUIC switch, system
  DNS, ad blocking) made its socket non-blocking with `Os.fcntlInt`, public only from Android 11;
  so since 2026-10-01 every start with DoH on (the default) failed on Android 8–10.
- Done: the socket pair is created non-blocking (`SOCK_SEQPACKET | O_NONBLOCK`; `SOCK_NONBLOCK` is
  `O_NONBLOCK` in Linux, and the `OsConstants.SOCK_NONBLOCK` field itself exists only from 10).
  CI now lints `engine` too (`:engine:lintDebug`), which would have caught it; its one old error
  (`ForegroundServicePermission` for `systemExempted`, allowed for VPN apps) is suppressed with a
  note. `core` checked by hand for Java APIs Android 8 lacks: none.
- Verified: `:engine:lintDebug` clean of errors locally; the rest by CI. Not checked on Android 9.
- Next: Mücahid tries the CI APK; then 0.6.1.

### 2026-11-26 — 0.6.0 prepared
- Done: versionCode 7, versionName 0.6.0; `changelogs/7.txt` in five languages (each ≤ 500 bytes);
  the full store descriptions list ad blocking and say where block lists come from (all under
  4000 characters); the About store screenshot test says 0.6.0 (PNGs not rendered again: Maven
  Central limits this container, so Robolectric cannot fetch its jar here).
- Released: #39 merged (3c1d71d), tag v0.6.0; release workflow run 45900039804 built the signed
  APKs and `SHA256SUMS`. F-Droid picks the tag up by itself.

### 2026-11-26 — Block lists from a catalog on GitHub
- Why: the owner wants no list addresses in the code, only open lists hosted on GitHub-like sites,
  downloaded when picked.
- Done: `blocklists/catalog.json` (6 lists: HaGeZi Light/Normal/Pro, AdGuard DNS, StevenBlack,
  1Hosts Lite; notes in five languages); `BlockListCatalog` parses it, `AdblockStore` downloads and
  keeps it (weekly refresh with the other lists), the editor shows its lists with licence and
  source. OISD and Peter Lowe's list dropped. Debug builds from CI read the catalog of their branch
  (`BuildConfig.CATALOG_BRANCH`), release builds `main`.
- Verified: `BlockListCatalogTest` (every entry usable, open licence, code host, all notes),
  `AdblockTest`; app compiled locally.
- Verified on the owner's phone (CI debug APK of e2d6739): the catalog loads, lists download,
  ad blocking works.

### 2026-11-26 — Ad and tracker blocking per profile
- Done (DECISIONS #33): `Adblock.kt` in core (catalog, parser, `DomainSet`, `DnsBlocker`, blocked
  answers), `AdblockStore` / `AdblockLog` in engine, blocking in `PacketFilter`, own DNS address
  with blocking + DoH, bypass-off profiles. Profile editor: "DPI bypass" switch, "Ad blocking"
  section (lists with notes and status, add by address, update, "Never block"). Home: blocked count
  that opens "Recently blocked" with "Allow". Notification: count in the short line and its own
  line. Strings in all five languages; READMEs, PLAN, AGENTS.
- Verified: `AdblockTest` (parser on all three formats, packed set, allowlist and exceptions, DNS
  answers, old profiles read with blocking off); the parser and set timed on the real lists
  (AdGuard: 194 000 names, 4.1 MB, parse 141 ms, load 11 ms, 100 000 lookups 43 ms); engine and app
  compiled locally (Android SDK now in the container); the rest by CI.
- Not checked on a phone yet: blocking in apps and Chrome, the app shown for a blocked name, the
  editor and the "Recently blocked" screen.
- Next: the owner tries the CI APK; store texts (fastlane) when it is released.

### 2026-11-24 — Other VPN apps: the permission check and the log (#38)
- Why: a DuckDuckGo App Tracking Protection user says it turns off now and then with DPIMech
  installed, even with the bypass off and no widget, tile, shortcut or start on boot.
- Done (DECISIONS #32): `VpnPermission` wraps `VpnService.prepare()` (which hands the VPN to the
  caller and stops another VPN app once DPIMech was allowed) and logs every call; the widget no
  longer calls it on redraw (last known answer instead). `NetworkIdentity` logs when another app's
  VPN turns on and off. Problem reports take the log from `files/log.txt` (with an "app started"
  line per run), so lines from before the app was closed in the background are kept.
- Verified: core tests; app and engine by CI. Not checked on a phone with another VPN app.
- Next: the reporter answers whether DuckDuckGo still turns off with DPIMech force-stopped, and
  sends a report from a build with these lines.

### 2026-11-23 — The log survives a crash
- Why: a problem report from 0.5.0 on a Xiaomi Mi 6 (Android 9) says the app closes when "Start"
  is tapped, but the log held nothing after the crash: it was only in memory. The 0.5.0 release APK
  was taken apart (baksmali): the Android 10 DNS call is behind its version check and R8 keeps it
  there, so the system DNS code is not the obvious cause.
- Done (DECISIONS #31): `CrashRecord` + `LogFile` (core), `CrashRecorder` (engine): the log is also
  written to `files/log.txt`, an uncaught exception writes `files/crash.txt`, and turning a profile
  on leaves a mark until it ends. The next start puts the previous run's last 30 lines and the trace
  into the log. Starting, rebuilding the tunnel and restarting ByeDPI catch `Throwable`.
- Verified: `CrashRecordTest` (trace, previous run, file size limit); app and engine by CI.
- Next: the reporter tries the CI APK and sends a new report; ask whether 0.4.0 worked and whether
  turning DNS over HTTPS or the automatic strategy off changes anything.

### 2026-11-16 — 0.5.0 prepared
- Done: versionCode 6, versionName 0.5.0; `changelogs/6.txt` in all five languages (each under
  500 bytes); the About store screenshot test says 0.5.0 (the PNG is not rendered again here, no
  Android SDK in this container; it still shows 0.4.0).
- Verified: the owner ran the CI debug APK on a phone (system DNS, DoH with fallback: 6 of 6 sites
  open), and the reporter of #35 says it works on their network.
- Released: #36 merged, tag v0.5.0 on cb10815; release workflow run 43896451530 built the signed
  APKs and `SHA256SUMS`. F-Droid picks the tag up by itself.
- Next: run Actions → "Delete old artifacts" once.

### 2026-11-16 — Smaller CI artifacts
- Done: CI ran twice per PR commit (push and pull_request) and kept a ~100 MB debug APK set (four
  ABIs and universal) for 90 days each time: ~490 artifacts. Now one run per commit (pull requests
  only from forks), docs-only pushes skip CI, a newer push cancels the older run on the same branch,
  only the arm64 debug APK is kept (7 days), renders / lint / test reports only when a job fails
  (3 days). `cleanup-artifacts.yml` (run by hand) deletes what older runs left. F-Droid and releases
  are untouched: F-Droid builds from tags and takes the signed APK from GitHub releases.
- Verified: both workflow files parse as YAML; the next CI run shows the rest.

### 2026-11-16 — System DNS and an automatic fallback to it (#35)
- Done: a user reported that Google and similar DNS do not work on some networks (providers block
  them, DoH included), only the system DNS. Two parts, as the owner asked:
  "System DNS (the network's own)" in the DNS list, and an automatic fallback to it. The apps then
  get 198.18.0.2, an address inside the tunnel that only the packet filter answers, by asking the
  real network's resolver from outside the VPN (`SystemDns`: Android's resolver on 10+, so Private
  DNS applies; UDP to the network's DNS server on 8–9). With DNS over HTTPS on, `DnsChain` asks the
  chosen server first and the network's own DNS when it does not answer; the first fallback is
  logged and notified once. The DoH switch is greyed out with the system DNS.
- Verified: `:core:test` here (`DnsChain`, announced address); the app and engine were not built here
  (no Android SDK in this session), CI builds and lints them.
- Next: phone test on a network that blocks 8.8.8.8 / 1.1.1.1.

### 2026-11-15 — 0.4.0 prepared
- Done: versionCode 5, versionName 0.4.0; `changelogs/5.txt` in all five languages (each under
  500 bytes); the About store screenshot says 0.4.0. Store screenshots 2–5 rendered again in all
  five languages: they show the site summary row instead of the chips (1 is unchanged).
- Verified on an emulator (Android 15, x86_64) with the debug APK of CI run 43699359690 (main
  `ff5dab3`), fresh install: wizard steps 1–3; the site summary row and its bottom sheet (search,
  select, counter, "App + site" / "Site" labels, 35 rows) in the wizard and the profile editor;
  the strategy test ran 18 strategies and turned the bypass on (6 of 6 sites open); the chameleon
  shows in the status bar, the ongoing notification and the Quick Settings tile. From the CI
  renders: the summary row in the Strategy Lab, "DPIMech green" in the Material You setting.
- Not checked on the emulator: the two new DNS servers in use, the launcher shortcut icons, the
  Turkish, Russian, Persian and Arabic screens.
- Note: the wizard starts the Lab before the notification permission is asked, so on a fresh
  install the Lab's progress notification is not shown until the permission is granted.
- Released: tag v0.4.0, release workflow run 43701381362 built the signed APKs and `SHA256SUMS`.

### 2026-11-15 — Green everywhere
- Done: the Material You setting still said the fallback colours were "DPIMech purple" (all five
  languages); it says green now, as the theme has been since the chameleon logo. The three launcher
  shortcut icons (Test, Logs, Turn off) were still purple; now the logo's green.
- Verified: no purple colour value or wording left in app, engine or site resources.
- Also: the status bar / notification icon and the Quick Settings tile showed a "path that splits"
  glyph (it looked like a fork); both are the chameleon now, one colour, from the same path as the
  themed launcher icon, scaled to 24 dp.

### 2026-11-15 — Ready-made sites in a bottom-sheet list
- Done: with 35 packs the chip rows filled the profile editor, the wizard and the Strategy Lab. The
  owner picked option C of four mockups: one summary row ("Discord, YouTube · 2 ready-made sites")
  that opens a bottom sheet with search and a multi-select list; each row shows on the right, at a
  fixed width, whether the pack covers an app too ("App + site") or a site only. No categories
  (owner's choice). `SitePicker.kt`; strings in all five languages (plurals for the counts).
- Verified: not compiled here (Gradle could not download dependencies in this session); CI builds,
  lints and renders the screens. The store images still show the old chips until they are rendered
  again.
- Next: render the store images again once a build works here.

### 2026-11-15 — Issues #28 and #29: more sites, two DNS servers
- Done: #29 — DNS4EU (unfiltered, 86.54.11.100, DoH on unfiltered.joindns4.eu) and Comss
  (83.220.169.155, DoH on dns.comss.one) in the DNS list. Both only serve DoH under their names, so
  `DohClient` uses the names there (resolved by the system: DPIMech is outside its VPN). DNS over QUIC
  (the issue's `quic://dns.comss.one`) is not supported; the same server's DoH is used instead.
  #28 — 18 site packs added to the desktop repository's `domains.json` (Wikipedia, Twitch, Kick,
  Rumble, Odysee, BitChute, Dailymotion, Niconico, Rutube, VK Video, TwitCasting, GoodGame,
  Joystick.tv, 3Speak, COS.TV, PeerTube search, Matrix, Pornhub) and copied here. The IP addresses
  in the issue are not used: DPIMech does not pin IPs, and they change.
- Verified: both DoH endpoints answered a DNS query, the plain DNS addresses answered on UDP 53, and
  every probe host answered HTTPS (2026-11-15). Gradle could not download dependencies in this
  session (Maven Central rate limit), so tests and lint run in CI only.
- Next: merge the desktop PR first (the app downloads `domains.json` from its `main`).

### 2026-11-14 — On F-Droid
- Done: fdroiddata!50840 merged; DPIMech is on F-Droid. "Get it on F-Droid" badges (each README in
  its own language, the website's download section) and an F-Droid row in the download tables.
  F-Droid ships our own signed APK (reproducible build, `AllowedAPKSigningKeys`), so people can
  switch between F-Droid, GitHub and Obtainium without reinstalling.
- Verified: the app is in F-Droid's index; badge images answer for all five languages.
- Next: new `v*` tags reach F-Droid by themselves (`AutoUpdateMode: Version`); IzzyOnDroid is
  still open.

### 2026-11-07 — v0.3.0 released; F-Droid build moved to it
- Done: tag `v0.3.0` on 0b7d267, release workflow green (signed APKs + SHA256SUMS). The draft in
  `docs/fdroid/` names 0.3.0 (versionCode 4, commit 0b7d267); the owner makes the same change on
  fdroiddata!50840 (only the newest version is listed).
- Next: MR pipeline green (incl. the reproducible build check), then wait for the merge.

### 2026-11-07 — Sites pick the strategy, bypass for every connection; desktop logo
- Done: the wizard and new profiles no longer use the domain filter: the sites are what strategies
  are tested with, the strategy then works for all connections of the chosen apps or the whole
  phone (DECISIONS #28). Texts in five languages, READMEs, store descriptions, site and PLAN.
- Done: the desktop app's hand-drawn chameleon (Kim De Vries) replaces the octopus: launcher icon
  (vector, white background, themed icon), wizard and About logo, store icon and feature graphic,
  site logo and favicon; credits in About, READMEs and the site; green fallback colour scheme
  (DECISIONS #29). Masters copied into `art/`.
- Verified: app tests (incl. `WizardTest`), `CountryPresetTest`, lint (no new warnings); store
  images rendered again. Emulator on a Turkish DPI line: whole-phone profile ("all sites") with
  pornhub.com as test site opens the page fully incl. its CDN, Wikipedia still opens, ping 6/6.
- Release: 0.3.0, versionCode 4, `changelogs/4.txt` in five languages (all ≤ 500 bytes).
- Next: tag `v0.3.0` after the merge, then move the F-Droid MR's build to that commit.

### 2026-11-07 — Wizard kept the tested sites; bug report from Russia checked
- Done: since 0.2.1 the provider is looked up when the wizard test starts; the country it found
  reset the chosen sites to that country's list, so the saved profile had other sites than the
  tested ones (e.g. Discord + YouTube tested, Discord + Roblox + Wattpad + Imgur saved). The
  country now fills in its sites only before the user picks sites or starts the test.
- Verified: new `WizardTest` (failed before the fix); app tests; on an Android 15 emulator on a
  Turkish line with DPI: wizard → Lab finds "OOB SNI + TLS rec", Discord opens in Chrome, ping
  6/6, saved profile keeps the tested sites.
- Open: the Russian report (AS61360, X profile): all 12 standard strategies got resets for x.com;
  not reproducible from Turkey. pornhub.com loads only half without `phncdn.com` (its CDN, also
  blocked). `:core:test` has two failures on Windows only (path separators), green on Linux.

### 2026-10-18 — F-Droid device test passed; its two suggestions
- Done: fdroiddata!50840 was tested on a device (Redmi Note 8T, Android 13): every checklist item
  passed, VirusTotal 0/68, first launch only reaches raw.githubusercontent.com, ipwho.is only after
  "Test my connection", never with the switch off. Its two suggestions: with the lookup off, the
  Lab and the home card said "looking up your provider" forever; they now say the lookup is off
  (Lab) or show no provider (home). The descriptions (store, READMEs) say that in whole-phone mode
  every app's DNS goes to the DNS server chosen in Settings.
- Verified: tests, lint unchanged.
- Next: F-Droid merges the MR; these changes ship with the next release (F-Droid picks up new
  tags itself after the merge).

### 2026-10-03 — v0.2.1 prepared
- Done: versionCode 3, versionName 0.2.1; `changelogs/3.txt` in five languages (provider lookup
  switch, typed domains, packs optional in the Lab, new shared site packs).
- Verified: changelogs ≤ 500 bytes; tests, lint; store images (About shows 0.2.1).
- Next: the owner creates the `v0.2.1` release; then the F-Droid MR's build moves to its commit
  and the owner answers the static review.

### 2026-10-03 — ipwho.is only when needed (F-Droid static review)
- Done: F-Droid's static review found nothing else (VirusTotal 0/68, build matches, VPN scope and
  argument policy checked) but asked about ipwho.is: lookups now run only with the automatic
  strategy after the wizard, or when the user starts a test, and a new setting turns them off
  (DECISIONS #27). Store descriptions (5 languages), READMEs and the site say which services the
  app talks to.
- Verified: core and app tests, lint unchanged; store images rendered again.
- Next: the owner answers the review on the MR after this is merged and released (v0.2.1).

### 2026-10-03 — F-Droid review
- Done: review comments on fdroiddata!50840 answered by the owner: builds name the full commit
  hash, only the newest version (0.2.0) is listed, category `VPN & Proxy`. The reviewer calls it
  mostly ready; F-Droid tests it when the queue allows. `docs/fdroid/` copies the MR's file.
- Verified: MR pipeline green (build, reproducible APK check, checkupdates, lint).
- Next: a new release before the merge means adding its build to the MR (newest only).

### 2026-10-02 — Typed sites: no early pills, testable in the Lab
- Done: the domain field made a pill as soon as a dot was typed, because some keyboards (Samsung's
  address keyboard) put a space after "."; now only finished names (a dot inside, not at the end)
  become pills, a name without a dot is not a site, and autocorrect is off (`Hostlist.splitTyped`).
  The pill field (`DomainInput.kt`) is also in the Strategy Lab and the wizard: packs are optional,
  sites typed by hand are tested alone or with packs, and join the profile the result is used for
  (new profiles are named after them when no pack was chosen).
- F-Droid review (fdroiddata!50840): builds must name the full commit hash, not the tag; the draft
  in `docs/fdroid/` now does, and has the 0.2.0 build (commit e904087, the `v0.2.0` tag).
- Verified: `HostlistInputTest` (space after a dot, URLs, words without a dot); app tests, lint
  unchanged; Lab and wizard renders checked.
- Next: phone test of typing domains on the Samsung keyboard.

### 2026-10-02 — v0.2.0 prepared
- Done: versionCode 2, versionName 0.2.0; `changelogs/2.txt` in all five store languages (start on
  boot / always-on VPN, quick check, profile backup, next profile from the notification, weekly
  list update, site list shared with desktop, Iran/Belarus/Egypt, Persian and Arabic).
- Verified: changelogs ≤ 500 bytes (337–463); tests, lint; store images rendered again (About shows
  0.2.0).
- Next: the owner creates the `v0.2.0` release on GitHub; F-Droid picks up new `v*` tags itself
  (`AutoUpdateMode: Version`) once fdroiddata!50840 is merged. Phone test of the new features.

### 2026-10-02 — Site packs from the desktop's domains.json
- Done: the desktop app had meanwhile moved its packs to `strategies/domains.json` (with translated
  names and the countries where each site is blocked), so Android reads that file instead of
  `packs.json`. The desktop PR now only adds `android_packages` to it (desktop DECISIONS #46). New
  packs on phones: Telegram, WhatsApp, TikTok, SoundCloud and independent news for Belarus and
  Egypt. Pack chips and new profile names use the translated name when the file has one.
- Verified: `CatalogTest` (names, countries, ids); app tests, lint unchanged; store images
  rendered again (the wizard and Lab show the new packs).
- Next: build the whole-phone country lists from the file's `countries` instead of
  `CountryPreset`; v0.2.0.

### 2026-10-02 — Site packs shared with the desktop app
- Done: the packs live in the desktop repo's `strategies/packs.json` (desktop branch
  `site-packs-json`, its DECISIONS #43). `DomainPack` reads the embedded copy, checks every host and
  package name, and the strategy list update also downloads the newest file, which is used from
  then on (cached like `default.json`). Desktop gets the five packs only Android had.
- Verified: `CatalogTest` (embedded file, bad hosts, package names, repeated ids, wrong format);
  desktop `cargo fmt/clippy/test`; app tests and lint unchanged.
- Next: merge the desktop PR first (until then the download answers 404 and the built-in list stays
  in use); then v0.2.0.

### 2026-10-02 — Countries and Persian / Arabic
- Done: presets for Iran, Belarus and Egypt; Kazakhstan has no widely reported blocks of these
  services, so it keeps the generic list (DECISIONS #25). The wizard names a country only when it
  has its own list. App and engine strings in Persian and Arabic (all 239, plurals included),
  language picker and `locales_config`, store listing (title, short and full description,
  screenshots rendered in each language with the matching country), README.fa.md and
  README.ar.md (right-to-left), language links in every README and on the website. READMEs
  mention start on boot, quick check and profile backup, and the boot permission.
- Verified: every translated string keeps the English placeholders (script check, 0 problems);
  `CountryPresetTest`; store renders show the mirrored layout; lint unchanged.
- Next: v0.2.0 release (versionCode 2, changelog), phone test of always-on and backup.

### 2026-10-01 — Profile backup and quick site check
- Done: Settings → Backup saves all profiles to a file (`ProfileBackup`, format
  `dpimech-profiles` v1, includes per-network strategies) and restores them (same id replaced,
  others added) through Android's file picker, no storage permission. The Test tab starts with
  "Quick check": one address, checked directly and through a short-lived ciadpi limited to that
  host with the selected profile's strategy for this network (`QuickCheck`), answered in plain
  words (opens / blocked but opens with the bypass / does not open).
- Verified: `QuickCheckBackupTest` (verdicts, engine limited to the host and list removed, bad
  strategy, pasted address, backup round trip and merge, foreign/newer files rejected); renders
  `lab_quick`, `settings_full`; lint unchanged. The first test run caught the missing domain
  filter in the quick check.
- Next: countries Iran, Kazakhstan, Belarus, Egypt with Persian and Arabic (owner's choice).

### 2026-10-01 — v0.2.0 plan; start on boot, always-on VPN, list auto-update
- Plan for v0.2.0 agreed with the owner (PLAN.md 4b). Discord voice works on the owner's phone,
  so that open item is closed.
- Done: `BootReceiver` turns the selected profile on after boot when "Start when the phone
  starts" is on and the VPN permission exists. The service remembers the last start request
  (`StartMemory`) and replays it when Android starts it for always-on VPN or after the system
  killed it. Strategy lists are downloaded on app start when older than a week (switch in
  Settings, on by default). The bypass notification has "Next profile" when there is one.
- Verified: `SystemStartTest` (boot on/off, no permission, start memory round trip, next-profile
  button only with another profile); lint unchanged.
- Next: phone test of always-on (Settings → Network → VPN → DPIMech → Always-on) and a reboot.

### 2026-10-01 — Screenshots on the website
- Done: a "Screenshots" section (five store screenshots as small windows, scrolls sideways on
  phones). The Pages workflow copies them from `fastlane/…/en-US/images/phoneScreenshots`, so the
  store images stay the only copy; it also runs when those images change.
- Verified: Chromium renders at 1100 px (all five fit) and 390 px (scrolls).
- F-Droid pipeline warnings, for the record: NDK 29 not preinstalled (downloaded, fine), androguard
  knows API levels only up to 28 (tool limit), CI config/pip notices; the one report entry is the
  "Reproducible build APK" info item. Nothing to change on our side.

### 2026-10-01 — fdroiddata merge request !50840
- Opened by the owner. First pipeline: rewritemeta wanted two lines re-wrapped (newer formatter),
  and `fdroid build` stopped with "Unused scandelete path": the scanner only *warns* about
  hev's `wintun.dll`, and a warning does not use `scandelete`, which is then an error. Fixed with
  `rm:` (the directory is deleted before the scan) and the formatting the CI asked for.
- Second pipeline (after the owner replaced the file): every job green. F-Droid built the app
  from the v0.1.0 tag and "compared built binary to supplied reference binary successfully", so
  F-Droid will ship the APK signed with our key.
- Next: wait for the F-Droid reviewers; after the merge, add F-Droid back to the website and the
  READMEs.

### 2026-10-01 — Release APK tested on a phone
- Verified: the signed, minified v0.1.0 release APK (`dpimech-0.1.0-universal.apk`) works on the
  owner's Samsung Galaxy S23.
- Next (owner): fdroiddata merge request (docs/FDROID.md, steps 4–6).

### 2026-10-01 — v0.1.0 released, F-Droid metadata complete
- Done: release workflow (attempt 2) published v0.1.0 with signed APKs; certificate SHA-256
  `dd5e5e13…26ca` (`CN=Halil Kahraman, O=DPIMech`) put into `AllowedAPKSigningKeys`;
  merge request text in docs/FDROID.md.
- Verified: `sha256sum -c` on the release; apksigner shows one signer (v2); a clean local build of
  the tag matches the signed APK (`apksigcopier compare`); `fdroid rewritemeta` leaves the file
  unchanged and `fdroid lint` (with fdroiddata's categories and anti-features) reports nothing.
- F-Droid and IzzyOnDroid are not mentioned on the website or in the READMEs until the app is
  actually published there (owner's wish); add them back then.
- Next (owner): GitLab fork of fdroiddata and the merge request (docs/FDROID.md, steps 4–6); try
  the release APK on the phone.

### 2026-10-01 — Public repository, READMEs for the first release
- Done: README (en/tr/ru) rewritten for users: badges, download (GitHub Releases, Obtainium,
  F-Droid in progress), desktop version up front, screenshots from fastlane, features, how it
  works, permissions and the app's own network requests, building, credits. Website: download
  cards (Obtainium instead of IzzyOnDroid, F-Droid "in progress"), release note instead of
  "early stage", new features listed.
- Release: `v0.1.0` created by the owner on GitHub (tags cannot be pushed from the agent's
  environment); the first run failed with empty signing secrets, fixed by the owner and re-run.
- Next: certificate hash into `docs/fdroid/…yml`, fdroiddata merge request.

### 2026-10-01 — Release preparation for v0.1.0
- Done: store descriptions (en/tr/ru) list DoH, QUIC block, live traffic and ping, widgets and
  shortcuts; changelog 1.txt in all three languages (≤ 500 bytes); store screenshots re-rendered
  with the new home; Windows (PowerShell) steps for the release key in RELEASING.md.
- Verified: unsigned `assembleRelease` with R8 builds; dexdump shows `TProxy` natives and the new
  services/activities kept; four ABIs carry libciadpi and libhev-socks5-tunnel.
- Next (owner): release key + four secrets, then tag `v0.1.0`; then the certificate hash goes
  into `docs/fdroid/…yml` and the fdroiddata merge request (docs/FDROID.md). The minified release
  build has not been run on a phone yet: install the release APK and try it before the MR.

### 2026-10-01 — Phase 3b: ping, Live Updates, per-profile widgets, more shortcuts
- Done: average ping (connect + TLS handshake through ciadpi to the profile's sites, `Ping` +
  `SiteCheck.measure`) 3 s after start, every 5 min, after a strategy switch and from the refresh
  button on home; shown on home and in the notification. Home tiles under the chart have equal
  height. `LabService` keeps the Strategy Lab running in other apps with a progress notification
  (Android 16 Live Update via `LiveProgress`, plain progress bar before) and a result
  notification; the automatic test shows its progress in the bypass notification. Widgets can be
  bound to a profile (`WidgetConfigActivity`, reconfigurable). Long-press menu: Turn off (while
  on), profiles, Strategy test, Logs.
- Verified: `PingTest`; app tests for the shortcut list (off/on), the Turn off shortcut, a bound
  widget starting its own profile, the config screen binding; renders (`home_traffic`,
  `widget_config`, `widget_bound`); lint.
- Next: phone test (Live Update chip needs Android 16 and the user's permission for promoted
  notifications).

### 2026-10-01 — DoH and QUIC in the tunnel, new home with live traffic
- Done: `PacketFilter` (engine) sits between the TUN and hev when DoH or the QUIC switch is on:
  UDP 53 is answered over DoH (`DohClient`, RFC 8484 POST to the DNS server's endpoint by IP;
  plain DNS through ciadpi when DoH fails, 60 s rest after 3 failures), UDP 443 is dropped.
  Settings: "Encrypted DNS (DoH)" on by default, "Block QUIC" off. `TrafficStats` samples hev's
  counters every second → home chart and the ongoing notification (rates, totals, DNS, QUIC,
  restarts, uptime). Home redesigned (hero card, chips, chart, stat tiles, profile list card).
  Owner's new ideas recorded as Phase 3b.
- Verified: `TunnelDnsTest` (IPv4/IPv6 UDP build + parse with checksums checked independently,
  filter verdicts, SERVFAIL, DoH id handling and rest), `TrafficStatsTest`; renders of home
  (light, dark, Turkish, off); lint. The container cannot reach DoH servers by IP, and the packet
  path needs Android, so the real check is on the phone: open a blocked site with DoH on, look at
  "DNS (DoH)" on home and the log line "tunnel up (…, DNS over HTTPS …)".
- Next: phone test of DoH/QUIC; Phase 3b items.

### 2026-10-01 — Phone feedback on Phase 3
- Done: launcher shortcuts are labelled "DPI · <profile>" (long label "Start DPI with <profile>
  and open <app>"), so they no longer look like the app's own icon name; extra domains in the
  profile editor are pills (type or paste, separators or Done add them, ✕ removes; pasted URLs
  are reduced to the host by `Hostlist.parseInput`); commits are now authored as the owner.
- Verified: `HostlistInputTest`, shortcut label assertions in the app tests, editor render
  `profile_editor.png`, lint clean.
- Next: owner re-tests shortcuts and the editor on the phone.

### 2026-10-01 — Phase 3: widget and shortcuts (QR dropped)
- Done: home-screen widget (green ON / grey OFF like the app, active profile, next profile; taps
  open the app when a profile or the VPN permission is missing); launcher shortcuts for up to four
  profiles and "Add to home screen" in the profile editor: turn the profile on, wait until it runs,
  then open its app (e.g. Discord); without VPN permission the main screen asks first and then opens
  the app. QR profile sharing removed from the plan (DECISIONS #22).
- Verified how: 92 tests; new Robolectric tests render the widget, press "next profile", publish
  shortcuts and run the shortcut with and without VPN permission; lint clean.
- Open/next: try the widget and a pinned Discord shortcut on the phone.

### 2026-10-01 — Phone test passed
- Done: owner tested the build from `main` (after #6) on a phone.
- Verified how: on the phone — Discord opens with the bypass on; the IPv6 "Network is unreachable"
  bursts are gone; Wi-Fi ↔ mobile data switch, battery dialog and list update work.
- Open/next: release key and first signed release (`docs/RELEASING.md`), then the F-Droid merge
  request (`docs/FDROID.md`); Phase 2 leftovers: DoH inside the tunnel, QUIC switch.

### 2026-10-01 — Phone feedback: network line, provider on mobile data, battery, list update
- Done: app-wide network watcher (Wi-Fi / mobile data, operator by MCC+MNC, provider by ipwho.is),
  logged on every change and shown under the power button with the strategy remembered for that
  network; Türkiye's mobile operators matched by code; battery-optimisation request fixed (missing
  permission) with state shown; strategy list update shows progress and last update time; wizard
  country from network → SIM → phone, Turkish text without a case suffix.
- Verified how: 82 tests (core with the real ciadpi; Robolectric renders of home on Wi-Fi and on
  mobile data, settings in Turkish), lint clean, store screenshots regenerated.
- Phone test by the owner: everything works, Discord opens. The log showed "connect: Network is
  unreachable" bursts: IPv6 attempts on an IPv4-only network. Fixed: the TUN takes IPv6 only when
  the network has a global IPv6 address and is rebuilt when that changes; repeated log lines fold.
- Open/next: owner re-tests on the phone (Wi-Fi ↔ mobile data switch, battery dialog, list update,
  no more unreachable bursts).

### 2026-10-01 — F-Droid submission prepared
- Done: fdroiddata build metadata (`docs/fdroid/io.github.halilkhrmn.dpimech.yml`) and
  `docs/FDROID.md` with the steps; reproducible-build fields (Binaries, AllowedAPKSigningKeys).
- Verified how: `fdroid lint` clean and `fdroid rewritemeta` leaves the file unchanged (using
  fdroiddata's categories and anti-features); F-Droid's source scanner: 0 problems; a fresh clone
  built the F-Droid way (no wrapper, plain Gradle 9.8, no signing) produces the APK at `output`.
- Open/next: first signed release, then fill in the certificate hash and open the merge request.

### 2026-10-01 — Logs, problem report, Material You switch, store listing
- Done: Logs screen (live, copy, clear); "Report a problem" (GitHub issue or e-mail, the user sees
  the report first); notification settings (strategy change, bypass stopped) with event
  notifications from the service; settings grouped in sections; Material You switch (power button
  stays green); fastlane metadata in en/tr/ru with generated store images; reproducible builds.
- Verified how: 61 tests (core + 15 screen renders + 15 store screenshots), lint clean; release
  APK manifest has no debuggable/testOnly/cleartext flags, 2.8 MB; two clean release builds in
  different directories are byte-identical; fastlane texts within limits, HTML well-formed.
- Open/next: owner decides on IzzyOnDroid given its AI policy (docs/IZZYONDROID.md), sets the
  GitHub repository description, creates the release key; phone test.

### 2026-10-01 — Friendlier app: navigation, wizard, settings, automatic strategy
- Done: bottom navigation (Home, Test, Settings, About); home with one big green ON / grey OFF button
  and a status line; settings (language, automatic strategy, DNS server, list update, wizard,
  always-on VPN, battery, notifications); About screen; first-start wizard (whole phone with the
  country's commonly blocked sites, or only some apps → test → turn on); automatic strategy in the
  VPN service per provider; country presets (TR, RU) and five new site packs.
- Verified how: 58 tests (core + 12 Robolectric screen renders), lint clean, debug build; screenshots
  of every main screen checked by eye (light, dark, Turkish). Probe hosts of the new packs answer HTTPS.
- Open/next: phone test of the wizard and the automatic strategy on a real network change.

### 2026-10-01 — Phase 2: Strategy Lab, watchdog, DNS check, per-network memory, release workflow
- Done: `LabRunner` (baseline, 4 engines at a time, confirmation rounds), `Socks5`, `SiteCheck`,
  `Watchdog`, `IspLookup`, `DnsCheck`, per-provider strategy memory in `Profile`; Lab screen with
  ISP presets, DNS warnings and "use the best and turn on"; watchdog and network-change handling
  in the VPN service; foreground-service type fallback; signed release workflow with ABI splits.
- Verified how: 43 core tests (1 skipped locally: TUN end-to-end). New `LabIntegrationTest` runs the
  real ciadpi against a local HTTPS server whose fake DPI resets connections when the first TLS
  record names the blocked host: baseline and a no-op strategy fail, `-r 1+s` passes and is
  confirmed (5/5 repeated runs). DNS wire format tested against a fake DNS server and a real DoH
  answer. Signed release build of all five APKs verified with apksigner (throwaway key).
- Open/next: phone test; owner creates the release keystore and secrets (docs/RELEASING.md);
  DoH inside the tunnel and the QUIC switch need engine work (DECISIONS #13, #15).

### 2026-10-01 — Landing page and icon
- Done: `site/` in the desktop page's style (same logo, favicon, flags) with a Desktop / Android
  switcher; the desktop page gets the matching switcher in halilkhrmn/dpimech#8. `pages.yml` deploys
  `site/` from `main`. Launcher icon is now the desktop octopus. README in en/tr/ru.
- Verified how: both pages rendered in Chromium at 1000 px and 390 px (no script errors, no sideways
  scroll); icon checked under a round mask.
- Open/next: owner sets Settings → Pages → Source: "GitHub Actions" once in this repository.

### 2026-10-01 — Phase 1 skeleton: core, engines, VPN service, UI
- Done: Gradle project (AGP 9.4.1, Kotlin 2.4.20, Gradle 9.8); `core` module ported from desktop
  (`default.json` parser, ByeDPI argument policy, packs, ISP table, Lab scoring) plus Android parts
  (ciadpi argv with per-group `--hosts` for the domain filter, VPN app lists, hev config, saved
  profiles); engines as pinned submodules built with ndk-build (arm64, armv7, x86_64, x86; 16 KB
  pages); `engine` module (VpnService, ciadpi child process, hev JNI); `app` module (Compose UI,
  app picker, strategy list refresh, Quick Settings tile, en/tr/ru strings); CI workflow.
- Verified how: 25 core tests pass locally (+1 skipped: TUN end-to-end); ciadpi integration test against the real binary (listed hosts and
  subdomains desynced, others untouched, also with `-A` auto groups); `assembleDebug`,
  `assembleRelease` (2 MB, R8 keeps the JNI class) and `lintDebug` clean locally. The TUN end-to-end
  test could not run in the dev container (kernel without IPv6, hev opens AF_INET6 sockets); it passes
  in CI (run 3: TCP and UDP of a uid routed into a TUN reach the target through hev and ciadpi).
  CI also builds the debug APK and runs lint.
- Open/next: install the CI APK on a phone and try Discord/YouTube profiles; DNS is plain UDP to
  1.1.1.1 through ciadpi until DoH/DoT (Phase 2); engine restart/watchdog (Phase 2); release signing.

### 2026-10-01 — Plan
- Done: researched engines usable without root, agreed scope with the owner, wrote `PLAN.md`,
  `DECISIONS.md`, `AGENTS.md`.
- Verified how: scope reviewed in conversation with the owner.
- Next: Gradle skeleton, native submodules (byedpi, hev-socks5-tunnel), CI that builds a debug APK.
