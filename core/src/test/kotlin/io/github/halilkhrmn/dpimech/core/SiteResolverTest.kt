package io.github.halilkhrmn.dpimech.core

import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SiteResolverTest {
    @Test
    fun asksOncePerSiteAndKeepsTwoAddresses() {
        val asked = AtomicInteger()
        val r = SiteResolver({ asked.incrementAndGet(); linkedSetOf("1.2.3.4", "1.2.3.5", "1.2.3.6") })
        r.prepare(listOf("a.com", "b.com", "a.com"))
        assertEquals(2, asked.get())
        assertEquals(listOf("1.2.3.4", "1.2.3.5"), r.targets("a.com"))
        assertEquals(2, asked.get())
    }

    @Test
    fun anAddressIsNotLookedUp() {
        assertEquals(listOf("9.9.9.9"), SiteResolver({ error("asked") }).targets("9.9.9.9"))
    }

    @Test
    fun noAnswerFallsBackToTheNameAndIsToldOnce() {
        var time = 0L
        var asked = 0
        var told = 0
        var answer: Set<String>? = null
        val r = SiteResolver({ asked++; answer }, onFallback = { told++ }, now = { time })
        assertEquals(listOf("a.com"), r.targets("a.com"))
        assertEquals(listOf("a.com"), r.targets("a.com"))
        assertEquals(1, asked)
        assertEquals(1, told)
        // Asked again after a while.
        answer = setOf("1.2.3.4")
        time = 11_000
        assertEquals(listOf("1.2.3.4"), r.targets("a.com"))
    }

    @Test
    fun aFailingLookupIsNoAnswer() {
        assertEquals(listOf("a.com"), SiteResolver({ error("no network") }).targets("a.com"))
    }

    @Test
    fun readsTheAnswerOfAnEncryptedServer() {
        val lookup = SiteResolver.over { query ->
            // The query's question, answered with one A record.
            val reply = query.copyOf()
            reply[2] = 0x81.toByte()
            reply[7] = 1
            reply + byteArrayOf(0xC0.toByte(), 12, 0, 1, 0, 1, 0, 0, 0, 60, 0, 4, 162.toByte(), 159.toByte(), 1, 2)
        }
        assertEquals(setOf("162.159.1.2"), lookup("discord.com"))
        assertNull(SiteResolver.over { null }("discord.com"))
    }

    @Test
    fun thePhonesOwnDnsNeedsNoResolver() {
        assertNull(SiteResolver.of(AppSettings.SYSTEM_DNS, encrypted = true))
        for (dns in listOf("1.1.1.1", "77.88.8.8", "https://dns.example.com/dns-query", "tls://dns.example.com")) {
            assertNotNull(SiteResolver.of(dns, encrypted = true), dns).close()
        }
    }
}
