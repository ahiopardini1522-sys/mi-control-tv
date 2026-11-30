package com.ahio.controltcl.net

import android.content.Context
import java.io.IOException
import java.math.BigInteger
import java.security.MessageDigest
import java.security.interfaces.RSAPublicKey
import javax.net.ssl.SSLSocket

class PairingException(msg: String) : Exception(msg)

/**
 * Emparejamiento (puerto 6467): la tele muestra un código de 6 caracteres
 * y el celular lo usa para demostrar que está frente a la pantalla.
 */
class PairingSession(private val ctx: Context, private val host: String) {
    private var socket: SSLSocket? = null

    /** Después de esto, la tele muestra el código en pantalla. */
    fun start() {
        socket = Tls.connect(ctx, host, 6467, 10_000)
        // PairingRequest
        send(Pb().msg(10, Pb().str(1, "atvremote").str(2, "Control TCL de Ahio")))
        expectOk()
        // PairingOption: código hexadecimal de 6, rol "entrada"
        send(Pb().msg(20, Pb().msg(1, encoding()).int(3, 1)))
        expectOk()
        // PairingConfiguration
        send(Pb().msg(30, Pb().msg(1, encoding()).int(2, 1)))
        expectOk()
    }

    fun finish(raw: String) {
        val code = raw.trim().uppercase()
        if (code.length != 6 || !code.all { it in "0123456789ABCDEF" }) {
            throw PairingException("El código tiene 6 caracteres: números y letras de la A a la F")
        }
        val s = socket ?: throw IOException("Se perdió la conexión de emparejamiento")
        val client = ClientCert.certificate(ctx).publicKey as RSAPublicKey
        val server = s.session.peerCertificates[0].publicKey as RSAPublicKey

        val md = MessageDigest.getInstance("SHA-256")
        md.update(unsigned(client.modulus))
        md.update(unsigned(client.publicExponent))
        md.update(unsigned(server.modulus))
        md.update(unsigned(server.publicExponent))
        md.update(hex(code.substring(2)))
        val hash = md.digest()

        if ((hash[0].toInt() and 0xFF) != code.substring(0, 2).toInt(16)) {
            throw PairingException("Ese código no coincide. Revisalo en la tele y probá de nuevo.")
        }
        // PairingSecret
        send(Pb().msg(40, Pb().bytes(1, hash)))
        expectOk()
        close()
    }

    fun close() {
        try {
            socket?.close()
        } catch (_: Exception) {
        }
        socket = null
    }

    private fun encoding() = Pb().int(1, 3).int(2, 6)

    private fun send(body: Pb) {
        val s = socket ?: throw IOException("Sin conexión")
        // protocol_version = 2, status = 200 (OK)
        val header = Pb().int(1, 2).int(2, 200).build()
        Frame.write(s.outputStream, header + body.build())
    }

    private fun expectOk() {
        val s = socket ?: throw IOException("Sin conexión")
        val m = PbMsg(Frame.read(s.inputStream))
        val status = m.int(2)
        if (status != 200L) throw IOException("la tele respondió con el estado $status")
    }

    private fun unsigned(n: BigInteger): ByteArray {
        val a = n.toByteArray()
        return if (a.size > 1 && a[0] == 0.toByte()) a.copyOfRange(1, a.size) else a
    }

    private fun hex(s: String): ByteArray =
        ByteArray(s.length / 2) { i -> s.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
}
