package io.github.halilkhrmn.dpimech.data

import android.content.Context
import io.github.halilkhrmn.dpimech.core.Connector
import io.github.halilkhrmn.dpimech.core.DnsCheck
import io.github.halilkhrmn.dpimech.core.LabHistory
import io.github.halilkhrmn.dpimech.core.LabRun
import io.github.halilkhrmn.dpimech.core.SiteBest
import io.github.halilkhrmn.dpimech.core.SiteResolver
import io.github.halilkhrmn.dpimech.core.DomainPack
import io.github.halilkhrmn.dpimech.DpimechApp
import io.github.halilkhrmn.dpimech.core.AppSettings
import java.net.InetSocketAddress
import io.github.halilkhrmn.dpimech.core.IspInfo
import io.github.halilkhrmn.dpimech.core.IspLookup
import io.github.halilkhrmn.dpimech.core.LabRequest
import io.github.halilkhrmn.dpimech.core.LabResult
import io.github.halilkhrmn.dpimech.core.LabRunner
import io.github.halilkhrmn.dpimech.core.LabStrategy
import io.github.halilkhrmn.dpimech.engine.AndroidEngineLauncher
import io.github.halilkhrmn.dpimech.engine.EngineLog
import io.github.halilkhrmn.dpimech.engine.NetworkIdentity
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LabState(
    val running: Boolean = false,
    val done: Int = 0,
    val total: Int = 0,
    val baseline: LabResult? = null,
    /** Strategy results, best first. */
    val results: List<LabResult> = emptyList(),
    val isp: IspInfo? = null,
    val error: String? = null,
    val finished: Boolean = false,
    /** DNS answers that differ from DNS over HTTPS (signs of DNS blocking). */
    val dns: List<DnsCheck.Finding> = emptyList(),
    /** "Each site separately" (#52): the sites done so far and the one being tested. */
    val perSite: Boolean = false,
    val sites: List<SiteBest> = emptyList(),
    val site: String? = null,
)

/** The quick site check under the Test tab: one address, directly and through the bypass. */
data class QuickState(
    val running: Boolean = false,
    val result: io.github.halilkhrmn.dpimech.core.QuickCheck.Result? = null,
    /** The input was not a site address. */
    val badInput: Boolean = false,
)

/** Runs the Strategy Lab in the background and keeps its progress for the UI (app-wide). */
class LabController(private val context: Context) {
    private val state = MutableStateFlow(LabState())
    val flow: StateFlow<LabState> = state.asStateFlow()

    @Volatile
    private var cancelled = false

    private val historyFile = File(context.filesDir, "lab-history.json")
    private val historyState = MutableStateFlow(LabHistory.decode(runCatching { historyFile.readText() }.getOrNull()))

    /** Finished runs per profile (issue #52), kept across app restarts. */
    val history: StateFlow<LabHistory> = historyState.asStateFlow()

    /** Drops the runs of deleted profiles. */
    fun keepHistoryOf(profileIds: Set<String>) {
        val kept = historyState.value.only(profileIds)
        if (kept != historyState.value) saveHistory(kept)
    }

    private fun saveHistory(h: LabHistory) {
        historyState.value = h
        runCatching { historyFile.writeText(h.encode()) }.onFailure { EngineLog.add("lab history not saved: $it") }
    }

    private val quickState = MutableStateFlow(QuickState())
    val quick: StateFlow<QuickState> = quickState.asStateFlow()

