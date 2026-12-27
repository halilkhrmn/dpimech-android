package io.github.halilkhrmn.dpimech.core

import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Looks the tested sites up as the bypassed apps do, with the DNS server from Settings (issue #60).
 * Given only a name, ciadpi asks the phone's own DNS; where the provider forges those answers every
 * strategy then fails in the Lab, also those that work for the apps. One instance per test or ping.
 */
class SiteResolver(
    private val lookup: (String) -> Set<String>?,
    private val onClose: () -> Unit = {},
    private val onFallback: () -> Unit = {},
    private val now: () -> Long = System::currentTimeMillis,
) : AutoCloseable {
    private class Known(val addresses: List<String>, val at: Long)

    private val known = ConcurrentHashMap<String, Known>()
    private val told = AtomicBoolean()

    /**
     * What to connect to for [host]: its addresses, or the name itself when the server does not
     * answer (or has no IPv4 address); the phone's DNS is then asked, as for the apps with
     * encrypted DNS.
     */
    fun targets(host: String): List<String> {
        if (AppSettings.isValidDns(host)) return listOf(host)
        val found = known.compute(host) { _, old ->
            // An empty answer is asked again after a while, not for every request of a test.
            if (old != null && (old.addresses.isNotEmpty() || now() - old.at < RETRY_MS)) old
            else Known(runCatching { lookup(host) }.getOrNull().orEmpty().take(MAX_ADDRESSES), now())
        }!!.addresses
        if (found.isEmpty() && told.compareAndSet(false, true)) onFallback()
        return found.ifEmpty { listOf(host) }
    }

    /** Looks [hosts] up at the same time, before a test, so its times do not include DNS. */
    fun prepare(hosts: List<String>) {
        hosts.distinct().map { h -> thread(name = "dns-$h", isDaemon = true) { targets(h) } }.forEach { it.join() }
    }

    override fun close() = onClose()

    companion object {
        /** A second address is tried when the first one does not connect. */
        const val MAX_ADDRESSES = 2
        private const val RETRY_MS = 10_000L

        /**
         * For the DNS choice in Settings, or null for the phone's own DNS. Follows what the VPN
         * does: own DoH and DoT servers are always encrypted, an own plain address never is.
         */
        fun of(dns: String, encrypted: Boolean, onFallback: () -> Unit = {}): SiteResolver? = when {
            dns == AppSettings.SYSTEM_DNS -> null
            AppSettings.isCustomDot(dns) -> DotClient.parse(dns)?.let { (host, port) ->
                DotClient(host, port).let { SiteResolver(over(it), onClose = it::close, onFallback = onFallback) }
            }
            AppSettings.isCustomDoh(dns) || (encrypted && !AppSettings.isCustomPlain(dns)) ->
                SiteResolver(over(DohClient(DohClient.urlFor(dns))), onFallback = onFallback)
            else -> SiteResolver({ name ->
                // Plain UDP: a lost packet is asked again once.
                val server = InetSocketAddress(dns, 53)
                DnsCheck.queryUdp(server, name) ?: DnsCheck.queryUdp(server, name)
            }, onFallback = onFallback)
        }

        fun over(upstream: DnsUpstream): (String) -> Set<String>? = { name ->
            upstream.resolve(DnsCheck.encodeQuery(name, QUERY_ID))?.let { DnsCheck.decodeA(it, QUERY_ID) }
        }

        private const val QUERY_ID = 1
    }
}
