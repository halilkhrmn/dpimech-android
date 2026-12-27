package io.github.halilkhrmn.dpimech.core

import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/** Opens the TCP connection to a site: directly, or through ciadpi. */
fun interface Connector {
    fun open(host: String, port: Int, timeoutMs: Int): Socket

    companion object {
        val DIRECT = Connector { host, port, timeout ->
            Socket().apply {
                connect(InetSocketAddress(host, port), timeout)
                soTimeout = timeout
            }
        }

        /** Through ciadpi; without a [resolver] ciadpi looks the name up with the phone's DNS. */
        fun socks(proxyPort: Int, resolver: SiteResolver? = null) = Connector { host, port, timeout ->
            val targets = resolver?.targets(host) ?: listOf(host)
            targets.dropLast(1).firstNotNullOfOrNull {
                try {
                    Socks5.connect(proxyPort, it, port, timeout)
                } catch (_: IOException) {
                    null
                }
            } ?: Socks5.connect(proxyPort, targets.last(), port, timeout)
        }
    }
}

/**
 * "Does the site open?" as on desktop (`health::site_opens`): an HTTPS request to `/` whose answer
 * starts arriving. A redirect counts: it already proves the TLS handshake got through. A DPI
 * reset, a timeout or a certificate error (block pages) counts as closed.
 */
class SiteCheck(
    private val tls: SSLSocketFactory = SSLSocketFactory.getDefault() as SSLSocketFactory,
    private val timeoutMs: Int = 5000,
    /** Some DPI boxes cut the connection after the first few kilobytes. */
    private val bodySample: Int = 16 * 1024,
) {
    fun opens(connector: Connector, host: String, port: Int = 443): Boolean = measure(connector, host, port) != null

    /**
     * Like [opens], but returns how long the connection and TLS handshake took (ms), the
     * "ping" of a site through the bypass; null when the site does not open.
     */
    fun measure(connector: Connector, host: String, port: Int = 443): Long? = try {
        val started = System.nanoTime()
        var handshake = 0L
        connector.open(host, port, timeoutMs).use { raw ->
            (tls.createSocket(raw, host, port, true) as SSLSocket).use { s ->
                s.sslParameters = s.sslParameters.apply { serverNames = listOf(SNIHostName(host)) }
                s.soTimeout = timeoutMs
                s.startHandshake()
                handshake = (System.nanoTime() - started) / 1_000_000
                s.getOutputStream().apply {
                    write(
                        "GET / HTTP/1.1\r\nHost: $host\r\nUser-Agent: $USER_AGENT\r\nAccept: */*\r\nConnection: close\r\n\r\n"
                            .toByteArray(),
                    )
                    flush()
                }
                val inp = s.getInputStream()
                val buf = ByteArray(4096)
                var read = 0
                var first = true
                while (read < bodySample) {
                    val n = inp.read(buf)
                    if (n < 0) break
                    if (first && !String(buf, 0, minOf(n, 5)).startsWith("HTTP/")) return null
                    first = false
                    read += n
                }
                if (read > 0) handshake else null
            }
        }
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    companion object {
        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0 Mobile Safari/537.36"
    }
}
