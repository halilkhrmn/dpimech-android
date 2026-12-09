package io.github.halilkhrmn.dpimech.data

import io.github.halilkhrmn.dpimech.core.DomainPack
import io.github.halilkhrmn.dpimech.core.OwnSite
import io.github.halilkhrmn.dpimech.engine.EngineLog
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The user's own sites (issue #52), in `files/own-sites.json`, app-wide: the site picker shows
 * them next to the ready-made packs, and [DomainPack.byId] finds them for profiles and the engine.
 */
object OwnSites {
    private var file: File? = null
    private val state = MutableStateFlow<List<OwnSite>>(emptyList())
    val flow: StateFlow<List<OwnSite>> = state.asStateFlow()

    @Synchronized
    fun init(filesDir: File) {
        if (file != null) return
        val f = File(filesDir, "own-sites.json")
        file = f
        set(OwnSite.decode(runCatching { f.readText() }.getOrNull()), save = false)
    }

    /** Adds [site], or replaces the one with its id. */
    fun save(site: OwnSite) = set(state.value.filterNot { it.id == site.id } + site)

    fun remove(id: String) = set(state.value.filterNot { it.id == id })

    @Synchronized
    private fun set(sites: List<OwnSite>, save: Boolean = true) {
        DomainPack.useOwn(sites)
        state.value = sites
        if (save) runCatching { file?.writeText(OwnSite.encode(sites)) }.onFailure { EngineLog.add("own sites not saved: $it") }
    }
}
