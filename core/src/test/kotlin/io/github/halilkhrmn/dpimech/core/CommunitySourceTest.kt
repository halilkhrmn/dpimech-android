package io.github.halilkhrmn.dpimech.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CommunitySourceTest {
    @Test
    fun choicesMapToTheirLists() {
        assertEquals(OnlineSource.BYEBYEDPI, OnlineSource.forChoice(OnlineSource.BYEBYEDPI_ID))
        assertEquals(OnlineSource.COMMUNITY, OnlineSource.forChoice(OnlineSource.MANAGER_ID))
        assertEquals(OnlineSource.BYEBYEDPI, OnlineSource.forChoice("something old"), "unknown values use the default")
        assertEquals("lists.example.org", OnlineSource.forChoice("https://lists.example.org/s.txt")?.origin)
        assertNull(OnlineSource.forChoice("content://com.android.providers/document/1"), "a file is read, not downloaded")
        assertTrue(OnlineSource.isFile("content://x/y"))
        assertEquals(OnlineSource.BYEBYEDPI_ID, AppSettings().communitySource, "ByeByeDPI's list is the default")
    }

    @Test
    fun ownAddressesAreChecked() {
        assertEquals("https://example.org/list.txt", OnlineSource.custom(" https://example.org/list.txt ")?.url)
        assertNull(OnlineSource.custom("http://example.org/list.txt"))
        assertNull(OnlineSource.custom("https://exa mple.org/list.txt"))
        assertNull(OnlineSource.custom("https://localhost/list.txt"))
    }
}
