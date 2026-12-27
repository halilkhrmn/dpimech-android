package io.github.halilkhrmn.dpimech.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.halilkhrmn.dpimech.DpimechApp
import io.github.halilkhrmn.dpimech.R
import io.github.halilkhrmn.dpimech.core.AppMode
import io.github.halilkhrmn.dpimech.core.CountryPreset
import io.github.halilkhrmn.dpimech.core.DomainPack
import io.github.halilkhrmn.dpimech.core.LabResult
import io.github.halilkhrmn.dpimech.core.ProblemReport
import io.github.halilkhrmn.dpimech.core.Profile
import io.github.halilkhrmn.dpimech.core.StrategyEntry
import io.github.halilkhrmn.dpimech.engine.VpnPermission
import io.github.halilkhrmn.dpimech.engine.BypassVpnService
import io.github.halilkhrmn.dpimech.engine.EngineLog
import io.github.halilkhrmn.dpimech.engine.EngineState
import io.github.halilkhrmn.dpimech.engine.EngineStats
import io.github.halilkhrmn.dpimech.engine.NetworkIdentity
import java.util.UUID

private enum class Tab(val label: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, Icons.Default.Home),
    TEST(R.string.tab_test, Icons.Default.Science),
    SETTINGS(R.string.tab_settings, Icons.Default.Settings),
    ABOUT(R.string.tab_about, Icons.Default.Info),
}

