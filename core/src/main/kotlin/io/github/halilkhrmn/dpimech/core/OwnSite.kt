package io.github.halilkhrmn.dpimech.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * A site the user made (issue #52): a name and its domains, kept on the phone and offered with
 * the ready-made packs everywhere (profiles, the wizard, the Lab). No update of the shared
 * `domains.json` needed for one more site. Its probes are its first domains.
 */
@Serializable
data class OwnSite(val id: String, val name: String, val domains: List<String>) {
    fun toPack(): DomainPack? {
        val hosts = domains.mapNotNull(Hostlist::normalize).filter { '.' in it }.distinct()
        if (name.isBlank() || hosts.isEmpty() || !id.startsWith(ID_PREFIX)) return null
        return DomainPack(id, name.trim(), hosts, probes = hosts.take(MAX_PROBES))
    }

    companion object {
        const val ID_PREFIX = "own-"
        const val MAX_PROBES = 4
        const val MAX_DOMAINS = 200
        private val json = Json { ignoreUnknownKeys = true }

        /** A new site from what the user typed, or null if there is no name or no domain. */
        fun create(name: String, domainsText: String, id: String = ID_PREFIX + java.util.UUID.randomUUID().toString().take(8)): OwnSite? {
            val domains = Hostlist.parseInput(domainsText).take(MAX_DOMAINS)
            if (name.isBlank() || domains.isEmpty()) return null
            return OwnSite(id, name.trim().take(60), domains)
        }

        fun encode(sites: List<OwnSite>): String = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(serializer()), sites)

        /** A damaged or missing file is no sites, never a crash. */
        fun decode(text: String?): List<OwnSite> =
            text?.let { runCatching { json.decodeFromString(kotlinx.serialization.builtins.ListSerializer(serializer()), it) }.getOrNull() }.orEmpty()

        fun isOwn(packId: String) = packId.startsWith(ID_PREFIX)
    }
}
