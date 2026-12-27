package io.github.halilkhrmn.dpimech.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Process
import android.telephony.TelephonyManager
import io.github.halilkhrmn.dpimech.core.IspInfo
import io.github.halilkhrmn.dpimech.core.IspLookup
import io.github.halilkhrmn.dpimech.core.NetworkChoice
import io.github.halilkhrmn.dpimech.core.NetworkInfo
import io.github.halilkhrmn.dpimech.core.Transport
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Watches the phone's real network (Wi-Fi or mobile data) for as long as the app process lives. On
 * every new network it publishes the transport and, on mobile data, the operator at once; then,
 * when [configure] allows it, it asks ipwho.is for the provider over that network. The VPN service
 * follows [flow] for the per-network strategy memory.
 *
 * The real network is watched on its own, not as "the app's default network": Android shows a VPN
 * app its own VPN as the default, although DPIMech is outside it, and that hid every change
 * between Wi-Fi and mobile data while the bypass was on.
 */
object NetworkIdentity {
    private val state = MutableStateFlow<NetworkInfo?>(null)

    /** The network DPIMech's connections use; null while there is none or another app's VPN is on. */
    val flow: StateFlow<NetworkInfo?> = state.asStateFlow()

    /** The real network and what is known about it, also under another app's VPN. */
    @Volatile
    private var current: Network? = null

    @Volatile
    private var real: NetworkInfo? = null

    /** Another app's VPN while DPIMech's connections go through it; logged (issue #38). */
    @Volatile
    private var otherVpn: Network? = null
    private var started = false
    private var cm: ConnectivityManager? = null

    /** Look the provider up on every new network (automatic strategy). Off until [configure]. */
    @Volatile
    private var autoLookup = false

    /** Any lookup at all, including [refresh] for a test the user started. */
    @Volatile
    private var lookupAllowed = false

    /** The network a background lookup is running for, so there is one at a time. */
    private var lookingUp: Network? = null

    /**
     * What may go to ipwho.is (it sees the phone's IP address). Turning [auto] on looks the
     * current network up at once.
     */
    fun configure(auto: Boolean, allowed: Boolean) {
        lookupAllowed = allowed
        autoLookup = auto && allowed
        lookupIfMissing()
    }

    /**
     * Looks the provider up when it is allowed and still unknown. An app process that Android
     * starts in the background often has no network access yet, so a failed lookup is tried again:
     * after a while, when access comes back, and when the app is opened or the bypass turned on.
     */
    fun lookupIfMissing() {
        synchronized(this) {
            val network = current ?: return
            if (!autoLookup || real?.isp != null || lookingUp == network) return
            lookingUp = network
            thread(name = "isp-lookup", isDaemon = true) { lookupWithRetries(network) }
        }
    }

    private fun lookupWithRetries(network: Network) {
        try {
            for (wait in LOOKUP_WAITS_MS) {
                Thread.sleep(wait)
                // Never past another app's VPN: its user does not expect the real address to be shown.
                if (current != network || !autoLookup || throughOtherVpn()) return
                val isp = lookup(network) ?: continue
                learned(network, isp)
                return
            }
        } finally {
            synchronized(this) { if (lookingUp == network) lookingUp = null }
        }
    }

    private fun learned(network: Network, isp: IspInfo) {
        val info = synchronized(this) {
            if (current != network) return
            val now = real?.copy(isp = isp) ?: return
            real = now
            publish()
            now
        }
        EngineLog.add("network: ${describe(info)} (${isp.networkKey}, ${isp.country})")
    }

    private fun publish() {
        state.value = real.takeIf { otherVpn == null }
    }

    /** Whether DPIMech's own connections go through a VPN right now; never its own one. */
    private fun throughOtherVpn(): Boolean {
        val cm = cm ?: return false
        return runCatching {
            cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        }.getOrDefault(false)
    }

