package io.github.halilkhrmn.dpimech.engine

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Process
import androidx.test.core.app.ApplicationProvider
import io.github.halilkhrmn.dpimech.core.Transport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetwork
import org.robolectric.shadows.ShadowNetworkCapabilities
import org.robolectric.util.ReflectionHelpers

/** Android's callbacks, played by hand: what the app makes of its own VPN and of other apps'. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class NetworkIdentityTest {
    private lateinit var callbacks: List<ConnectivityManager.NetworkCallback>
    private val wifi = ShadowNetwork.newInstance(101)
    private val sim = ShadowNetwork.newInstance(102)
    private val vpn = ShadowNetwork.newInstance(103)

    @Before
    fun start() {
        // One object for the whole test JVM: start it again on this test's Android.
        listOf("current", "real", "otherVpn", "lookingUp").forEach { ReflectionHelpers.setField(NetworkIdentity, it, null) }
        ReflectionHelpers.setField(NetworkIdentity, "started", false)
        EngineLog.clear()
        NetworkIdentity.configure(auto = false, allowed = false)
        val app = ApplicationProvider.getApplicationContext<Application>()
        NetworkIdentity.start(app)
        callbacks = shadowOf(app.getSystemService(ConnectivityManager::class.java)).networkCallbacks.toList()
        assertEquals("one for other VPNs, one for the real network", 2, callbacks.size)
    }

    private fun caps(transport: Int, owner: Int? = null): NetworkCapabilities = ShadowNetworkCapabilities.newInstance().also {
        shadowOf(it).addTransportType(transport)
        if (owner != null) ReflectionHelpers.callInstanceMethod<Any>(it, "setOwnerUid", ReflectionHelpers.ClassParameter.from(Int::class.javaPrimitiveType, owner))
    }

    private fun watcher(name: String) = callbacks.single { it.javaClass.simpleName == name }
    private fun real(n: Network, transport: Int) = watcher("RealNetworkWatcher").onCapabilitiesChanged(n, caps(transport))
    private fun default(n: Network, c: NetworkCapabilities) = watcher("OtherVpnWatcher").onCapabilitiesChanged(n, c)

    @Test
    fun changesAreSeenUnderTheOwnVpn() {
        real(wifi, NetworkCapabilities.TRANSPORT_WIFI)
        default(vpn, caps(NetworkCapabilities.TRANSPORT_VPN, Process.myUid()))
        assertEquals("the own VPN hides nothing", Transport.WIFI, NetworkIdentity.flow.value?.transport)
        real(sim, NetworkCapabilities.TRANSPORT_CELLULAR)
        assertEquals(Transport.CELLULAR, NetworkIdentity.flow.value?.transport)
        assertEquals(sim, NetworkIdentity.network())
        assertTrue(EngineLog.snapshot().none { "another app's VPN" in it })
        watcher("RealNetworkWatcher").onLost(sim)
        assertNull(NetworkIdentity.flow.value)
    }

    @Test
    fun anotherAppsVpnHidesTheNetworkUntilItEnds() {
        real(wifi, NetworkCapabilities.TRANSPORT_WIFI)
        default(vpn, caps(NetworkCapabilities.TRANSPORT_VPN, Process.INVALID_UID))
        assertNull(NetworkIdentity.flow.value)
        assertEquals(Transport.WIFI, NetworkIdentity.realNetwork()?.transport)
        default(wifi, caps(NetworkCapabilities.TRANSPORT_WIFI))
        assertEquals(Transport.WIFI, NetworkIdentity.flow.value?.transport)
        assertTrue(EngineLog.snapshot().any { "the other app's VPN is off" in it })
    }
}
