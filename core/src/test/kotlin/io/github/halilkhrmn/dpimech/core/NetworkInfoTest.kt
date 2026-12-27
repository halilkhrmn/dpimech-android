package io.github.halilkhrmn.dpimech.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NetworkInfoTest {
    @Test
    fun mobileDataIsRecognisedBeforeTheLookup() {
        val n = NetworkInfo(Transport.CELLULAR, mccMnc = "28601", operatorName = "Turkcell")
        assertEquals("Turkcell (mobile)", n.known?.name)
        assertEquals("mobile:28601", n.networkKey)
        assertEquals("TR", n.country)
        assertEquals("Vodafone Türkiye", NetworkInfo(Transport.CELLULAR, "28602", "Vodafone TR").known?.name)
        assertEquals("Türk Telekom", NetworkInfo(Transport.CELLULAR, null, "TÜRK TELEKOM").known?.name)
        assertEquals("Türk Telekom", Isp.match(20978, "")?.name, "mobile AS of Türk Telekom")
    }

    @Test
    fun lookupWinsWhenItArrives() {
        val isp = IspInfo("TurkNet Iletisim", 12735, "TR", Isp.match(12735, ""))
        val wifi = NetworkInfo(Transport.WIFI, isp = isp)
        assertEquals("TurkNet", wifi.providerName)
        assertEquals("AS12735", wifi.networkKey)
        val mobile = NetworkInfo(Transport.CELLULAR, "28601", "Turkcell", IspInfo("Turkcell", 16135, "TR", Isp.match(16135, "")))
        assertEquals("AS16135", mobile.networkKey)
    }

    @Test
    fun unknownWifiHasNoKeyUntilLookedUp() {
        val n = NetworkInfo(Transport.WIFI)
        assertNull(n.networkKey)
        assertNull(n.known)
        assertNull(n.country)
        assertEquals("Some ISP", NetworkInfo(Transport.WIFI, isp = IspInfo("Some ISP", 1, "DE", null)).providerName)
    }

    @Test
    fun theSimCodeStaysAKeyAfterTheLookup() {
        val sim = NetworkInfo(Transport.CELLULAR, "20810", "REGLO Mobile")
        val found = sim.copy(isp = IspInfo("SFR", 15557, "FR", null))
        assertEquals(listOf("mobile:20810"), sim.networkKeys)
        assertEquals(listOf("AS15557", "mobile:20810"), found.networkKeys)
        assertEquals(listOf("AS1"), NetworkInfo(Transport.WIFI, isp = IspInfo("X", 1, "DE", null)).networkKeys)
        assertEquals(emptyList(), NetworkInfo(Transport.WIFI).networkKeys)

        val learned = StrategyEntry("learned", "-d1")
        val p = Profile("a", "A", strategy = StrategyEntry("default", "-s1")).copy(perNetwork = mapOf("mobile:20810" to learned))
        assertEquals("mobile:20810", p.rememberedKey(found.networkKeys), "no second test for the same SIM")
        assertEquals(learned, p.strategyFor(found.networkKeys))
        val exact = StrategyEntry("exact", "-o1")
        assertEquals(exact, p.withStrategy(exact, "AS15557").strategyFor(found.networkKeys), "the AS number wins")
        assertNull(p.rememberedKey(listOf("AS1")))
        assertEquals("default", p.strategyFor(emptyList()).name)
    }

    @Test
    fun theNetworkInUse() {
        fun c(t: Transport, ok: Boolean = true) = NetworkChoice.Candidate(t, ok)
        assertNull(NetworkChoice.best(emptyMap<String, NetworkChoice.Candidate>()))
        assertEquals("wifi", NetworkChoice.best(mapOf("sim" to c(Transport.CELLULAR), "wifi" to c(Transport.WIFI))))
        assertEquals("sim", NetworkChoice.best(mapOf("wifi" to c(Transport.WIFI, false), "sim" to c(Transport.CELLULAR))))
        assertEquals("wifi", NetworkChoice.best(mapOf("wifi" to c(Transport.WIFI, false))))
    }
}
