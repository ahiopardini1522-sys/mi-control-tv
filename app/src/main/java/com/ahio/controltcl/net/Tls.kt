package com.ahio.controltcl.net

import android.content.Context
import android.util.Base64
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.ByteArrayInputStream
import java.math.BigInteger
import java.net.InetSocketAddress
import java.net.Socket
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * El certificado propio del celular. La tele lo recuerda al emparejar,
 * por eso se crea una sola vez y se guarda.
 */
object ClientCert {
    private var keyStore: KeyStore? = null
    private var cert: X509Certificate? = null

    @Synchronized
    fun keyStore(ctx: Context): KeyStore {
        load(ctx)
        return keyStore!!
    }

    @Synchronized
    fun certificate(ctx: Context): X509Certificate {
        load(ctx)
        return cert!!
    }

    private fun load(ctx: Context) {
        if (keyStore != null) return
        val prefs = ctx.getSharedPreferences("cert", Context.MODE_PRIVATE)
        val savedKey = prefs.getString("key", null)
        val savedCert = prefs.getString("cert", null)

        val key: PrivateKey
        val certificate: X509Certificate
        if (savedKey != null && savedCert != null) {
            key = KeyFactory.getInstance("RSA")
                .generatePrivate(PKCS8EncodedKeySpec(Base64.decode(savedKey, Base64.NO_WRAP)))
            certificate = CertificateFactory.getInstance("X.509")
                .generateCertificate(ByteArrayInputStream(Base64.decode(savedCert, Base64.NO_WRAP))) as X509Certificate
        } else {
            val kpg = KeyPairGenerator.getInstance("RSA")
            kpg.initialize(2048)
            val kp = kpg.generateKeyPair()
            val name = X500Name("CN=atvremote, O=Control TCL")
            val now = System.currentTimeMillis()
            val day = 86_400_000L
            val builder = JcaX509v3CertificateBuilder(
                name,
                BigInteger.valueOf(now),
                Date(now - day),
                Date(now + 20L * 365L * day),
                name,
                kp.public
            )
            val signer = JcaContentSignerBuilder("SHA256withRSA").build(kp.private)
            certificate = JcaX509CertificateConverter().getCertificate(builder.build(signer))
            key = kp.private
            prefs.edit()
                .putString("key", Base64.encodeToString(key.encoded, Base64.NO_WRAP))
                .putString("cert", Base64.encodeToString(certificate.encoded, Base64.NO_WRAP))
                .apply()
        }

        val ks = KeyStore.getInstance(KeyStore.getDefaultType())
        ks.load(null, null)
        ks.setKeyEntry("client", key, CharArray(0), arrayOf<Certificate>(certificate))
        keyStore = ks
        cert = certificate
    }
}

object Tls {
    private val trustAll = object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    }

    /** Abre una conexión segura con la tele usando el certificado del celular. */
    fun connect(ctx: Context, host: String, port: Int, timeoutMs: Int): SSLSocket {
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        kmf.init(ClientCert.keyStore(ctx), CharArray(0))
        val ssl = SSLContext.getInstance("TLS")
        ssl.init(kmf.keyManagers, arrayOf<TrustManager>(trustAll), SecureRandom())

        val raw = Socket()
        raw.connect(InetSocketAddress(host, port), timeoutMs)
        raw.tcpNoDelay = true
        val s = ssl.socketFactory.createSocket(raw, host, port, true) as SSLSocket
        s.soTimeout = timeoutMs
        s.startHandshake()
        return s
    }
}