    /** Checks one site with [strategy] (the selected profile's strategy for this network). */
    fun quickCheck(input: String, strategy: io.github.halilkhrmn.dpimech.core.StrategyEntry, profileId: String? = null) {
        if (quickState.value.running) return
        val lists = File(context.filesDir, "lists")
        val resolver = siteResolver(profileId)
        val check = io.github.halilkhrmn.dpimech.core.QuickCheck(
            AndroidEngineLauncher(context), lists, viaProxy = { Connector.socks(it, resolver) },
        )
        val host = check.hostOf(input) ?: run {
            quickState.value = QuickState(badInput = true)
            return
        }
        quickState.value = QuickState(running = true)
        thread(name = "quick-check", isDaemon = true) {
            val r = runCatching {
                resolver?.prepare(listOf(host))
                check.run(host, strategy)
            }.getOrElse {
                io.github.halilkhrmn.dpimech.core.QuickCheck.Result(host, strategy.name, null, null, it.message ?: it.toString())
            }
            runCatching { resolver?.close() }
            EngineLog.add("quick check $host: direct ${r.directMs ?: "-"} ms, bypass (${r.strategy}) ${r.bypassMs ?: "-"} ms${r.error?.let { " ($it)" } ?: ""}")
            quickState.value = QuickState(result = r)
        }
    }

    /**
     * Sites are looked up like the bypassed apps do, with the DNS server from Settings (issue #60);
     * null (the phone's DNS) for a profile in proxy mode, whose apps get no DNS from DPIMech. The
     * check without bypass always uses the phone's DNS: it shows what the network does by itself.
     */
    private fun siteResolver(profileId: String?): SiteResolver? {
        val app = context.applicationContext as DpimechApp
        if (app.profiles.saved.value.profiles.find { it.id == profileId }?.proxy == true) return null
        val s = app.settings.settings.value
        return SiteResolver.of(s.dns, s.encryptedDns) {
            EngineLog.add("lab: no address from the chosen DNS server, the phone's DNS is asked")
        }
    }

    fun detectIsp() {
        if (state.value.isp != null) return
        thread(name = "isp", isDaemon = true) {
            (NetworkIdentity.flow.value?.isp ?: NetworkIdentity.refresh())?.let { info -> state.update { it.copy(isp = info) } }
        }
    }

    /**
     * Tests [options] on the probe hosts of [packs] plus [domains] typed in by hand. A finished run
     * is kept in [history] under [profileId] (the profile the Lab is used for), if there is one.
     */
    fun start(
        packs: List<DomainPack>,
        domains: List<String>,
        options: List<StrategyOption>,
        profileId: String? = null,
        /** Test every site on its own and find a strategy for each (issue #52). */
        perSite: Boolean = false,
    ) {
        if (state.value.running) return
        cancelled = false
        val strategies = IspLookup.markRecommended(
            options.map { LabStrategy(it.entry.name, it.entry.args, it.source, it.origin) },
            state.value.isp?.known,
        )
        val probes = (packs.flatMap { it.probes } + domains).distinct()
        state.update { LabState(running = true, isp = it.isp, perSite = perSite) }
        // Keeps the process (and the test) alive while the user is in another app.
        io.github.halilkhrmn.dpimech.lab.LabService.start(context)
        thread(name = "lab", isDaemon = true) {
            val lists = File(context.filesDir, "lists").apply { mkdirs() }
            val resolver = siteResolver(profileId)
            val runner = LabRunner(AndroidEngineLauncher(context), lists, viaProxy = { Connector.socks(it, resolver) })
            try {
                resolver?.prepare(probes)
                val dns = checkDns(probes)
                state.update { it.copy(dns = dns) }
                if (perSite) {
                    runEachSite(runner, strategies, packs.map { it.id } + domains, packs)
                } else {
                    runner.run(
                        LabRequest(strategies, probes),
                        listener = { done, total, r -> state.update { it.add(done, total, r) } },
                        cancelled = { cancelled },
                    )
                }
                state.update { it.copy(running = false, finished = !cancelled, site = null) }
                val done = state.value
                if (profileId != null && !cancelled && (done.results.isNotEmpty() || done.sites.isNotEmpty())) {
                    saveHistory(
                        historyState.value.add(
                            profileId,
                            LabRun(
                                time = System.currentTimeMillis(),
                                network = done.isp?.networkKey ?: NetworkIdentity.flow.value?.networkKey,
                                packs = packs.map { it.id },
                                domains = domains,
                                baseline = done.baseline,
                                results = done.results,
                                sites = done.sites,
                            ),
                        ),
                    )
                }
            } catch (e: Exception) {
                EngineLog.add("lab failed: $e")
                state.update { it.copy(running = false, error = e.message ?: e.toString()) }
            } finally {
                runCatching { resolver?.close() }
            }
        }
    }