class MainActivity : AppCompatActivity() {
    private var pending: Profile? = null
    /** App to open once a shortcut's profile runs (after the VPN permission was granted). */
    private var openAfterStart: String? = null
    private val app get() = application as DpimechApp
    /** Screen asked for by a notification or a launcher shortcut (Test, Logs). */
    private val requestedScreen = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    private val vpnPermission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val p = pending
        pending = null
        VpnPermission.remember(this, result.resultCode == RESULT_OK)
        if (result.resultCode == RESULT_OK && p != null) {
            app.startBypass(this, p)
            openAfterStart?.let { pkg -> packageManager.getLaunchIntentForPackage(pkg)?.let { runCatching { startActivity(it) } } }
        }
        openAfterStart = null
    }

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleShortcut(intent)
        setContent {
            val themeSettings by app.settings.settings.collectAsStateWithLifecycle()
            DpimechTheme(dynamicColor = themeSettings.dynamicColor) {
                val saved by app.profiles.saved.collectAsStateWithLifecycle()
                val engine by EngineState.flow.collectAsStateWithLifecycle()
                val strategies by app.strategies.options.collectAsStateWithLifecycle()
                val lab by app.lab.flow.collectAsStateWithLifecycle()
                val settings by app.settings.settings.collectAsStateWithLifecycle()
                var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
                // null: no editor; "": a new profile; otherwise the id being edited.
                var editing by rememberSaveable { mutableStateOf<String?>(null) }
                var wizard by rememberSaveable { mutableStateOf(!settings.wizardDone && saved.profiles.isEmpty()) }
                var logs by rememberSaveable { mutableStateOf(false) }
                // The lists' places are kept here, above the screens: Logs, the editor or the wizard
                // replace the tabs, and each tab would otherwise start at the top again (#52).
                val lists = Lists(
                    home = androidx.compose.foundation.lazy.rememberLazyListState(),
                    lab = androidx.compose.foundation.lazy.rememberLazyListState(),
                    settings = androidx.compose.foundation.rememberScrollState(),
                )
                var blocked by rememberSaveable { mutableStateOf(false) }
                var report by remember { mutableStateOf<ProblemReport?>(null) }
                val logLines by EngineLog.flow.collectAsStateWithLifecycle()
                val network by NetworkIdentity.flow.collectAsStateWithLifecycle()
                val stats by EngineStats.flow.collectAsStateWithLifecycle()
                val openReport = { report = buildReport() }
                val screen by requestedScreen.collectAsStateWithLifecycle()
                androidx.compose.runtime.LaunchedEffect(screen) {
                    when (screen) {
                        SCREEN_TEST -> { editing = null; logs = false; tab = Tab.TEST }
                        SCREEN_LOGS -> { editing = null; logs = true }
                    }
                    requestedScreen.value = null
                }

                BackHandler(enabled = editing != null || logs || blocked || tab != Tab.HOME) {
                    when {
                        editing != null -> editing = null
                        logs -> logs = false
                        blocked -> blocked = false
                        else -> tab = Tab.HOME
                    }
                }
                report?.let { ReportDialog(it, onDismiss = { report = null }) }

                val edit = editing
                when {
                    wizard -> WizardScreen(
                        lab = lab,
                        country = network?.country ?: lab.isp?.country ?: simCountry(),
                        onDetectIsp = app.lab::detectIsp,
                        onTest = { packs, domains, community ->
                            app.lab.start(
                                DomainPack.ALL.filter { it.id in packs },
                                domains,
                                strategies.filter { community || it.source == LabResult.STANDARD_SET },
                            )
                        },
                        onCancelTest = app.lab::cancel,
                        onDone = { choice ->
                            app.settings.update { it.copy(wizardDone = true) }
                            wizard = false
                            tab = Tab.HOME
                            val p = profileFromWizard(choice, network?.country ?: lab.isp?.country, network?.networkKey ?: lab.isp?.networkKey)
                            app.profiles.save(p)
                            app.profiles.select(p.id)
                            when {
                                p.appMode == AppMode.ONLY_SELECTED && p.apps.isEmpty() -> editing = p.id
                                choice.turnOn -> turnOn(p)
                            }
                        },
                        onSkip = {
                            app.settings.update { it.copy(wizardDone = true) }
                            wizard = false
                        },
                    )
                    blocked -> {
                        val running = (engine as? EngineState.Running)?.profileId?.let { id -> saved.profiles.find { it.id == id } }
                        BlockedScreen(
                            profileName = running?.name,
                            onAllow = { name ->
                                val current = running?.let { r -> app.profiles.saved.value.profiles.find { it.id == r.id } } ?: return@BlockedScreen
                                val updated = current.copy(adAllow = (current.adAllow + name).distinct())
                                app.profiles.save(updated)
                                EngineLog.add("ad blocking: $name allowed in \"${updated.name}\"")
                                // Restart with the new allowlist (answers are cached for 60 s at most).
                                turnOn(updated)
                            },
                            onBack = { blocked = false },
                        )
                    }
                    logs -> LogsScreen(logLines, onClear = EngineLog::clear, onReport = openReport, onBack = { logs = false })
                    edit != null -> ProfileEditor(
                        initial = saved.profiles.find { it.id == edit },
                        strategies = strategies,
                        onSave = { p ->
                            app.profiles.save(p)
                            app.profiles.select(p.id)
                            editing = null
                            // Changes to the running profile apply at once.
                            if ((engine as? EngineState.Running)?.profileId == p.id) turnOn(p)
                        },
                        onDelete = {
                            app.profiles.remove(it)
                            app.lab.keepHistoryOf(app.profiles.saved.value.profiles.map { p -> p.id }.toSet())
                            editing = null
                        },
                        onBack = { editing = null },
                    )
                    else -> Scaffold(
                        bottomBar = {
                            NavigationBar {
                                Tab.entries.forEach { t ->
                                    NavigationBarItem(
                                        selected = tab == t,
                                        onClick = { tab = t },
                                        icon = { Icon(t.icon, null) },
                                        label = { Text(stringResource(t.label)) },
                                    )
                                }
                            }
                        },
                    ) { padding ->
                        Content(
                            tab, padding, onEdit = { editing = it }, onWizard = { wizard = true }, onLogs = { logs = true },
                            onReport = openReport, onBlocked = { blocked = true }, lists = lists,
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun Content(
        tab: Tab,
        padding: PaddingValues,
        onEdit: (String) -> Unit,
        onWizard: () -> Unit,
        onLogs: () -> Unit,
        onReport: () -> Unit,
        onBlocked: () -> Unit,
        lists: Lists,
    ) {
        val labHistory by app.lab.history.collectAsStateWithLifecycle()
        val saved by app.profiles.saved.collectAsStateWithLifecycle()
        val engine by EngineState.flow.collectAsStateWithLifecycle()
        val strategies by app.strategies.options.collectAsStateWithLifecycle()
        val lab by app.lab.flow.collectAsStateWithLifecycle()
        val settings by app.settings.settings.collectAsStateWithLifecycle()
        val network by NetworkIdentity.flow.collectAsStateWithLifecycle()
        val stats by EngineStats.flow.collectAsStateWithLifecycle()
        val quick by app.lab.quick.collectAsStateWithLifecycle()
        val lastUpdated by app.strategies.lastUpdated.collectAsStateWithLifecycle()
        when (tab) {
            Tab.HOME -> HomeScreen(
                saved = saved,
                engine = engine,
                onSelect = { id ->
                    app.profiles.select(id)
                    // Switching profiles while on moves the bypass to the new one.
                    if (engine.isActive()) saved.profiles.find { it.id == id }?.let(::turnOn)
                },
                onToggle = { p -> if (engine.isActive()) BypassVpnService.stop(this) else turnOn(p) },
                onEdit = onEdit,
                onNew = { onEdit("") },
                onWizard = onWizard,
                bottomPadding = padding,
                network = network,
                autoStrategy = settings.autoStrategy,
                stats = stats,
                encryptedDns = settings.encryptedDns,
                providerLookup = settings.providerLookup && settings.autoStrategy && settings.wizardDone,
                blockQuic = settings.blockQuic,
                onPing = { BypassVpnService.ping(this) },
                onBlocked = onBlocked,
                listState = lists.home,
            )
            Tab.TEST -> LabScreen(
                state = lab,
                options = strategies,
                initialPacks = saved.selected?.packs.orEmpty(),
                initialDomains = saved.selected?.extraDomains.orEmpty(),
                providerLookup = settings.providerLookup,
                targetProfile = saved.selected?.name,
                onDetectIsp = app.lab::detectIsp,
                onStart = { packs, domains, chosen -> app.lab.start(packs, domains, chosen, saved.selected?.id) },
                history = labHistory.of(saved.selected?.id),
                onUseFromRun = { result, run ->
                    // The run's own sites, and the network it was tested on for the per-network memory.
                    useLabResult(result, run.packs, run.domains, false, run.network ?: network?.networkKey, onEdit)
                },
                listState = lists.lab,
                onStartEachSite = { packs, domains, chosen -> app.lab.start(packs, domains, chosen, saved.selected?.id, perSite = true) },
                onUseSites = { sites, packs, domains -> useSiteResults(sites, packs, domains, onEdit) },
                onUseSite = { site, result, packs, domains -> useOneSite(site, result, packs, domains, onEdit) },
                onCancel = app.lab::cancel,
                onUse = { result, packs, domains, start -> useLabResult(result, packs, domains, start, network?.networkKey ?: lab.isp?.networkKey, onEdit) },
                onBack = null,
                bottomPadding = padding,
                quick = quick,
                onQuickCheck = { input ->
                    val p = saved.selected
                    val strategy = p?.strategyFor(network?.networkKeys.orEmpty()) ?: strategies.firstOrNull()?.entry
                    if (strategy != null) app.lab.quickCheck(input, strategy, p?.id)
                },
            )
            Tab.SETTINGS -> SettingsScreen(
                settings = settings,
                onLanguage = { tag ->
                    app.settings.update { it.copy(language = tag) }
                    AppCompatDelegate.setApplicationLocales(
                        if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag),
                    )
                },
                onChange = { change ->
                    val before = app.settings.settings.value
                    app.settings.update(change)
                    val after = app.settings.settings.value
                    // DNS and the automatic strategy are read at start: apply them to a running bypass.
                    val engineSettingChanged = before.dns != after.dns || before.autoStrategy != after.autoStrategy
                    if (engineSettingChanged && engine is EngineState.Running) saved.selected?.let(::turnOn)
                },
                onWizard = onWizard,
                onExport = { uri -> exportProfiles(uri) },
                onImport = { uri -> importProfiles(uri) },
                onRefreshStrategies = { app.refreshLists() },
                lastUpdated = lastUpdated,
                onLogs = onLogs,
                onReport = onReport,
                bottomPadding = padding,
                scroll = lists.settings,
            )
            Tab.ABOUT -> AboutScreen(
                versionName = versionName(),
                onReport = onReport,
                onLogs = onLogs,
                bottomPadding = padding,
            )
        }
    }

    private fun useLabResult(result: LabResult, packs: List<String>, domains: List<String>, start: Boolean, networkKey: String?, onEdit: (String) -> Unit) {
        val s = result.strategy!!
        val entry = StrategyEntry(s.name, s.args)
        val current = app.profiles.saved.value.selected
        if (current != null) {
            // Sites typed in the Lab join the profile, so it covers what was tested.
            val updated = current.withStrategy(entry, networkKey)
                .copy(extraDomains = (current.extraDomains + domains).distinct())
            app.profiles.save(updated)
            // A start on a running service replaces its engine, so no stop first.
            if (start || EngineState.flow.value is EngineState.Running) turnOn(updated)
            return
        }
        // No profile yet: make one from the tested sites.
        val installed = InstalledApps.packageNames(packageManager)
        val chosen = DomainPack.ALL.filter { it.id in packs }
        val p = Profile(
            id = UUID.randomUUID().toString(),
            name = profileName(chosen, domains),
            packs = chosen.map { it.id },
            extraDomains = domains,
            strategy = entry,
            perNetwork = networkKey?.let { mapOf(it to entry) }.orEmpty(),
            apps = chosen.flatMap { it.packages }.filter { it in installed },
        )
        app.profiles.save(p)
        app.profiles.select(p.id)
        if (start && p.apps.isNotEmpty()) turnOn(p) else onEdit(p.id)
    }

    /**
     * "Each site separately" (#52): every site's best strategy goes into the profile, which then
     * uses several strategies. A site without a working strategy uses the profile's own. With no
     * profile yet, a new one is made from the tested sites.
     */
    private fun useSiteResults(sites: List<io.github.halilkhrmn.dpimech.core.SiteBest>, packs: List<String>, domains: List<String>, onEdit: (String) -> Unit) {
        val found = sites.mapNotNull { s -> s.best?.strategy?.let { s.site to StrategyEntry(it.name, it.args) } }.toMap()
        if (found.isEmpty()) return
        // The profile's own strategy (for the sites without one and all other connections) becomes
        // the best of the tested ones, not an old untested one (#52).
        val main = sites.mapNotNull { it.best }.maxOrNull()?.strategy?.let { StrategyEntry(it.name, it.args) } ?: found.values.first()
        val current = app.profiles.saved.value.selected
        val updated = if (current != null) {
            // The tested sites join the profile, so each one is covered by its strategy.
            current.copy(
                strategy = main,
                packs = (current.packs + packs).distinct(),
                extraDomains = (current.extraDomains + domains).distinct(),
                perSite = true,
                siteStrategies = current.siteStrategies + found,
            )
        } else {
            val installed = InstalledApps.packageNames(packageManager)
            val chosen = DomainPack.ALL.filter { it.id in packs }
            Profile(
                id = UUID.randomUUID().toString(),
                name = profileName(chosen, domains),
                packs = chosen.map { it.id },
                extraDomains = domains,
                strategy = main,
                apps = chosen.flatMap { it.packages }.filter { it in installed },
                perSite = true,
                siteStrategies = found,
            )
        }
        app.profiles.save(updated)
        app.profiles.select(updated.id)
        EngineLog.add("strategies per site saved in \"${updated.name}\": ${found.entries.joinToString { "${it.key} = ${it.value.name}" }}")
        when {
            current == null -> onEdit(updated.id)
            EngineState.flow.value is EngineState.Running -> turnOn(updated)
        }
    }

    /**
     * "Use for <site>" (#52): only that site's strategy changes; the profile's own strategy and the
     * other sites stay. With no profile yet, a new one is made as for all sites.
     */
    private fun useOneSite(site: String, result: LabResult, packs: List<String>, domains: List<String>, onEdit: (String) -> Unit) {
        val s = result.strategy ?: return
        val entry = StrategyEntry(s.name, s.args)
        val current = app.profiles.saved.value.selected
            ?: return useSiteResults(listOf(io.github.halilkhrmn.dpimech.core.SiteBest(site, result)), packs, domains, onEdit)
        val updated = current.copy(
            packs = (current.packs + packs.filter { it == site }).distinct(),
            extraDomains = (current.extraDomains + domains.filter { it == site }).distinct(),
            perSite = true,
            siteStrategies = current.siteStrategies + (site to entry),
        )
        app.profiles.save(updated)
        EngineLog.add("strategy for $site in \"${updated.name}\": ${entry.name}")
        if (EngineState.flow.value is EngineState.Running) turnOn(updated)
    }

    private fun profileFromWizard(choice: WizardChoice, country: String?, networkKey: String?): Profile {
        val entry = choice.best?.strategy?.let { StrategyEntry(it.name, it.args) }
            ?: app.strategies.options.value.first().entry
        val id = UUID.randomUUID().toString()
        val base = if (choice.wholePhone) {
            CountryPreset(country.orEmpty(), choice.packs).profile(id, getString(R.string.wizard_profile_whole_phone), entry)
                .copy(extraDomains = choice.domains)
        } else {
            val installed = InstalledApps.packageNames(packageManager)
            val chosen = DomainPack.ALL.filter { it.id in choice.packs }
            Profile(
                id = id,
                name = profileName(chosen, choice.domains),
                packs = choice.packs,
                extraDomains = choice.domains,
                strategy = entry,
                apps = chosen.flatMap { it.packages }.filter { it in installed },
                // The sites pick the strategy; it then works for all of the apps' connections.
                domainFilter = false,
            )
        }
        return if (choice.best != null) base.withStrategy(entry, networkKey) else base
    }

    /** "Discord + YouTube", or the typed sites when no pack was chosen. */
    private fun profileName(packs: List<DomainPack>, domains: List<String>): String {
        val language = resources.configuration.locales[0].language
        return (packs.map { it.displayName(language) }.ifEmpty { domains.take(2) }).joinToString(" + ")
    }

    /** The SIM's country when nothing better is known (no permission needed). */
    private fun simCountry(): String? = runCatching {
        getSystemService(android.telephony.TelephonyManager::class.java)?.simCountryIso?.uppercase()?.ifEmpty { null }
    }.getOrNull()

    override fun onStart() {
        super.onStart()
        // A process started in the background may not have had network access for it.
        NetworkIdentity.lookupIfMissing()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcut(intent)
    }

    /** A shortcut needed the VPN permission: ask for it here, then turn on (and open the app). */
    private fun handleShortcut(intent: Intent?) {
        intent?.getStringExtra(EXTRA_SCREEN)?.let {
            intent.removeExtra(EXTRA_SCREEN)
            requestedScreen.value = it
        }
        val id = intent?.getStringExtra(EXTRA_START_PROFILE) ?: return
        intent.removeExtra(EXTRA_START_PROFILE)
        val p = app.profiles.saved.value.profiles.find { it.id == id } ?: return
        app.profiles.select(p.id)
        openAfterStart = intent.getStringExtra(EXTRA_OPEN_APP)
        turnOn(p)
    }

    /** Writes all profiles to the file the user picked. */
    private fun exportProfiles(uri: android.net.Uri): Boolean = runCatching {
        val text = io.github.halilkhrmn.dpimech.core.ProfileBackup.of(app.profiles.saved.value).encode()
        contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) }
        EngineLog.add("profiles backed up (${app.profiles.saved.value.profiles.size})")
    }.isSuccess

    /** Reads a backup and adds its profiles; the number added, or why it failed. */
    private fun importProfiles(uri: android.net.Uri): Result<Int> = runCatching {
        val text = contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
        val backup = io.github.halilkhrmn.dpimech.core.ProfileBackup.decode(text).getOrThrow()
        backup.profiles.forEach(app.profiles::save)
        EngineLog.add("profiles restored (${backup.profiles.size})")
        backup.profiles.size
    }

    private fun versionName() = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull().orEmpty()

    private fun buildReport(): ProblemReport {
        val engine = EngineState.flow.value
        val state = when (engine) {
            is EngineState.Running -> "on (${engine.profileName}, ${engine.strategyName})"
            is EngineState.Starting -> "starting"
            is EngineState.Failed -> "failed: ${engine.message}"
            EngineState.Stopped -> "off"
        }
        return ProblemReport.build(
            appVersion = versionName(),
            device = "${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            settings = app.settings.settings.value,
            profiles = app.profiles.saved.value,
            engineState = state,
            isp = NetworkIdentity.flow.value?.isp ?: app.lab.flow.value.isp,
            log = EngineLog.history(300),
        )
    }

    companion object {
        const val EXTRA_START_PROFILE = "start_profile"
        const val EXTRA_OPEN_APP = "open_app"
        const val EXTRA_SCREEN = "screen"
        const val SCREEN_TEST = "test"
        const val SCREEN_LOGS = "logs"
    }

    private fun turnOn(profile: Profile) {
        EngineLog.add("turning on profile \"${profile.name}\" (${profile.strategy.name})")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        // A proxy profile opens no VPN: no permission to ask (and no other VPN app stopped).
        val ask = if (profile.proxy) null else VpnPermission.ask(this, "turning on")
        if (ask == null) {
            app.startBypass(this, profile)
        } else {
            pending = profile
            vpnPermission.launch(ask)
        }
    }
}

fun EngineState.isActive() = this is EngineState.Running || this is EngineState.Starting

/** Scroll positions of the tabs, kept while other screens are shown. */
class Lists(
    val home: androidx.compose.foundation.lazy.LazyListState,
    val lab: androidx.compose.foundation.lazy.LazyListState,
    val settings: androidx.compose.foundation.ScrollState,
)
