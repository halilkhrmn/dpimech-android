package io.github.halilkhrmn.dpimech.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.halilkhrmn.dpimech.R
import io.github.halilkhrmn.dpimech.core.DnsCheck
import io.github.halilkhrmn.dpimech.core.DomainPack
import io.github.halilkhrmn.dpimech.core.Hostlist
import io.github.halilkhrmn.dpimech.core.LabResult
import io.github.halilkhrmn.dpimech.core.LabRun
import io.github.halilkhrmn.dpimech.core.SiteBest
import io.github.halilkhrmn.dpimech.data.LabState
import io.github.halilkhrmn.dpimech.data.QuickState
import io.github.halilkhrmn.dpimech.data.StrategyOption

/** Strategy Lab: test strategies against the chosen sites and use the winner. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LabScreen(
    state: LabState,
    options: List<StrategyOption>,
    initialPacks: List<String>,
    targetProfile: String?,
    onDetectIsp: () -> Unit,
    onStart: (packs: List<DomainPack>, domains: List<String>, strategies: List<StrategyOption>) -> Unit,
    onCancel: () -> Unit,
    onUse: (result: LabResult, packs: List<String>, domains: List<String>, turnOn: Boolean) -> Unit,
    onBack: (() -> Unit)?,
    bottomPadding: PaddingValues = PaddingValues(),
    quick: QuickState = QuickState(),
    onQuickCheck: ((String) -> Unit)? = null,
    /** Sites typed in by hand (the profile's extra domains), tested with the chosen packs. */
    initialDomains: List<String> = emptyList(),
    /** Settings → "Look up the network provider"; off means the provider stays unknown. */
    providerLookup: Boolean = true,
    /** Earlier finished runs for [targetProfile], newest first (issue #52). */
    history: List<LabRun> = emptyList(),
    /** "Use" on a result of an earlier run. */
    onUseFromRun: (LabResult, LabRun) -> Unit = { _, _ -> },
    /** "Each site separately" (#52): null hides the switch. */
    onStartEachSite: ((packs: List<DomainPack>, domains: List<String>, strategies: List<StrategyOption>) -> Unit)? = null,
    /** "Use" on the per-site results: each site's strategy into the profile. */
    onUseSites: (sites: List<SiteBest>, packs: List<String>, domains: List<String>) -> Unit = { _, _, _ -> },
    /** "Use for <site>" on any result of one site (#52): only that site's strategy changes. */
    onUseSite: (site: String, result: LabResult, packs: List<String>, domains: List<String>) -> Unit = { _, _, _, _ -> },
    /** Kept by the caller, so the place in the list survives other screens. */
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
) {
    LaunchedEffect(Unit) { onDetectIsp() }
    // Packs are optional: sites typed in by hand can be tested alone.
    /** The earlier run opened in the history list, by its time. */
    var openRun by rememberSaveable { mutableStateOf<Long?>(null) }
    var eachSite by rememberSaveable { mutableStateOf(false) }
    /** The site group opened under per-site results, as "<run time or now>:<site>". */
    var openSite by rememberSaveable { mutableStateOf<String?>(null) }
    var packs by rememberSaveable {
        mutableStateOf(initialPacks.ifEmpty { if (initialDomains.isEmpty()) listOf("discord") else emptyList() })
    }
    var domains by rememberSaveable { mutableStateOf(initialDomains) }
    var domainInput by rememberSaveable { mutableStateOf("") }
    val allDomains = (domains + Hostlist.parseInput(domainInput)).distinct()
    var community by rememberSaveable { mutableStateOf(false) }
    val chosen = options.filter { community || it.source == LabResult.STANDARD_SET }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.lab_title)) },
                navigationIcon = {
                    onBack?.let { IconButton(onClick = it) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) } }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = maxOf(padding.calculateBottomPadding(), bottomPadding.calculateBottomPadding()) + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            onQuickCheck?.let { check -> item { QuickCheckCard(quick, check) } }
            item {
                Text(
                    state.isp?.let { stringResource(R.string.lab_isp, it.known?.name ?: it.provider) }
                        ?: stringResource(if (providerLookup) R.string.lab_isp_unknown else R.string.lab_isp_off),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                Text(stringResource(R.string.profile_sites), style = MaterialTheme.typography.titleMedium)
                SitePicker(packs, onChange = { packs = it }, enabled = !state.running)
                if (!state.running) {
                    DomainPills(
                        domains = domains,
                        input = domainInput,
                        onInput = { text ->
                            val (done, left) = Hostlist.splitTyped(text)
                            domains = (domains + done).distinct()
                            domainInput = left
                        },
                        onAdd = {
                            domains = allDomains
                            domainInput = ""
                        },
                        onRemove = { d -> domains = domains - d },
                    )
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.lab_community), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.lab_count, chosen.size), style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = community, enabled = !state.running, onCheckedChange = { community = it })
                }
            }
            val siteCount = packs.size + allDomains.size
            if (onStartEachSite != null && siteCount >= 2) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.lab_each_site), style = MaterialTheme.typography.bodyLarge)
                            Text(stringResource(R.string.lab_each_site_hint, siteCount), style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = eachSite, enabled = !state.running, onCheckedChange = { eachSite = it })
                    }
                }
            }
            item {
                if (state.running) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.cancel)) }
                    LinearProgressIndicator(
                        progress = { if (state.total == 0) 0f else state.done.toFloat() / state.total },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                    Text(
                        stringResource(R.string.lab_progress, state.done, state.total) +
                            (state.site?.let { "\n" + stringResource(R.string.lab_each_site_now, siteLabel(it)) } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Button(
                        enabled = (packs.isNotEmpty() || allDomains.isNotEmpty()) && chosen.isNotEmpty(),
                        onClick = {
                            domains = allDomains
                            domainInput = ""
                            val chosenPacks = DomainPack.ALL.filter { it.id in packs }
                            if (eachSite && siteCount >= 2 && onStartEachSite != null) onStartEachSite(chosenPacks, allDomains, chosen)
                            else onStart(chosenPacks, allDomains, chosen)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.lab_start)) }
                }
            }
            state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
            if (state.dns.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(stringResource(R.string.dns_title), style = MaterialTheme.typography.titleSmall)
                            state.dns.forEach { f ->
                                val via = if (f.via == "system") stringResource(R.string.dns_via_system) else f.via
                                Text(
                                    if (f.verdict == DnsCheck.Verdict.NOT_RESOLVED) stringResource(R.string.dns_not_resolved, f.name, via)
                                    else stringResource(R.string.dns_different, f.name, via, f.got.take(2).joinToString(", "), f.doh.take(2).joinToString(", ")),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(stringResource(R.string.dns_advice), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            state.baseline?.let { b ->
                item {
                    Text(
                        stringResource(R.string.lab_baseline, b.ok, b.total) +
                            if (b.failedDomains.isEmpty()) "\n" + stringResource(R.string.lab_baseline_all_open)
                            else "\n" + stringResource(R.string.lab_failed, b.failedDomains.joinToString(", ")),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (state.perSite && state.sites.isNotEmpty()) {
                item {
                    SitesCard(state.sites, targetProfile, enabled = state.finished, onUse = { onUseSites(state.sites, packs, domains) })
                }
                siteGroups(
                    sites = state.sites, scope = "now", open = openSite, onToggle = { openSite = it },
                    enabled = state.finished, onUse = { s, r -> onUseSite(s.site, r, packs, domains) },
                )
            }
            if (state.finished && !state.perSite) {
                item {
                    val best = LabResult.best(state.results)
                    Text(
                        when {
                            best == null -> stringResource(R.string.lab_none_worked)
                            best.confirmed -> stringResource(R.string.lab_best_confirmed, best.strategy!!.name)
                            else -> stringResource(R.string.lab_best_unconfirmed, best.strategy!!.name)
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (best != null) {
                        Button(onClick = { onUse(best, packs, domains, true) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Text(stringResource(R.string.lab_use_and_turn_on))
                        }
                    }
                }
            }
            items(state.results, key = { r -> r.strategy!!.let { it.name + it.args } }) { r ->
                ResultCard(r, targetProfile, enabled = !state.running, onUse = { onUse(r, packs, domains, false) })
            }
            if (history.isNotEmpty() && targetProfile != null) {
                item {
                    Text(
                        stringResource(R.string.lab_history_title, targetProfile),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                history.forEach { run ->
                    item(key = "run-${run.time}") {
                        val open = openRun == run.time
                        HistoryRow(run, open, onClick = { openRun = if (open) null else run.time })
                    }
                    if (openRun == run.time && run.sites.isNotEmpty()) {
                        item(key = "run-${run.time}-sites") {
                            SitesCard(run.sites, targetProfile, enabled = !state.running, onUse = { onUseSites(run.sites, run.packs, run.domains) })
                        }
                        siteGroups(
                            sites = run.sites, scope = run.time.toString(), open = openSite, onToggle = { openSite = it },
                            enabled = !state.running, onUse = { s, r -> onUseSite(s.site, r, run.packs, run.domains) },
                        )
                    }
                    if (openRun == run.time) {
                        items(run.results.take(HISTORY_SHOWN), key = { r -> "run-${run.time}-" + r.strategy!!.let { it.name + it.args } }) { r ->
                            ResultCard(r, targetProfile, enabled = !state.running, onUse = { onUseFromRun(r, run) })
                        }
                    }
                }
            }
        }
    }
}

/**
 * Every site of a per-site run as a group that opens to its full results, like a single-site test,
 * each with "Use for <site>" (#52): the best score is not always the one that also plays video.
 */
private fun androidx.compose.foundation.lazy.LazyListScope.siteGroups(
    sites: List<SiteBest>,
    scope: String,
    open: String?,
    onToggle: (String?) -> Unit,
    enabled: Boolean,
    onUse: (SiteBest, LabResult) -> Unit,
) {
    sites.filter { it.results.isNotEmpty() }.forEach { s ->
        val key = "$scope:${s.site}"
        val isOpen = open == key
        item(key = "group-$key") {
            SiteGroupRow(s, isOpen, onClick = { onToggle(if (isOpen) null else key) })
        }
        if (isOpen) {
            items(s.results, key = { r -> "group-$key-" + r.strategy!!.let { it.name + it.args } }) { r ->
                ResultCard(r, null, enabled, onUse = { onUse(s, r) }, useLabel = stringResource(R.string.lab_use_for_site, siteLabel(s.site)))
            }
        }
    }
}

/** A site's group header: its name, how many strategies were tested, and the arrow. */
@Composable
private fun SiteGroupRow(s: SiteBest, open: Boolean, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(siteLabel(s.site), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.lab_site_group_hint, s.results.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                stringResource(if (open) R.string.lab_history_hide else R.string.lab_history_show),
            )
        }
    }
}

/** A pack's name in the app language, or a typed domain as it is. */
@Composable
private fun siteLabel(site: String): String = DomainPack.byId(site)?.label() ?: site

/** "Each site separately": every site with its best strategy, and one button to use them all. */
@Composable
private fun SitesCard(sites: List<SiteBest>, targetProfile: String?, enabled: Boolean, onUse: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(stringResource(R.string.lab_each_site_result), style = MaterialTheme.typography.titleSmall)
            sites.forEach { s ->
                val b = s.best
                Text(
                    siteLabel(s.site) + ": " + (b?.strategy?.let { "${it.name} (${b.ok}/${b.total})" } ?: stringResource(R.string.lab_each_site_none)),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (sites.any { it.best != null }) {
                Button(onClick = onUse, enabled = enabled, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(targetProfile?.let { stringResource(R.string.lab_each_site_use, it) } ?: stringResource(R.string.lab_each_site_use_new))
                }
            }
        }
    }
}

/** Results shown when an earlier run is opened (the run keeps more). */
private const val HISTORY_SHOWN = 8

/** An earlier run: when, on which network, and its best strategy; tap to see its results. */
@Composable
private fun HistoryRow(run: LabRun, open: Boolean, onClick: () -> Unit) {
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val best = run.best
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    formatTime(run.time, locale) + " · " + (run.network ?: stringResource(R.string.lab_history_network_unknown)),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    if (run.sites.isNotEmpty()) stringResource(R.string.lab_history_each_site, run.sites.count { it.best != null }, run.sites.size)
                    else best?.strategy?.let { stringResource(R.string.lab_history_best, it.name, best.ok, best.total) }
                        ?: stringResource(R.string.lab_none_worked),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                stringResource(if (open) R.string.lab_history_hide else R.string.lab_history_show),
            )
        }
    }
}

@Composable
private fun ResultCard(r: LabResult, targetProfile: String?, enabled: Boolean, onUse: () -> Unit, useLabel: String? = null) {
    val s = r.strategy!!
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (r.confirmed) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (r.confirmed) Icon(Icons.Default.CheckCircle, stringResource(R.string.lab_confirmed), Modifier.padding(end = 6.dp))
                if (s.recommended) Icon(Icons.Default.Star, stringResource(R.string.lab_recommended), Modifier.padding(end = 6.dp))
                Text(s.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(
                    r.error?.let { stringResource(R.string.lab_error) } ?: "${r.ok}/${r.total} · ${r.avgMs} ms",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(s.args, style = MaterialTheme.typography.bodySmall)
            Text(
                sourceLabel(s.source) + (if (s.origin.isNotEmpty()) " · ${originLabel(s.origin)}" else "") +
                    (r.error?.let { "\n$it" } ?: if (r.failedDomains.isNotEmpty()) "\n" + stringResource(R.string.lab_failed, r.failedDomains.joinToString(", ")) else ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (r.error == null && r.ok > 0) {
                OutlinedButton(onClick = onUse, enabled = enabled, modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        useLabel ?: targetProfile?.let { stringResource(R.string.lab_use_for, it) }
                            ?: stringResource(R.string.lab_use_new),
                    )
                }
            }
        }
    }
}

/** A community list read from a file says so in the app language. */
@Composable
private fun originLabel(origin: String): String =
    if (origin == io.github.halilkhrmn.dpimech.data.StrategyRepository.FILE_ORIGIN) stringResource(R.string.community_source_file_label) else origin

/** The standard set and the community list get their names in the app language. */
@Composable
fun sourceLabel(source: String): String = when (source) {
    LabResult.STANDARD_SET -> stringResource(R.string.source_standard)
    io.github.halilkhrmn.dpimech.core.OnlineSource.COMMUNITY.label -> stringResource(R.string.source_community)
    else -> source
}

/** One address, checked directly and through the bypass, with a plain-language answer. */
@Composable
private fun QuickCheckCard(quick: QuickState, onCheck: (String) -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    androidx.compose.material3.Card(Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.quick_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.quick_hint), style = MaterialTheme.typography.bodySmall)
            androidx.compose.material3.OutlinedTextField(
                value = input, onValueChange = { input = it },
                label = { Text(stringResource(R.string.quick_address)) },
                singleLine = true,
                isError = quick.badInput,
                supportingText = if (quick.badInput) ({ Text(stringResource(R.string.quick_bad_input)) }) else null,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Go,
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onGo = { if (!quick.running) onCheck(input) }),
                modifier = Modifier.fillMaxWidth(),
            )
            androidx.compose.material3.Button(onClick = { onCheck(input) }, enabled = !quick.running && input.isNotBlank()) {
                Text(stringResource(R.string.quick_check))
            }
            if (quick.running) androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
            quick.result?.let { r ->
                val (text, color) = when (r.verdict) {
                    io.github.halilkhrmn.dpimech.core.QuickCheck.Verdict.OPEN ->
                        stringResource(R.string.quick_open, r.host) to MaterialTheme.colorScheme.primary
                    io.github.halilkhrmn.dpimech.core.QuickCheck.Verdict.BYPASSED ->
                        stringResource(R.string.quick_bypassed, r.host, r.strategy) to MaterialTheme.colorScheme.primary
                    io.github.halilkhrmn.dpimech.core.QuickCheck.Verdict.BLOCKED ->
                        stringResource(R.string.quick_blocked, r.host, r.strategy) to MaterialTheme.colorScheme.error
                }
                Text(text, color = color, style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(
                        R.string.quick_times,
                        r.directMs?.let { "$it ms" } ?: "✕",
                        r.bypassMs?.let { "$it ms" } ?: "✕",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                r.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
