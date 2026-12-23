package io.github.halilkhrmn.dpimech.core

/**
 * Which of the phone's real networks is in use, for Android 11 and older (newer versions tell the
 * app directly): a working one first, then as Android ranks them, Ethernet, Wi-Fi, mobile data.
 */
object NetworkChoice {
    data class Candidate(val transport: Transport, val validated: Boolean)

    private val RANK = listOf(Transport.ETHERNET, Transport.WIFI, Transport.CELLULAR, Transport.OTHER)

    fun <N> best(networks: Map<N, Candidate>): N? = networks.entries
        .minWithOrNull(compareBy({ !it.value.validated }, { RANK.indexOf(it.value.transport) }))
        ?.key
}