    /** Android shows a VPN app its own VPN, even though the app is outside it. */
    private fun isOwnVpn(caps: NetworkCapabilities): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) caps.ownerUid == Process.myUid() else !throughOtherVpn()

    @Synchronized
    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        val cm = app.getSystemService(ConnectivityManager::class.java)
        this.cm = cm
        val handler = Handler(HandlerThread("network-identity").apply { start() }.looper)
        // Other apps' VPNs first, so the real network is not published while one is on.
        runCatching { cm.registerDefaultNetworkCallback(OtherVpnWatcher(), handler) }
            .onFailure { EngineLog.add("network callback failed: $it") }
        runCatching {
            // The builder asks for a network that is not a VPN.
            val request = NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                cm.registerBestMatchingNetworkCallback(request, RealNetworkWatcher(app, cm, onlyBest = true), handler)
            } else {
                cm.registerNetworkCallback(request, RealNetworkWatcher(app, cm, onlyBest = false), handler)
            }
        }.onFailure { EngineLog.add("network callback failed: $it") }
    }

    private class OtherVpnWatcher : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) =
            set(network.takeIf { caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && !isOwnVpn(caps) })

        override fun onLost(network: Network) {
            if (network == otherVpn) set(null)
        }

        private fun set(vpn: Network?) {
            val was = otherVpn
            if (was == vpn) return
            synchronized(NetworkIdentity) {
                otherVpn = vpn
                publish()
            }
            if (was == null) EngineLog.add("network: another app's VPN is on")
            if (vpn == null) {
                EngineLog.add("network: the other app's VPN is off")
                lookupIfMissing()
            }
        }
    }

    /** [onlyBest]: Android reports only the network in use; otherwise all, and [NetworkChoice] picks. */
    private class RealNetworkWatcher(
        private val app: Context,
        private val cm: ConnectivityManager,
        private val onlyBest: Boolean,
    ) : ConnectivityManager.NetworkCallback() {
        private val networks = LinkedHashMap<Network, NetworkChoice.Candidate>()

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            val transport = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> Transport.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> Transport.CELLULAR
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> Transport.ETHERNET
                else -> Transport.OTHER
            }
            if (onlyBest) networks.clear()
            networks[network] = NetworkChoice.Candidate(transport, caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
            choose()
        }

        override fun onLost(network: Network) {
            networks.remove(network)
            choose()
        }

        // IPv6 addresses often arrive a moment after the network itself.
        override fun onLinkPropertiesChanged(network: Network, lp: LinkProperties) {
            val v6 = NetworkInfo.hasGlobalIpv6(lp.linkAddresses.map { it.address })
            synchronized(NetworkIdentity) {
                val now = real
                if (network != current || now == null || now.hasIpv6 == v6) return
                real = now.copy(hasIpv6 = v6)
                publish()
            }
            EngineLog.add("network: IPv6 ${if (v6) "available" else "not available"}")
        }

        override fun onBlockedStatusChanged(network: Network, blocked: Boolean) {
            if (!blocked && network == current) lookupIfMissing()
        }

        private fun choose() {
            val network = NetworkChoice.best(networks)
            val transport = networks[network]?.transport
            // Capabilities change often (signal, validation); act once per network.
            if (network == current && real?.transport == transport) return
            val base = when (transport) {
                null -> null
                Transport.CELLULAR -> mobile(app)
                else -> NetworkInfo(transport)
            }?.copy(hasIpv6 = network?.let { ipv6(cm, it) })
            synchronized(NetworkIdentity) {
                current = network
                real = base
                publish()
            }
            EngineLog.add("network: ${base?.let(::describe) ?: "none"}")
            lookupIfMissing()
        }
    }

    /** The real (non-VPN) network, or null while there is none. */
    fun network(): Network? = current

    /** What is known about the real network, also while another app's VPN is on (it ends when DPIMech's starts). */
    fun realNetwork(): NetworkInfo? = real

    /**
     * Looks the provider up again on the current network (Strategy Lab's "provider" line), when
     * the user allows lookups at all. Under another app's VPN this is the VPN's provider: that is
     * what the test goes through.
     */
    fun refresh(): IspInfo? {
        if (!lookupAllowed) return null
        val network = current.takeIf { otherVpn == null }
        val isp = lookup(network) ?: return null
        if (network != null) learned(network, isp)
        return isp
    }

    /** Blocking: asks ipwho.is, over [network] when given. Null when offline or refused. */
    fun lookup(network: Network? = null): IspInfo? = runCatching {
        val url = URL(IspLookup.URL)
        val conn = (network?.openConnection(url) ?: url.openConnection()) as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        try {
            IspLookup.parse(conn.inputStream.use { it.readBytes().decodeToString() }).getOrThrow()
        } finally {
            conn.disconnect()
        }
    }.onFailure { EngineLog.add("provider lookup failed: $it") }.getOrNull()

    private fun ipv6(cm: ConnectivityManager, network: Network): Boolean? =
        cm.getLinkProperties(network)?.let { lp -> NetworkInfo.hasGlobalIpv6(lp.linkAddresses.map { it.address }) }

    /** Operator code and name from Android; both are readable without a permission. */
    private fun mobile(context: Context): NetworkInfo {
        val tm = context.getSystemService(TelephonyManager::class.java)
        return NetworkInfo(
            Transport.CELLULAR,
            mccMnc = runCatching { tm?.networkOperator }.getOrNull()?.ifEmpty { null },
            operatorName = runCatching { tm?.networkOperatorName }.getOrNull()?.ifEmpty { null },
        )
    }

    private fun describe(n: NetworkInfo): String {
        val kind = when (n.transport) {
            Transport.WIFI -> "Wi-Fi"
            Transport.CELLULAR -> "mobile data"
            Transport.ETHERNET -> "Ethernet"
            Transport.OTHER -> "other"
        }
        val v6 = when (n.hasIpv6) {
            true -> "IPv6"
            false -> "no IPv6"
            null -> null
        }
        return listOfNotNull(kind, n.providerName, n.mccMnc, v6).joinToString(", ")
    }

    /** Waits before each try of a background lookup. */
    private val LOOKUP_WAITS_MS = listOf(0L, 5_000L, 30_000L)
}
