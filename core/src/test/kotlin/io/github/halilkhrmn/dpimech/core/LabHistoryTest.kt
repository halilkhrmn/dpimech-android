package io.github.halilkhrmn.dpimech.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LabHistoryTest {
    private fun result(name: String, ok: Int, confirmed: Boolean = false) =
        LabResult(LabStrategy(name, "-s$ok", LabResult.STANDARD_SET), ok, 6, 100 + ok, confirmed = confirmed)

    @Test
    fun keepsTheNewestRunsPerProfileWithTheirBestResults() {
        var h = LabHistory()
        repeat(7) { i ->
            h = h.add("p1", LabRun(time = i.toLong(), results = (1..30).map { result("s$it", it % 7) }))
        }
        h = h.add("p2", LabRun(time = 99, network = "AS9121", packs = listOf("discord"), results = listOf(result("x", 6, confirmed = true))))
        assertEquals(LabHistory.KEEP_RUNS, h.of("p1").size)
        assertEquals(listOf(6L, 5L, 4L, 3L, 2L), h.of("p1").map { it.time }, "newest first")
        assertEquals(LabHistory.KEEP_RESULTS, h.of("p1").first().results.size)
        assertEquals(6, h.of("p1").first().results.first().ok, "best results kept")
        assertEquals("x", h.of("p2").single().best?.strategy?.name)
        assertTrue(h.of(null).isEmpty())
        assertTrue(h.only(setOf("p2")).of("p1").isEmpty())
    }

    @Test
    fun survivesItsFileAndBadFiles() {
        val h = LabHistory().add("p", LabRun(time = 5, network = "AS1", baseline = LabResult(null, 1, 6, 0), results = listOf(result("a", 4))))
        assertEquals(h, LabHistory.decode(h.encode()))
        assertEquals(LabHistory(), LabHistory.decode("not json"))
        assertEquals(LabHistory(), LabHistory.decode(null))
    }

    @Test
    fun eachSiteRunsKeepEverySitesResults() {
        val many = (1..30).map { result("s$it", it % 7) }
        val h = LabHistory().add("p", LabRun(time = 1, sites = listOf(SiteBest("youtube", many.max(), many), SiteBest("x.org"))))
        val yt = h.of("p").single().sites.first()
        assertEquals(LabHistory.KEEP_RESULTS, yt.results.size)
        assertEquals(6, yt.results.first().ok, "best first")
        assertEquals(h, LabHistory.decode(h.encode()))
    }
}
