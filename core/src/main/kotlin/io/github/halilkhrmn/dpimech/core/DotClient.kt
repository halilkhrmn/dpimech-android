package io.github.halilkhrmn.dpimech.core

import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicLong
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * DNS over TLS (RFC 7858) to the user's own server (issue #52): each message with a two-byte
 * length on one kept TLS connection to [host]:[port], whose certificate must match [host].
 * DPIMech is outside the VPN, so the connection goes straight out. Like [DohClient] it rests a
 * while after failures in a row, so the network's own DNS takes over at once ([DnsChain]).
 */
class DotClient(
    val host: String,
    val port: Int = DEFAULT_PORT,
    private val transport: ((ByteArray) -> ByteArray)? = null,
    private val now: () -> Long = System::currentTimeMillis,
    /** Tests trust their own certificate through it; the app uses the system's trust. */
    private val sockets: SSLSocketFactory = SSLSocketFactory.getDefault() as SSLSocketFactory,
) : DnsUpstream {
    val answered = AtomicLong()
    val failed = AtomicLong()
    private var failures = 0
    private var restUntil = 0L
    private var socket: SSLSocket? = null

    override fun resolve(query: ByteArray): ByteArray? {
        if (!DnsMessage.isQuery(query)) return null
        synchronized(this) { if (now() < restUntil) return null }
        val answer = runCatching { (transport ?: ::exchange)(query) }.getOrNull()?.takeIf { it.size >= 12 }
        if (answer == null) {
            failed.incrementAndGet()
            synchronized(this) {
                if (++failures >= DohClient.MAX_FAILURES) {
                    restUntil = now() + DohClient.REST_MS
                    failures = 0
                }
            }
            return null
        }
        synchronized(this) { failures = 0 }
        answered.incrementAndGet()
        return DnsMessage.withId(answer, DnsMessage.id(query))
    }

    /** One query on the kept connection; a broken connection is opened again once. */
    @Synchronized
    private fun exchange(query: ByteArray): ByteArray {
        repeat(2) { attempt ->
            val s = socket ?: open().also { socket = it }
            try {
                val out = DataOutputStream(s.outputStream)
                out.write(frame(query))
                out.flush()
                return unframe(DataInputStream(s.inputStream))
            } catch (e: Exception) {
                runCatching { s.close() }
                socket = null
                if (attempt == 1) throw e
            }
        }
        error("unreachable")
    }

    private fun open(): SSLSocket {
        val s = sockets.createSocket() as SSLSocket
        s.soTimeout = TIMEOUT_MS
        // The certificate must be for [host] (as for HTTPS); the name also goes out as SNI.
        s.sslParameters = s.sslParameters.apply {
            endpointIdentificationAlgorithm = "HTTPS"
            serverNames = listOf(javax.net.ssl.SNIHostName(host))
        }
        s.connect(InetSocketAddress(host, port), TIMEOUT_MS)
        s.startHandshake()
        return s
    }

    fun close() {
        synchronized(this) {
            runCatching { socket?.close() }
            socket = null
        }
    }

    companion object {
        const val DEFAULT_PORT = 853
        private const val TIMEOUT_MS = 4000

        /** A DNS message as it goes over TCP/TLS: two-byte length, then the message. */
        fun frame(msg: ByteArray): ByteArray =
            byteArrayOf((msg.size ushr 8).toByte(), msg.size.toByte()) + msg

        fun unframe(input: DataInputStream): ByteArray {
            val len = input.readUnsignedShort()
            return ByteArray(len).also { input.readFully(it) }
        }

        /**
         * `tls://host[:port]` from [AppSettings.customDot], or null for anything else.
         */
        fun parse(setting: String): Pair<String, Int>? {
            if (!setting.startsWith(AppSettings.DOT_PREFIX)) return null
            val rest = setting.removePrefix(AppSettings.DOT_PREFIX)
            val host = rest.substringBefore(':')
            val port = rest.substringAfter(':', "").ifEmpty { DEFAULT_PORT.toString() }.toIntOrNull() ?: return null
            return host to port
        }
    }
}
