package com.androidaccelerator.p15.ch03

import java.net.InetAddress
import java.security.cert.X509Certificate
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate

/** Real TLS handshakes on this computer. All certificates are made here, and thrown away afterwards. */
class ProxyTest {
    private val officialRoot = HeldCertificate.Builder().commonName("Official Root").certificateAuthority(0).build()
    private val proxyRoot = HeldCertificate.Builder().commonName("Coffee Shop Proxy").certificateAuthority(0).build()

    private fun certificate(signer: HeldCertificate, key: HeldCertificate? = null) = HeldCertificate.Builder()
        .addSubjectAlternativeName("localhost").signedBy(signer).apply { key?.let { keyPair(it.keyPair) } }.build()

    private val bank = certificate(officialRoot)
    private val fake = certificate(proxyRoot)
    private var server = MockWebServer()

    private fun start(shown: HeldCertificate, root: HeldCertificate) {
        server.close(); server = MockWebServer()
        val certificates = HandshakeCertificates.Builder().heldCertificate(shown, root.certificate).build()
        server.useHttps(certificates.sslSocketFactory())
        server.enqueue(MockResponse(body = "balance: 42"))
        server.start()
    }
    @AfterTest fun stop() = server.close()

    private fun client(vararg trusted: X509Certificate, pinner: CertificatePinner = CertificatePinner.DEFAULT): OkHttpClient {
        val certificates = HandshakeCertificates.Builder().apply { trusted.forEach(::addTrustedCertificate) }.build()
        return OkHttpClient.Builder().sslSocketFactory(certificates.sslSocketFactory(), certificates.trustManager).certificatePinner(pinner)
            .dns { listOf(InetAddress.getByName(it)) } // One address only, or else the error of the last one hides the interesting one.
            .build()
    }
    private fun OkHttpClient.balance() = newCall(Request.Builder().url(server.url("/balance")).build()).execute().use { it.body.string() }

    @Test fun `the real bank`() {
        start(bank, officialRoot)
        assertEquals("balance: 42", client(officialRoot.certificate).balance())
    }

    @Test fun `a proxy that nobody trusts gets nothing`() {
        start(fake, proxyRoot)
        println("proxy, not trusted: " + assertFailsWith<SSLHandshakeException> { client(officialRoot.certificate).balance() }.message)
    }

    @Test fun `a proxy whose certificate was installed reads along`() {
        start(fake, proxyRoot)
        assertEquals("balance: 42", client(officialRoot.certificate, proxyRoot.certificate).balance())
    }

    @Test fun `a pin stops the installed proxy too`() {
        start(fake, proxyRoot)
        val pinner = CertificatePinner.Builder().add("localhost", CertificatePinner.pin(bank.certificate)).build()
        val pinned = client(officialRoot.certificate, proxyRoot.certificate, pinner = pinner)
        println("proxy, trusted, pinned: " + assertFailsWith<SSLPeerUnverifiedException> { pinned.balance() }.message)
    }

    @Test fun `renewed with the same key, the pin still fits`() {
        val renewed = certificate(officialRoot, key = bank)
        assertNotEquals(bank.certificate, renewed.certificate)
        assertEquals(CertificatePinner.pin(bank.certificate), CertificatePinner.pin(renewed.certificate))
        start(renewed, officialRoot)
        val pinner = CertificatePinner.Builder().add("localhost", CertificatePinner.pin(bank.certificate)).build()
        assertEquals("balance: 42", client(officialRoot.certificate, pinner = pinner).balance())
    }

    @Test fun `a new key locks out our own customers`() {
        start(certificate(officialRoot), officialRoot) // Our server, our CA, a perfectly good certificate.
        val pinner = CertificatePinner.Builder().add("localhost", CertificatePinner.pin(bank.certificate)).build()
        assertFailsWith<SSLPeerUnverifiedException> { client(officialRoot.certificate, pinner = pinner).balance() }
    }

    @Test fun `with a backup pin, the new key is fine`() {
        val inTheSafe = certificate(officialRoot)
        val pinner = CertificatePinner.Builder()
            .add("localhost", CertificatePinner.pin(bank.certificate), CertificatePinner.pin(inTheSafe.certificate))
            .build()
        start(inTheSafe, officialRoot)
        assertEquals("balance: 42", client(officialRoot.certificate, pinner = pinner).balance())
    }
}
