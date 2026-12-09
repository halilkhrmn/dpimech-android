package io.github.halilkhrmn.dpimech.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OwnSiteTest {
    @AfterTest
    fun reset() = DomainPack.useOwn(emptyList())

    @Test
    fun typedSitesBecomePacks() {
        val s = assertNotNull(OwnSite.create(" My forum ", "forum.example.org, https://cdn.example.org/x  media.example.org", id = "own-1"))
        assertEquals("My forum", s.name)
        assertEquals(listOf("forum.example.org", "cdn.example.org", "media.example.org"), s.domains)
        val p = assertNotNull(s.toPack())
        assertEquals(s.domains, p.domains)
        assertEquals(s.domains, p.probes)
        assertNull(OwnSite.create("", "a.org"))
        assertNull(OwnSite.create("x", "not a domain"))
    }

    @Test
    fun ownSitesJoinThePacksAndAProfileUsesThem() {
        val s = assertNotNull(OwnSite.create("Forum", "forum.example.org", id = "own-ab"))
        DomainPack.useOwn(listOf(s))
        assertEquals("Forum", DomainPack.byId("own-ab")?.name)
        assertTrue(DomainPack.ALL.last().id == "own-ab", "after the shared packs")
        val profile = Profile("1", "p", packs = listOf("discord", "own-ab"), strategy = StrategyEntry("a", "-s1"))
        assertTrue("forum.example.org" in profile.domains)
        assertTrue("forum.example.org" in profile.probes)
        assertEquals(listOf(s), OwnSite.decode(OwnSite.encode(listOf(s))))
        assertEquals(emptyList(), OwnSite.decode("junk"))
    }
}