    /**
     * The phone's DNS and the DNS server chosen in Settings (plain UDP 53, as the bypassed apps
     * use it with DoH off) against DNS over HTTPS (Cloudflare). Only mismatches are kept. Not run
     * with "System DNS" or the user's own DoH server: the apps do not use a fixed server then, and
     * the user may have picked them to keep away from Cloudflare (issue #42); before, the check
     * always asked 1.1.1.1.
     */
    private fun checkDns(probes: List<String>): List<DnsCheck.Finding> {
        val tunnelDns = (context.applicationContext as DpimechApp).settings.settings.value.dns
        if (!AppSettings.isValidDns(tunnelDns)) {
            EngineLog.add("DNS check skipped: no fixed DNS server chosen ($tunnelDns)")
            return emptyList()
        }
        return DnsCheck.namesToCheck(probes).flatMap { name ->
            val doh = doh(name)
            listOf(
                DnsCheck.compare(name, "system", DnsCheck.system(name), doh),
                DnsCheck.compare(name, tunnelDns, DnsCheck.queryUdp(InetSocketAddress(tunnelDns, 53), name), doh),
            )
        }.filter { it.verdict == DnsCheck.Verdict.NOT_RESOLVED || it.verdict == DnsCheck.Verdict.DIFFERENT }
            .onEach { EngineLog.add("DNS: ${it.name} via ${it.via} -> ${it.got} (DoH: ${it.doh})") }
    }

    /** 1.1.1.1 by address first (no DNS needed), the host name as a fallback. */
    private fun doh(name: String): Set<String>? = listOf("https://1.1.1.1", "https://cloudflare-dns.com").firstNotNullOfOrNull { base ->
        runCatching {
            val conn = URL("$base/dns-query?name=$name&type=A").openConnection() as HttpURLConnection
            conn.setRequestProperty("accept", "application/dns-json")
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            try {
                DnsCheck.parseDohJson(conn.inputStream.use { it.readBytes().decodeToString() })
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    /**
     * "Each site separately": one full Lab run per site (a pack's probes, or a typed domain), one
     * after the other; the progress counts all of them. Each site keeps its best working strategy.
     */
    private fun runEachSite(runner: LabRunner, strategies: List<LabStrategy>, sites: List<String>, packs: List<DomainPack>) {
        sites.forEachIndexed { i, site ->
            if (cancelled) return
            val probes = packs.find { it.id == site }?.probes ?: listOf(site)
            state.update { it.copy(site = site) }
            val results = runCatching {
                runner.run(
                    LabRequest(strategies, probes),
                    listener = { done, total, _ -> state.update { it.copy(done = i * total + done, total = sites.size * total) } },
                    cancelled = { cancelled },
                )
            }.onFailure { EngineLog.add("lab: $site failed: $it") }.getOrNull().orEmpty()
            val tested = results.filter { it.strategy != null }
            val best = LabResult.best(tested)?.takeIf { it.ok > 0 }
            EngineLog.add("lab: $site -> ${best?.strategy?.name ?: "nothing worked"}")
            val kept = tested.sortedDescending().take(LabHistory.KEEP_RESULTS)
            state.update { it.copy(sites = it.sites + SiteBest(site, best, kept)) }
        }
    }

    fun cancel() {
        cancelled = true
    }

    private fun LabState.add(done: Int, total: Int, r: LabResult): LabState {
        if (r.strategy == null) return copy(done = done, total = total, baseline = r)
        // A confirmation replaces the quick result of the same strategy.
        val list = results.filterNot { it.sameStrategy(r) } + r
        return copy(done = done, total = total, results = list.sortedDescending())
    }
}
