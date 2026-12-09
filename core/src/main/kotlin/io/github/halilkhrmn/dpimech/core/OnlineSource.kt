package io.github.halilkhrmn.dpimech.core

/** A frequently updated community strategy list, fetched at runtime (never bundled). */
data class OnlineSource(
    /** What the user sees next to each strategy. */
    val label: String,
    /** Where the list comes from (credited in the UI). */
    val origin: String,
    val url: String,
) {
    companion object {
        /** ByeDPIManager's list (the only community list before 0.8.0). */
        val COMMUNITY = OnlineSource(
            label = "Community list",
            origin = "github.com/romanvht/ByeDPIManager",
            url = "https://raw.githubusercontent.com/romanvht/ByeDPIManager/main/proxytest/strategies.txt",
        )

        /** ByeByeDPI's own list, the default since issue #52 (same author and licence, GPL-3.0). */
        val BYEBYEDPI = OnlineSource(
            label = COMMUNITY.label,
            origin = "github.com/romanvht/ByeByeDPI",
            url = "https://raw.githubusercontent.com/romanvht/ByeByeDPI/master/app/src/main/assets/proxytest_strategies.list",
        )

        /** [AppSettings.communitySource] values; anything else is an own `https://` address or a file. */
        const val BYEBYEDPI_ID = "byebyedpi"
        const val MANAGER_ID = "byedpimanager"

        /** A file picked on the phone (a `content://` address, read again on each update). */
        fun isFile(choice: String) = choice.startsWith("content://")

        /** The list to download for [choice], or null for a file. */
        fun forChoice(choice: String): OnlineSource? = when {
            choice == MANAGER_ID -> COMMUNITY
            choice.startsWith("https://") -> custom(choice)
            isFile(choice) -> null
            else -> BYEBYEDPI
        }

        /** The user's own list address, or null when it is not an `https://host/...` address. */
        fun custom(url: String): OnlineSource? {
            val u = url.trim()
            if (!u.startsWith("https://") || u.length > 2000 || u.any { it.isWhitespace() }) return null
            val host = u.removePrefix("https://").substringBefore('/').substringBefore('?').substringBefore(':')
            if (Hostlist.normalize(host) == null || '.' !in host) return null
            return OnlineSource(COMMUNITY.label, host, u)
        }

        /**
         * Parses an args-per-line list into strategies named `#<line>`. Blank lines and `#`
         * comments are skipped.
         */
        fun parseArgsPerLine(text: String): List<StrategyEntry> =
            text.lines().mapIndexedNotNull { i, raw ->
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith('#')) null else StrategyEntry("#${i + 1}", line)
            }
    }
}
