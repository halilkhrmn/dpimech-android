package io.github.halilkhrmn.dpimech.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.halilkhrmn.dpimech.R
import io.github.halilkhrmn.dpimech.core.AppSettings
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onLanguage: (String) -> Unit,
    onChange: ((AppSettings) -> AppSettings) -> Unit,
    onWizard: () -> Unit,
    onRefreshStrategies: suspend () -> List<String>,
    lastUpdated: Long?,
    onLogs: () -> Unit,
    onReport: () -> Unit,
    bottomPadding: PaddingValues,
    onExport: (android.net.Uri) -> Boolean = { false },
    onImport: (android.net.Uri) -> Result<Int> = { Result.failure(UnsupportedOperationException()) },
    /** Kept by the caller, so the place in the list survives a visit to Logs (issue #52). */
    scroll: androidx.compose.foundation.ScrollState = rememberScrollState(),
) {
    val context = LocalContext.current
    var pickLanguage by remember { mutableStateOf(false) }
    var pickDns by remember { mutableStateOf(false) }
    var typeDoh by remember { mutableStateOf(false) }
    var typeDot by remember { mutableStateOf(false) }
    var typePlain by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val backupScope = androidx.compose.runtime.rememberCoroutineScope()
    val resources = androidx.compose.ui.platform.LocalResources.current
    val exported = stringResource(R.string.backup_done)
    val exportFailed = stringResource(R.string.backup_failed)
    val importFailed = stringResource(R.string.restore_failed)
    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let { backupScope.launch { snackbar.showSnackbar(if (onExport(it)) exported else exportFailed) } } }
    val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let {
            val r = onImport(it)
            backupScope.launch {
                snackbar.showSnackbar(r.fold({ n -> resources.getQuantityString(R.plurals.restore_done, n, n) }, { e -> importFailed + "\n" + (e.message ?: "") }))
            }
        }
    }
    var refreshing by remember { mutableStateOf(false) }
    // Re-read when coming back from Android's battery screen.
    var ignoringBattery by remember { mutableStateOf(isIgnoringBattery(context)) }
    LifecycleResumeEffect(Unit) {
        ignoringBattery = isIgnoringBattery(context)
        onPauseOrDispose { }
    }
    val scope = rememberCoroutineScope()
    val updated = stringResource(R.string.strategies_updated)
    val failed = stringResource(R.string.strategies_update_failed)
    val fileUnreadable = stringResource(R.string.community_file_unreadable)
    fun refreshNow() {
        if (refreshing) return
        refreshing = true
        scope.launch {
            val errors = onRefreshStrategies()
            refreshing = false
            val shown = errors.map { if (io.github.halilkhrmn.dpimech.data.StrategyRepository.FILE_UNREADABLE in it) fileUnreadable else it }
            snackbar.showSnackbar(if (shown.isEmpty()) updated else failed + "\n" + shown.joinToString("\n"))
        }
    }
    var pickSource by remember { mutableStateOf(false) }
    var typeSource by remember { mutableStateOf(false) }
    // A list file on the phone: kept readable, so "Update" reads it again (#52).
    val sourceFileLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            onChange { s -> s.copy(communitySource = it.toString()) }
            refreshNow()
        }
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(R.string.tab_settings)) }) },
        // The tabs' bottom bar is outside this Scaffold: keep the message above it (#52).
        snackbarHost = { SnackbarHost(snackbar, Modifier.padding(bottom = bottomPadding.calculateBottomPadding())) },
    ) { padding ->
        Column(
            Modifier.padding(top = padding.calculateTopPadding(), bottom = bottomPadding.calculateBottomPadding())
                .verticalScroll(scroll),
        ) {
            Section(stringResource(R.string.settings_section_look))
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_language)) },
                supportingContent = { Text(languageName(settings.language)) },
                modifier = Modifier.clickable { pickLanguage = true },
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_dynamic_color)) },
                    supportingContent = { Text(stringResource(R.string.settings_dynamic_color_hint)) },
                    trailingContent = { Switch(settings.dynamicColor, { on -> onChange { it.copy(dynamicColor = on) } }) },
                    modifier = Modifier.clickable { onChange { it.copy(dynamicColor = !it.dynamicColor) } },
                )
            }
            Section(stringResource(R.string.settings_section_bypass))
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_auto)) },
                supportingContent = { Text(stringResource(R.string.settings_auto_hint)) },
                trailingContent = { Switch(settings.autoStrategy, { on -> onChange { it.copy(autoStrategy = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(autoStrategy = !it.autoStrategy) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_dns)) },
                supportingContent = {
                    Text(dnsLabel(settings.dns) + "\n" + stringResource(R.string.settings_dns_hint))
                },
                modifier = Modifier.clickable { pickDns = true },
            )
            // The network's own DNS is not encrypted by DPIMech (Android's Private DNS may be); the
            // user's own DoH server always is. Either way the switch does not apply.
            val systemDns = settings.dns == AppSettings.SYSTEM_DNS
            val ownDoh = AppSettings.isCustomDoh(settings.dns)
            val ownDot = AppSettings.isCustomDot(settings.dns)
            val ownPlain = AppSettings.isCustomPlain(settings.dns)
            val fixed = systemDns || ownDoh || ownDot || ownPlain
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_doh)) },
                supportingContent = {
                    Text(
                        stringResource(
                            when {
                                systemDns -> R.string.settings_doh_system
                                ownDoh -> R.string.settings_doh_custom
                                ownDot -> R.string.settings_doh_dot
                                ownPlain -> R.string.settings_doh_plain
                                else -> R.string.settings_doh_hint
                            },
                        ),
                    )
                },
                trailingContent = {
                    Switch(ownDoh || ownDot || (settings.encryptedDns && !systemDns && !ownPlain), { on -> onChange { it.copy(encryptedDns = on) } }, enabled = !fixed)
                },
                modifier = Modifier.clickable(enabled = !fixed) { onChange { it.copy(encryptedDns = !it.encryptedDns) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_quic)) },
                supportingContent = { Text(stringResource(R.string.settings_quic_hint)) },
                trailingContent = { Switch(settings.blockQuic, { on -> onChange { it.copy(blockQuic = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(blockQuic = !it.blockQuic) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_provider_lookup)) },
                supportingContent = { Text(stringResource(R.string.settings_provider_lookup_hint)) },
                trailingContent = { Switch(settings.providerLookup, { on -> onChange { it.copy(providerLookup = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(providerLookup = !it.providerLookup) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_auto_update)) },
                supportingContent = { Text(stringResource(R.string.settings_auto_update_hint)) },
                trailingContent = { Switch(settings.autoUpdateLists, { on -> onChange { it.copy(autoUpdateLists = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(autoUpdateLists = !it.autoUpdateLists) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_community_source)) },
                supportingContent = { Text(communitySourceLabel(settings.communitySource) + "\n" + stringResource(R.string.settings_community_source_hint)) },
                modifier = Modifier.clickable { pickSource = true },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.strategies_update)) },
                supportingContent = {
                    Text(
                        stringResource(R.string.settings_update_hint) + "\n" +
                            (lastUpdated?.let { stringResource(R.string.settings_last_update, formatTime(it, LocalConfiguration.current.locales[0])) }
                                ?: stringResource(R.string.settings_never_updated)),
                    )
                },
                trailingContent = { if (refreshing) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) },
                modifier = Modifier.clickable(enabled = !refreshing) { refreshNow() },
            )
            Section(stringResource(R.string.settings_section_notifications))
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_notify_strategy)) },
                trailingContent = { Switch(settings.notifyStrategy, { on -> onChange { it.copy(notifyStrategy = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(notifyStrategy = !it.notifyStrategy) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_notify_errors)) },
                trailingContent = { Switch(settings.notifyErrors, { on -> onChange { it.copy(notifyErrors = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(notifyErrors = !it.notifyErrors) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_notifications)) },
                supportingContent = { Text(stringResource(R.string.settings_notifications_hint)) },
                modifier = Modifier.clickable {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                        )
                    }
                },
            )
            Section(stringResource(R.string.settings_section_help))
            ListItem(
                headlineContent = { Text(stringResource(R.string.logs_title)) },
                supportingContent = { Text(stringResource(R.string.logs_hint)) },
                modifier = Modifier.clickable(onClick = onLogs),
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.report_title)) },
                supportingContent = { Text(stringResource(R.string.report_hint)) },
                modifier = Modifier.clickable(onClick = onReport),
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_wizard)) },
                supportingContent = { Text(stringResource(R.string.settings_wizard_hint)) },
                modifier = Modifier.clickable(onClick = onWizard),
            )
            Section(stringResource(R.string.settings_section_backup))
            ListItem(
                headlineContent = { Text(stringResource(R.string.backup)) },
                supportingContent = { Text(stringResource(R.string.backup_hint)) },
                modifier = Modifier.clickable { exportLauncher.launch("dpimech-profiles.json") },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.restore)) },
                supportingContent = { Text(stringResource(R.string.restore_hint)) },
                modifier = Modifier.clickable { importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
            )
            Section(stringResource(R.string.settings_section_system))
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_start_on_boot)) },
                supportingContent = { Text(stringResource(R.string.settings_start_on_boot_hint)) },
                trailingContent = { Switch(settings.startOnBoot, { on -> onChange { it.copy(startOnBoot = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(startOnBoot = !it.startOnBoot) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_automation)) },
                supportingContent = { Text(stringResource(R.string.settings_automation_hint, "io.github.halilkhrmn.dpimech.action.START / STOP / TOGGLE")) },
                trailingContent = { Switch(settings.allowAutomation, { on -> onChange { it.copy(allowAutomation = on) } }) },
                modifier = Modifier.clickable { onChange { it.copy(allowAutomation = !it.allowAutomation) } },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_always_on)) },
                supportingContent = { Text(stringResource(R.string.settings_always_on_hint)) },
                modifier = Modifier.clickable {
                    runCatching { context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) }
                },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_battery)) },
                supportingContent = {
                    Text(
                        stringResource(R.string.settings_battery_hint) + "\n" +
                            stringResource(if (ignoringBattery) R.string.settings_battery_ok else R.string.settings_battery_limited),
                    )
                },
                modifier = Modifier.clickable {
                    val intent = if (ignoringBattery) {
                        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    } else {
                        @SuppressLint("BatteryLife") // a VPN-style service the user turned on; the user confirms
                        val ask = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:${context.packageName}".toUri())
                        ask
                    }
                    // Some phones lack the direct dialog: fall back to the list of apps.
                    runCatching { context.startActivity(intent) }.onFailure {
                        runCatching { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                    }
                },
            )
        }
    }

    if (pickLanguage) {
        ChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = AppSettings.LANGUAGES.map { it to languageName(it) },
            selected = settings.language,
            onPick = { pickLanguage = false; onLanguage(it) },
            onDismiss = { pickLanguage = false },
        )
    }
    if (pickDns) {
        ChoiceDialog(
            title = stringResource(R.string.settings_dns),
            options = AppSettings.DNS_SERVERS.map { it.address to dnsLabel(it.address) } +
                listOf(
                    OWN_DOH to stringResource(R.string.dns_custom),
                    OWN_DOT to stringResource(R.string.dns_dot),
                    OWN_PLAIN to stringResource(R.string.dns_plain),
                ),
            selected = when {
                AppSettings.isCustomDoh(settings.dns) -> OWN_DOH
                AppSettings.isCustomDot(settings.dns) -> OWN_DOT
                AppSettings.isCustomPlain(settings.dns) -> OWN_PLAIN
                else -> settings.dns
            },
            onPick = { dns ->
                pickDns = false
                when (dns) {
                    OWN_DOH -> typeDoh = true
                    OWN_DOT -> typeDot = true
                    OWN_PLAIN -> typePlain = true
                    else -> onChange { it.copy(dns = dns) }
                }
            },
            onDismiss = { pickDns = false },
        )
    }
    if (pickSource) {
        val current = settings.communitySource
        ChoiceDialog(
            title = stringResource(R.string.settings_community_source),
            options = listOf(
                io.github.halilkhrmn.dpimech.core.OnlineSource.BYEBYEDPI_ID to communitySourceLabel(io.github.halilkhrmn.dpimech.core.OnlineSource.BYEBYEDPI_ID),
                io.github.halilkhrmn.dpimech.core.OnlineSource.MANAGER_ID to communitySourceLabel(io.github.halilkhrmn.dpimech.core.OnlineSource.MANAGER_ID),
                SOURCE_OWN_URL to stringResource(R.string.community_source_custom),
                SOURCE_FILE to stringResource(R.string.community_source_file),
            ),
            selected = when {
                current.startsWith("https://") -> SOURCE_OWN_URL
                io.github.halilkhrmn.dpimech.core.OnlineSource.isFile(current) -> SOURCE_FILE
                else -> current
            },
            onPick = { choice ->
                pickSource = false
                when (choice) {
                    SOURCE_OWN_URL -> typeSource = true
                    SOURCE_FILE -> sourceFileLauncher.launch(arrayOf("text/*", "application/octet-stream"))
                    else -> if (choice != current) { onChange { it.copy(communitySource = choice) }; refreshNow() }
                }
            },
            onDismiss = { pickSource = false },
        )
    }
    if (typeSource) {
        AddressDialog(
            title = stringResource(R.string.community_custom_title),
            hint = stringResource(R.string.community_custom_hint),
            invalid = stringResource(R.string.community_custom_invalid),
            initial = settings.communitySource.takeIf { it.startsWith("https://") }.orEmpty(),
            check = { io.github.halilkhrmn.dpimech.core.OnlineSource.custom(it)?.url },
            onDone = { url -> typeSource = false; onChange { it.copy(communitySource = url) }; refreshNow() },
            onDismiss = { typeSource = false },
        )
    }
    if (typeDot) {
        AddressDialog(
            title = stringResource(R.string.dns_dot_title),
            hint = stringResource(R.string.dns_dot_hint),
            invalid = stringResource(R.string.dns_dot_invalid),
            initial = settings.dns.takeIf(AppSettings::isCustomDot)?.removePrefix(AppSettings.DOT_PREFIX).orEmpty(),
            prefix = "",
            check = AppSettings::customDot,
            onDone = { v -> typeDot = false; onChange { it.copy(dns = v) } },
            onDismiss = { typeDot = false },
        )
    }
    if (typePlain) {
        AddressDialog(
            title = stringResource(R.string.dns_plain_title),
            hint = stringResource(R.string.dns_plain_hint),
            invalid = stringResource(R.string.dns_plain_invalid),
            initial = settings.dns.takeIf(AppSettings::isCustomPlain).orEmpty(),
            prefix = "",
            keyboard = androidx.compose.ui.text.input.KeyboardType.Decimal,
            check = { t -> t.trim().takeIf { AppSettings.isValidDns(it) && it != "0.0.0.0" } },
            onDone = { v -> typePlain = false; onChange { it.copy(dns = v) } },
            onDismiss = { typePlain = false },
        )
    }
    if (typeDoh) {
        CustomDohDialog(
            initial = settings.dns.takeIf(AppSettings::isCustomDoh).orEmpty(),
            onDone = { url -> typeDoh = false; onChange { it.copy(dns = url) } },
            onDismiss = { typeDoh = false },
        )
    }
}

