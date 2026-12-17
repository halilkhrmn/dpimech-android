package io.github.halilkhrmn.dpimech.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onAllNodesWithText
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.halilkhrmn.dpimech.core.AppMode
import io.github.halilkhrmn.dpimech.core.AppSettings
import io.github.halilkhrmn.dpimech.core.CountryPreset
import io.github.halilkhrmn.dpimech.core.LabResult
import io.github.halilkhrmn.dpimech.core.LabStrategy
import io.github.halilkhrmn.dpimech.core.Profile
import io.github.halilkhrmn.dpimech.core.SavedProfiles
import io.github.halilkhrmn.dpimech.core.StrategyEntry
import io.github.halilkhrmn.dpimech.data.LabState
import io.github.halilkhrmn.dpimech.engine.EngineState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Renders the main screens on the JVM (Robolectric) so the layout can be checked without a
 * phone. Images land in app/build/screenshots/; the test fails if a screen does not compose.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val strategy = StrategyEntry("TLS record split", "-r 1+s")
    private val whole = CountryPreset.forCountry("TR").profile("1", "Blocked sites", strategy)
    private val discord = Profile("2", "Discord", packs = listOf("discord"), strategy = strategy, apps = listOf("com.discord"), appMode = AppMode.ONLY_SELECTED)
    private val saved = SavedProfiles(listOf(whole, discord), "1")
    private val stats = sampleStats()

    private fun shot(name: String, content: @Composable () -> Unit) {
        compose.setContent { DpimechTheme(content = content) }
        compose.onRoot().captureRoboImage("${System.getProperty("roborazzi.output.dir", "build/screenshots")}/$name.png")
    }

    private fun home(engine: EngineState, profiles: SavedProfiles = saved) = shot("home_${engine::class.simpleName}") {
        HomeScreen(profiles, engine, {}, {}, {}, {}, {}, PaddingValues())
    }

    @Test @Config(qualifiers = "+tr") fun homeTurkish() = shot("home_tr") {
        HomeScreen(saved, EngineState.Running("1", "Engelli siteler", "TLS record split"), {}, {}, {}, {}, {}, PaddingValues(), stats = stats)
    }

    @Test @Config(qualifiers = "+tr") fun wizardTurkish() = shot("wizard_tr") { WizardScreen(LabState(), "TR", {}, { _, _, _ -> }, {}, {}, {}) }

    @Test @Config(qualifiers = "+night") fun homeDark() = shot("home_dark") {
        HomeScreen(saved, EngineState.Running("1", "Blocked sites", "TLS record split"), {}, {}, {}, {}, {}, PaddingValues(), stats = stats)
    }

    @Test fun homeOff() = home(EngineState.Stopped)
    @Test fun homeOn() = shot("home_Running") {
        val tt = io.github.halilkhrmn.dpimech.core.IspInfo("Turk Telekom", 9121, "TR", io.github.halilkhrmn.dpimech.core.Isp.match(9121, ""))
        HomeScreen(
            saved.copy(profiles = listOf(whole.withStrategy(strategy, "AS9121"), discord)),
            EngineState.Running("1", "Blocked sites", "TLS record split"), {}, {}, {}, {}, {}, PaddingValues(),
            network = io.github.halilkhrmn.dpimech.core.NetworkInfo(io.github.halilkhrmn.dpimech.core.Transport.WIFI, isp = tt),
            stats = stats.copy(blockQuic = true, quicBlocked = 214),
        )
    }
    /** Tall screen, so the traffic card's tiles are in the picture. */
    @Test @Config(qualifiers = "w411dp-h1400dp-xxhdpi") fun homeTraffic() = shot("home_traffic") {
        HomeScreen(saved, EngineState.Running("1", "Blocked sites", "TLS record split"), {}, {}, {}, {}, {}, PaddingValues(), stats = stats)
    }
    @Test fun homeMobile() = shot("home_mobile") {
        HomeScreen(
            saved, EngineState.Stopped, {}, {}, {}, {}, {}, PaddingValues(),
            network = io.github.halilkhrmn.dpimech.core.NetworkInfo(io.github.halilkhrmn.dpimech.core.Transport.CELLULAR, "28601", "Turkcell"),
        )
    }
    @Test fun homeAutoTesting() = shot("home_auto") {
        HomeScreen(saved, EngineState.Running("1", "Blocked sites", "TLS record split", autoTesting = true), {}, {}, {}, {}, {}, PaddingValues())
    }
    @Test fun homeFailed() = home(EngineState.Failed("1", "ByeDPI did not start listening on port 1080"))
    @Test fun homeEmpty() = shot("home_empty") { HomeScreen(SavedProfiles(), EngineState.Stopped, {}, {}, {}, {}, {}, PaddingValues()) }

    @Test fun settings() = shot("settings") { SettingsScreen(AppSettings(language = "tr"), {}, {}, {}, { emptyList() }, 1_790_000_000_000, {}, {}, PaddingValues()) }

    /** The logo's green used when wallpaper colours are off (or before Android 12). */
    @Test fun homeGreen() {
        compose.setContent {
            DpimechTheme(dynamicColor = false) { HomeScreen(saved, EngineState.Stopped, {}, {}, {}, {}, {}, PaddingValues()) }
        }
        compose.onRoot().captureRoboImage("${System.getProperty("roborazzi.output.dir", "build/screenshots")}/home_green.png")
    }

    @Test fun profileEditor() = shot("profile_editor") {
        ProfileEditor(discord.copy(extraDomains = listOf("example.com", "cdn.example.net", "wattpad.com")), emptyList(), {}, {}, {})
    }

    /** Proxy mode (#45): the address card instead of the traffic chart. */
    @Test @Config(qualifiers = "+tr") fun homeProxy() = shot("home_proxy_tr") {
        val proxy = discord.copy(name = "Telegram proxy", proxy = true, proxyPort = 1080)
        HomeScreen(
            SavedProfiles(listOf(proxy, whole), "2"),
            EngineState.Running("2", "Telegram proxy", "TLS record split", proxyPort = 1080), {}, {}, {}, {}, {}, PaddingValues(),
            stats = stats.copy(encryptedDns = false, blockQuic = false),
        )
    }

    @Test @Config(qualifiers = "+tr-w411dp-h1100dp-xxhdpi") fun profileEditorProxy() = shot("profile_editor_proxy_tr") {
        ProfileEditor(discord.copy(name = "Telegram proxy", packs = listOf("telegram"), proxy = true, proxyPort = 1080), emptyList(), {}, {}, {})
    }

    @Test fun widgetConfig() = shot("widget_config") {
        io.github.halilkhrmn.dpimech.widget.WidgetConfig(saved, "2") {}
    }

    @Test fun labQuickCheck() = shot("lab_quick") {
        LabScreen(
            LabState(), emptyList(), listOf("discord"), "Blocked sites", {}, { _, _, _ -> }, {}, { _, _, _, _ -> }, null,
            quick = io.github.halilkhrmn.dpimech.data.QuickState(
                result = io.github.halilkhrmn.dpimech.core.QuickCheck.Result("discord.com", "TLS record split", null, 142),
            ),
            onQuickCheck = {},
        )
    }

    @Test @Config(qualifiers = "w411dp-h2700dp-xxhdpi") fun settingsFull() = shot("settings_full") {
        SettingsScreen(AppSettings(allowAutomation = true), {}, {}, {}, onRefreshStrategies = { emptyList() }, lastUpdated = null, onLogs = {}, onReport = {}, bottomPadding = PaddingValues())
    }

    @Test fun about() = shot("about") { AboutScreen("0.1.0", {}, {}, PaddingValues()) }

    @Test fun wizardWelcome() = shot("wizard_welcome") { WizardScreen(LabState(), "TR", {}, { _, _, _ -> }, {}, {}, {}) }

    @Test fun logs() = shot("logs") {
        LogsScreen(
            listOf(
                "08:00:01 turning on profile \"Blocked sites\" (TLS record split)",
                "08:00:01 started profile Blocked sites on port 41231",
                "08:00:03 automatic strategy: testing 12 strategies for AS9121",
                "08:00:41 automatic strategy: \"Disorder SNI\" works on AS9121 (8/8)",
                "08:00:41 network AS9121: switching to \"Disorder SNI\"",
            ),
            {}, {}, {},
        )
    }

    @Test fun report() = shot("report") {
        ReportDialog(
            io.github.halilkhrmn.dpimech.core.ProblemReport.build(
                "0.1.0", "Google Pixel 8, Android 16 (API 36)", AppSettings(), saved, "on (Blocked sites, TLS record split)", null,
                listOf("08:00:01 started profile Blocked sites on port 41231"),
            ),
        ) {}
    }

    @Test fun lab() {
        val std = LabResult.STANDARD_SET
        val state = LabState(
            running = false, finished = true, done = 18, total = 18,
            baseline = LabResult(null, 4, 8, 120, listOf("discord.com", "roblox.com")),
            results = listOf(
                LabResult(LabStrategy("TLS record split", "-r 1+s", std, recommended = true), 32, 32, 210, confirmed = true),
                LabResult(LabStrategy("Disorder SNI", "-d1 -s1+s", std), 6, 8, 180, listOf("roblox.com")),
                LabResult(LabStrategy("Fake + TTL", "-f1 -t6 -n {sni}", std), 0, 8, 0, error = "ByeDPI stopped at start (exit 1)"),
            ),
        )
        shot("lab") { LabScreen(state, emptyList(), listOf("discord"), "Blocked sites", {}, { _, _, _ -> }, {}, { _, _, _, _ -> }, null) }
    }

    /** "Each site separately" (#52): the switch and one strategy per site. */
    @Test @Config(qualifiers = "+tr-w411dp-h1500dp-xxhdpi") fun labEachSite() {
        val std = LabResult.STANDARD_SET
        val state = LabState(
            finished = true, perSite = true, done = 54, total = 54,
            sites = listOf(
                io.github.halilkhrmn.dpimech.core.SiteBest("youtube", LabResult(LabStrategy("TLS record split", "-r 1+s", std), 6, 6, 210, confirmed = true)),
                io.github.halilkhrmn.dpimech.core.SiteBest("discord", LabResult(LabStrategy("Disorder multi", "-d1 -d3+s -s6+s", std), 4, 4, 180, confirmed = true)),
                io.github.halilkhrmn.dpimech.core.SiteBest("example.org", null),
            ),
        )
        shot("lab_each_site_tr") {
            LabScreen(
                state, emptyList(), listOf("youtube", "discord"), "Engelli siteler", {}, { _, _, _ -> }, {}, { _, _, _, _ -> }, null,
                initialDomains = listOf("example.org"),
                onStartEachSite = { _, _, _ -> },
            )
        }
    }

    /** Per-site results: the summary, then each site's group with all its results (#52). */
    @Test @Config(qualifiers = "+tr-w411dp-h2400dp-xxhdpi") fun labEachSiteGroups() {
        val std = LabResult.STANDARD_SET
        val bbd = "Topluluk listesi"
        fun r(name: String, args: String, ok: Int, ms: Int, confirmed: Boolean = false) =
            LabResult(LabStrategy(name, args, bbd, "github.com/romanvht/ByeByeDPI"), ok, 6, ms, confirmed = confirmed)
        val yt = listOf(
            r("#24", "-r5+s -s25+s -a1 -At,r,s,c -s50 -r5+s -s50+s -a1", 6, 160, true),
            r("#14", "-d1 -s1+s -s3+s -s6+s -s9+s -s12+s -s15+s -s20+s -s30+s -a1", 6, 160, true),
            r("#3", "-o1 -a1 -At,r,s,c -f-1 -a1", 5, 190),
        )
        val fb = listOf(r("#4", "-o1 -a1 -At,r,s,c -s1 -s5+s -a1", 6, 210, true))
        val state = LabState(
            finished = true, perSite = true, done = 120, total = 120,
            sites = listOf(
                io.github.halilkhrmn.dpimech.core.SiteBest("youtube", yt.first(), yt),
                io.github.halilkhrmn.dpimech.core.SiteBest("facebook", fb.first(), fb),
            ),
        )
        compose.setContent {
            DpimechTheme {
                LabScreen(
                    state, emptyList(), listOf("youtube", "facebook"), "YouTube + Facebook", {}, { _, _, _ -> }, {}, { _, _, _, _ -> }, null,
                    onStartEachSite = { _, _, _ -> },
                )
            }
        }
        compose.onAllNodesWithText("YouTube")[0].performClick()
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("${System.getProperty("roborazzi.output.dir", "build/screenshots")}/lab_each_site_groups_tr.png")
    }

    @Test @Config(qualifiers = "+tr-w411dp-h1700dp-xxhdpi") fun profileEditorPerSite() = shot("profile_editor_per_site_tr") {
        ProfileEditor(
            discord.copy(
                name = "Engelli siteler", packs = listOf("youtube", "discord"), extraDomains = listOf("example.org"),
                perSite = true, siteStrategies = mapOf("youtube" to StrategyEntry("TLS record split", "-r 1+s"), "discord" to StrategyEntry("Disorder multi", "-d1 -d3+s -s6+s")),
            ),
            emptyList(), {}, {}, {},
        )
    }

    @Test @Config(qualifiers = "+tr-w411dp-h2700dp-xxhdpi") fun settingsSources() = shot("settings_full_tr") {
        SettingsScreen(AppSettings(language = "tr"), {}, {}, {}, { emptyList() }, 1_790_000_000_000, {}, {}, PaddingValues())
    }

    /** The site list with one of the user's own sites (#52). */
    @Test @Config(qualifiers = "+tr") fun sitePickerOwn() {
        val forum = io.github.halilkhrmn.dpimech.core.OwnSite("own-1", "Forumum", listOf("forum.example.org", "cdn.example.org"))
        io.github.halilkhrmn.dpimech.data.OwnSites.save(forum)
        try {
            shot("site_picker_own_tr") { SitePickerSheet(listOf("youtube", "own-1"), {}, {}) }
        } finally {
            io.github.halilkhrmn.dpimech.data.OwnSites.remove("own-1")
        }
    }

    /** Settings → DNS server, with the own DoH / DoT / plain choices (#40, #52). */
    @Test @Config(qualifiers = "+tr") fun dnsChoices() = shot("dns_choices_tr") {
        ChoiceDialog(
            title = androidx.compose.ui.res.stringResource(io.github.halilkhrmn.dpimech.R.string.settings_dns),
            options = AppSettings.DNS_SERVERS.map { it.address to dnsLabel(it.address) } + listOf(
                OWN_DOH to androidx.compose.ui.res.stringResource(io.github.halilkhrmn.dpimech.R.string.dns_custom),
                OWN_DOT to androidx.compose.ui.res.stringResource(io.github.halilkhrmn.dpimech.R.string.dns_dot),
                OWN_PLAIN to androidx.compose.ui.res.stringResource(io.github.halilkhrmn.dpimech.R.string.dns_plain),
            ),
            selected = OWN_DOT,
            onPick = {},
            onDismiss = {},
        )
    }

    /** Earlier runs of the profile under the Lab (issue #52); a tall screen to see them. */
    @Test @Config(qualifiers = "+tr-w411dp-h1500dp-xxhdpi") fun labHistory() {
        val std = LabResult.STANDARD_SET
        val tls = LabResult(LabStrategy("TLS record split", "-r 1+s", std), 6, 6, 210, confirmed = true)
        val disorder = LabResult(LabStrategy("Disorder multi", "-d1 -d3+s -s6+s", std), 5, 6, 180)
        val history = listOf(
            io.github.halilkhrmn.dpimech.core.LabRun(1_795_000_000_000, "AS9121", listOf("youtube"), results = listOf(tls, disorder)),
            io.github.halilkhrmn.dpimech.core.LabRun(1_794_600_000_000, "mobile:28601", listOf("youtube"), results = listOf(disorder)),
            io.github.halilkhrmn.dpimech.core.LabRun(1_794_000_000_000, null, listOf("youtube")),
        )
        shot("lab_history_tr") {
            LabScreen(LabState(), emptyList(), listOf("youtube"), "YouTube", {}, { _, _, _ -> }, {}, { _, _, _, _ -> }, null, history = history)
        }
    }
}
