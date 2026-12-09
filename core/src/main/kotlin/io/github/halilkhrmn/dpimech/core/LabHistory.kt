package io.github.halilkhrmn.dpimech.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * One finished Strategy Lab run (issue #52): when, on which network, with which sites, and its
 * best results, so they are still there after the app was closed.
 */
@Serializable
data class LabRun(
    /** Epoch ms when it finished. */
    val time: Long,
    /** [IspInfo.networkKey] or the provider's name, when known. */
    val network: String? = null,
    val packs: List<String> = emptyList(),
    val domains: List<String> = emptyList(),
    val baseline: LabResult? = null,
    /** Best first, at most [LabHistory.KEEP_RESULTS]. */
    val results: List<LabResult> = emptyList(),
    /** "Each site separately": the best strategy of every site (empty for a normal run). */
    val sites: List<SiteBest> = emptyList(),
) {
    val best: LabResult? get() = LabResult.best(results)
}

/**
 * One site's outcome in an "each site separately" run (#52): its best strategy (or none) and all
 * its results, best first, so another one can be picked (the best score is not always the one that
 * also plays video).
 */
@Serializable
data class SiteBest(val site: String, val best: LabResult? = null, val results: List<LabResult> = emptyList())

/** The last runs of each profile (by profile id), newest first; kept in one small file. */
@Serializable
data class LabHistory(val runs: Map<String, List<LabRun>> = emptyMap()) {
    fun of(profileId: String?): List<LabRun> = profileId?.let(runs::get).orEmpty()

    /** Adds [run] for [profileId], keeping the newest [KEEP_RUNS] and the best results of each. */
    fun add(profileId: String, run: LabRun): LabHistory {
        val trimmed = run.copy(
            results = run.results.sortedDescending().take(KEEP_RESULTS),
            sites = run.sites.map { it.copy(results = it.results.sortedDescending().take(KEEP_RESULTS)) },
        )
        return copy(runs = runs + (profileId to (listOf(trimmed) + of(profileId)).take(KEEP_RUNS)))
    }

    /** Forgets profiles that no longer exist. */
    fun only(profileIds: Set<String>): LabHistory = copy(runs = runs.filterKeys { it in profileIds })

    fun encode(): String = json.encodeToString(serializer(), this)

    companion object {
        const val KEEP_RUNS = 5
        const val KEEP_RESULTS = 20
        private val json = Json { ignoreUnknownKeys = true }

        /** A damaged or missing file is an empty history, never a crash. */
        fun decode(text: String?): LabHistory =
            text?.let { runCatching { json.decodeFromString(serializer(), it) }.getOrNull() } ?: LabHistory()
    }
}