/** Choice keys of the community source dialog; the setting then holds the address or file. */
private const val SOURCE_OWN_URL = "own-url"
private const val SOURCE_FILE = "file"

/** "ByeByeDPI (github.com/…)", the own address, or "A file on the phone". */
@Composable
private fun communitySourceLabel(choice: String): String {
    val src = io.github.halilkhrmn.dpimech.core.OnlineSource.forChoice(choice)
    return when {
        src == null -> stringResource(R.string.community_source_file_label)
        choice.startsWith("https://") -> stringResource(R.string.community_source_custom_label, choice)
        choice == io.github.halilkhrmn.dpimech.core.OnlineSource.MANAGER_ID -> "ByeDPIManager (${src.origin})"
        else -> "ByeByeDPI (${src.origin})"
    }
}

/** An address typed by the user, checked as it is typed ([check] gives the cleaned address or null). */
@Composable
internal fun AddressDialog(
    title: String,
    hint: String,
    invalid: String,
    initial: String,
    check: (String) -> String?,
    onDone: (String) -> Unit,
    onDismiss: () -> Unit,
    /** Typed in for the user when the field is empty. */
    prefix: String = "https://",
    keyboard: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Uri,
) {
    var text by rememberSaveable { mutableStateOf(initial.ifEmpty { prefix }) }
    val value = check(text)
    val showError = value == null && text.length > prefix.length && text.isNotBlank()
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            androidx.compose.material3.OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                isError = showError,
                supportingText = { Text(if (showError) invalid else hint) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = keyboard,
                    autoCorrectEnabled = false,
                ),
            )
        },
        confirmButton = {
            androidx.compose.material3.TextButton(enabled = value != null, onClick = { value?.let(onDone) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** Choice keys for "your own DoH / DoT / plain server" in the DNS list; the setting then holds the address. */
internal const val OWN_DOH = "own-doh"
internal const val OWN_DOT = "own-dot"
internal const val OWN_PLAIN = "own-plain"

/** "Cloudflare (1.1.1.1)", the translated name of the network's own DNS, or the own DoH address. */
@Composable
internal fun dnsLabel(address: String): String = when {
    address == AppSettings.SYSTEM_DNS -> stringResource(R.string.dns_system)
    AppSettings.isCustomDoh(address) -> stringResource(R.string.dns_custom_label, address)
    AppSettings.isCustomDot(address) -> stringResource(R.string.dns_dot_label, address.removePrefix(AppSettings.DOT_PREFIX))
    AppSettings.isCustomPlain(address) -> stringResource(R.string.dns_plain_label, address)
    else -> (AppSettings.DNS_SERVERS.find { it.address == address }?.name ?: "") + " ($address)"
}

/** The address of the user's own DNS over HTTPS server (issue #40), checked as it is typed. */
@Composable
private fun CustomDohDialog(initial: String, onDone: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial.ifEmpty { "https://" }) }
    val url = AppSettings.customDoh(text)
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dns_custom_title)) },
        text = {
            androidx.compose.material3.OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                isError = url == null && text.length > "https://".length,
                supportingText = {
                    Text(stringResource(if (url == null && text.length > "https://".length) R.string.dns_custom_invalid else R.string.dns_custom_hint))
                },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri,
                    autoCorrectEnabled = false,
                ),
            )
        },
        confirmButton = {
            androidx.compose.material3.TextButton(enabled = url != null, onClick = { url?.let(onDone) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun isIgnoringBattery(context: android.content.Context) =
    context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)

/** In the app's language, which may differ from the phone's. */
internal fun formatTime(ms: Long, locale: java.util.Locale): String =
    java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT, locale).format(java.util.Date(ms))

@Composable
private fun Section(title: String) {
    HorizontalDivider(Modifier.padding(top = 8.dp))
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun languageName(tag: String) = when (tag) {
    "en" -> "English"
    "tr" -> "Türkçe"
    "ru" -> "Русский"
    "fa" -> "فارسی"
    "ar" -> "العربية"
    else -> stringResource(R.string.settings_language_system)
}

@Composable
fun <T> ChoiceDialog(title: String, options: List<Pair<T, String>>, selected: T, onPick: (T) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(Modifier.fillMaxWidth().clickable { onPick(value) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = value == selected, onClick = { onPick(value) })
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
