package io.github.halilkhrmn.dpimech.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** App-wide settings in `files/settings.json`. */
@Serializable
data class AppSettings(
    /** BCP-47 tag (`tr`, `en`, `ru`) or empty for the phone's language. */
    val language: String = "",
    /** DNS server announced to the bypassed apps (see [DNS_SERVERS]). */
    val dns: String = DNS_SERVERS.first().address,
    /**
     * Automatic strategy: on a provider without a remembered strategy, test the standard set
     * in the background and switch to the best confirmed one.
     */
    val autoStrategy: Boolean = true,
    /**
     * Answer the bypassed apps' DNS over HTTPS (to the [dns] server's DoH endpoint), so the
     * provider cannot read or replace it; plain DNS through the tunnel when DoH is unreachable.
     */
    val encryptedDns: Boolean = true,
    /** Drop QUIC (UDP 443) of the bypassed apps, so browsers and YouTube use TCP, where the bypass works. */
    val blockQuic: Boolean = false,
    /** Turn the selected profile on when the phone starts (needs the VPN permission already). */
    val startOnBoot: Boolean = false,
    /**
     * Ask ipwho.is for the network provider (this sends the phone's IP address there). Done on
     * each new network only when the automatic strategy is on and the wizard is finished, and
     * when the user runs a test; off means never.
     */
    val providerLookup: Boolean = true,
    /**
     * Where the community strategies come from (issue #52): [OnlineSource.BYEBYEDPI_ID],
     * [OnlineSource.MANAGER_ID], an own `https://` address or a picked file (`content://`).
     */
    val communitySource: String = OnlineSource.BYEBYEDPI_ID,
    /** Download the strategy lists when the app starts and the copy is older than a week. */
    val autoUpdateLists: Boolean = true,
    /** Material You: take the colours from the wallpaper (Android 12+). */
    val dynamicColor: Boolean = true,
    /** Notify when the automatic strategy switches to another strategy. */
    val notifyStrategy: Boolean = true,
    /** Notify when the bypass stops on its own (engine kept failing, VPN taken over). */
    val notifyErrors: Boolean = true,
    /** Other apps (Key Mapper, Tasker…) may turn the bypass on and off ([Automation]); off by default. */
    val allowAutomation: Boolean = false,
    /** The first-start wizard was finished or skipped. */
    val wizardDone: Boolean = false,
) {
    fun encode(): String = json.encodeToString(serializer(), this)

    data class DnsServer(val name: String, val address: String)

    companion object {
        val LANGUAGES = listOf("", "en", "tr", "ru", "fa", "ar")

        val DNS_SERVERS = listOf(
            DnsServer("Cloudflare", "1.1.1.1"),
            DnsServer("Google", "8.8.8.8"),
            DnsServer("Quad9", "9.9.9.9"),
            DnsServer("AdGuard", "94.140.14.14"),
            DnsServer("DNS4EU (unfiltered)", "86.54.11.100"),
            DnsServer("Comss", "83.220.169.155"),
            // The network's own resolver (the provider's, or Android's Private DNS); named in the UI.
            DnsServer("", SYSTEM_DNS),
        )

        /** [dns] value for "the network's own DNS": no fixed address, the app asks the system. */
        const val SYSTEM_DNS = "system"

        /**
         * The user's own DNS over HTTPS server (issue #40): [dns] then holds its `https://` address
         * itself. It is always asked over HTTPS (the DoH switch does not apply), with the network's
         * own DNS as the fallback, like the servers in the list.
         */
        fun isCustomDoh(dns: String) = dns.startsWith("https://")

        /** [dns] for the user's own DNS over TLS server (issue #52): `tls://host[:port]`. */
        const val DOT_PREFIX = "tls://"
        fun isCustomDot(dns: String) = dns.startsWith(DOT_PREFIX)

        /** A typed DoT server (`host`, `host:port` or `tls://…`), cleaned up, or null. */
        fun customDot(text: String): String? {
            val t = text.trim().removePrefix(DOT_PREFIX).trimEnd('/')
            if (t.isEmpty() || t.any { it.isWhitespace() || it == '/' }) return null
            val host = t.substringBefore(':')
            val port = t.substringAfter(':', "")
            if (port.isNotEmpty() && port.toIntOrNull() !in 1..65535) return null
            // A name: the certificate is checked against it.
            if (Hostlist.normalize(host) == null || '.' !in host || isValidDns(host)) return null
            return DOT_PREFIX + host.lowercase() + if (port.isEmpty() || port == DotClient.DEFAULT_PORT.toString()) "" else ":$port"
        }

        /**
         * The user's own plain DNS server (issue #52): an IPv4 address not in [DNS_SERVERS]. With
         * no known DoH address it is asked as it is, through the tunnel (the DoH switch does not
         * apply).
         */
        fun isCustomPlain(dns: String) = isValidDns(dns) && DNS_SERVERS.none { it.address == dns }

        /** A typed DoH address, cleaned up, or null when it is not an `https://host/...` address. */
        fun customDoh(text: String): String? {
            val u = text.trim()
            if (!u.startsWith("https://") || u.length > 500 || u.any { it.isWhitespace() }) return null
            val host = u.removePrefix("https://").substringBefore('/').substringBefore('?').substringBefore('#')
            val name = if (host.startsWith('[')) return null else host.substringBefore(':')
            val port = host.substringAfter(':', "")
            if (port.isNotEmpty() && port.toIntOrNull() !in 1..65535) return null
            if (!isValidDns(name) && (Hostlist.normalize(name) == null || '.' !in name)) return null
            return if (u.removePrefix("https://").contains('/')) u else "$u/dns-query"
        }

        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        fun decode(text: String): AppSettings =
            runCatching { json.decodeFromString(serializer(), text) }.getOrDefault(AppSettings())

        /** A plain IPv4 address (the VPN builder rejects anything else); [SYSTEM_DNS] is not one. */
        fun isValidDns(s: String) = s.split('.').let { p -> p.size == 4 && p.all { it.toIntOrNull() in 0..255 } }
    }
}
