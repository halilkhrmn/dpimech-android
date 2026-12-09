package io.github.halilkhrmn.dpimech.data

import io.github.halilkhrmn.dpimech.core.DomainPack
import io.github.halilkhrmn.dpimech.core.LabResult
import io.github.halilkhrmn.dpimech.core.OnlineSource
import io.github.halilkhrmn.dpimech.core.StrategyEntry
import io.github.halilkhrmn.dpimech.core.StrategyFile
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/** A strategy and where it came from (shown next to it, community lists are credited). */
data class StrategyOption(val entry: StrategyEntry, val source: String, val origin: String = "")

/**
 * The standard set from the desktop repository's `default.json` (newest copy cached, the
 * built-in one as fallback) plus the community list, and the site packs from the same
 * repository's `domains.json`. Downloads are plain data, never code.
 */
class StrategyRepository(dir: File) {
    private val standardCache = File(dir, "strategies.json")
    private val communityCache = File(dir, "community.txt")
    /** Where [communityCache] came from (shown next to its strategies). */
    private val communityOrigin = File(dir, "community.origin")
    private val packsCache = File(dir, "domains.json")
    private val state = MutableStateFlow(load())
    val options: StateFlow<List<StrategyOption>> = state.asStateFlow()
    private val updated = MutableStateFlow(lastDownload())

    /** When the lists were last downloaded (epoch ms), or null if only the built-in copy is used. */
    val lastUpdated: StateFlow<Long?> = updated.asStateFlow()

    private fun lastDownload(): Long? =
        listOf(standardCache, communityCache, packsCache).filter { it.exists() }.maxOfOrNull { it.lastModified() }

    private fun load(): List<StrategyOption> {
        packsCache.takeIf { it.exists() }?.let { DomainPack.parse(it.readText()).getOrNull() }?.let(DomainPack::use)
        val standard = standardCache.takeIf { it.exists() }
            ?.let { StrategyFile.parse(it.readText()).getOrNull() }
            ?: StrategyFile.embedded
        val community = communityCache.takeIf { it.exists() }
            ?.let { OnlineSource.parseArgsPerLine(it.readText()) }.orEmpty()
        val origin = runCatching { communityOrigin.readText().trim() }.getOrNull()?.ifEmpty { null } ?: OnlineSource.COMMUNITY.origin
        return standard.byeDpi.map { StrategyOption(it, LabResult.STANDARD_SET) } +
            community.map { StrategyOption(it, OnlineSource.COMMUNITY.label, origin) }
    }

    /**
     * Fetches the lists and the site packs; keeps the old copies when a download fails. Returns
     * failures. The community list comes from [communitySource] ([OnlineSource.forChoice]); a
     * picked file is read again through [readFile].
     */
    suspend fun refresh(
        communitySource: String = OnlineSource.BYEBYEDPI_ID,
        readFile: (String) -> String? = { null },
    ): List<String> = withContext(Dispatchers.IO) {
        val errors = mutableListOf<String>()
        runCatching {
            val text = download(StrategyFile.URL)
            StrategyFile.parse(text).getOrThrow()
            standardCache.writeText(text)
        }.onFailure { errors += "${LabResult.STANDARD_SET}: ${it.message}" }
        runCatching {
            val src = OnlineSource.forChoice(communitySource)
            val text = if (src == null) {
                readFile(communitySource)?.takeIf { it.length <= MAX_SIZE } ?: throw IOException(FILE_UNREADABLE)
            } else {
                download(src.url)
            }
            require(OnlineSource.parseArgsPerLine(text).isNotEmpty()) { "empty list" }
            communityCache.writeText(text)
            communityOrigin.writeText(src?.origin ?: FILE_ORIGIN)
        }.onFailure { errors += "${OnlineSource.COMMUNITY.label}: ${it.message}" }
        runCatching {
            val text = download(DomainPack.URL)
            DomainPack.parse(text).getOrThrow()
            packsCache.writeText(text)
        }.onFailure { errors += "site packs: ${it.message}" }
        state.value = load()
        updated.value = lastDownload()
        errors
    }

    private fun download(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000
        try {
            if (conn.responseCode != 200) throw IOException("HTTP ${conn.responseCode}")
            val bytes = conn.inputStream.use { it.readNBytesCompat(MAX_SIZE + 1) }
            if (bytes.size > MAX_SIZE) throw IOException("file too large")
            return bytes.decodeToString()
        } finally {
            conn.disconnect()
        }
    }

    private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (out.size() < limit) {
            val n = read(buf, 0, minOf(buf.size, limit - out.size()))
            if (n < 0) break
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }

    companion object {
        private const val MAX_SIZE = 512 * 1024

        /** Error for a picked list file that was moved or deleted; the app shows it in the user's language. */
        const val FILE_UNREADABLE = "community-file-unreadable"

        /** Origin shown for a list read from a file on the phone. */
        const val FILE_ORIGIN = "file"
    }
}
