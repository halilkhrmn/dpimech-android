package io.github.halilkhrmn.dpimech.core

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.TrustManagerFactory
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * [DotClient] against a real TLS server on this machine: handshake, certificate name check,
 * framing, several queries on one connection.
 */
class DotTlsTest {
    private fun keystore(cn: String): File {
        val dir = Files.createTempDirectory("dot").toFile()
        val ks = File(dir, "ks.p12")
        val keytool = File(System.getProperty("java.home"), "bin/keytool").path
        val p = ProcessBuilder(
            keytool, "-genkeypair", "-alias", "k", "-keyalg", "EC", "-groupname", "secp256r1", "-dname", "CN=$cn",
            "-ext", "SAN=dns:$cn", "-validity", "2", "-storetype", "PKCS12", "-keystore", ks.path,
            "-storepass", "secret", "-keypass", "secret",
        ).redirectErrorStream(true).start()
        check(p.waitFor() == 0) { p.inputStream.readBytes().decodeToString() }
        return ks
    }

    private fun context(ks: File): SSLContext {
        val store = KeyStore.getInstance("PKCS12").apply { ks.inputStream().use { load(it, "secret".toCharArray()) } }
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(store, "secret".toCharArray()) }
        val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(store) }
        return SSLContext.getInstance("TLS").apply { init(kmf.keyManagers, tmf.trustManagers, null) }
    }

    private fun query(id: Int) = byteArrayOf((id shr 8).toByte(), id.toByte(), 1, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1, 'a'.code.toByte(), 0, 0, 1, 0, 1)

    /** Answers every framed query on a connection with the query itself, marked as a response. */
    private fun server(ctx: SSLContext): SSLServerSocket {
        val server = ctx.serverSocketFactory.createServerSocket(0) as SSLServerSocket
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val c = runCatching { server.accept() }.getOrNull() ?: break
                thread(isDaemon = true) {
                    c.use {
                        val inp = DataInputStream(it.getInputStream())
                        val out = DataOutputStream(it.getOutputStream())
                        while (true) {
                            val q = runCatching { DotClient.unframe(inp) }.getOrNull() ?: break
                            q[2] = (q[2].toInt() or 0x80).toByte()
                            out.write(DotClient.frame(q))
                            out.flush()
                        }
                    }
                }
            }
        }
        return server
    }

    @Test
    fun answersOverTlsOnOneConnection() {
        val ctx = context(keystore("localhost"))
        server(ctx).use { s ->
            val client = DotClient("localhost", s.localPort, sockets = ctx.socketFactory)
            repeat(3) { i ->
                val a = assertNotNull(client.resolve(query(100 + i)), "query $i")
                assertEquals(100 + i, DnsMessage.id(a))
            }
            assertEquals(3, client.answered.get())
            client.close()
        }
    }

    @Test
    fun aCertificateForAnotherNameIsRefused() {
        val ctx = context(keystore("other.example"))
        server(ctx).use { s ->
            val client = DotClient("localhost", s.localPort, sockets = ctx.socketFactory)
            assertNull(client.resolve(query(1)))
            assertEquals(1, client.failed.get())
        }
    }
}
