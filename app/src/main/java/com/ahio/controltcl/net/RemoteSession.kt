package com.ahio.controltcl.net

import android.content.Context
import android.os.Build
import javax.net.ssl.SSLSocket
import kotlin.concurrent.thread

/** Conexión del control remoto (puerto 6466). */
class RemoteSession(ctx: Context, host: String, private val listener: Listener) {

    interface Listener {
        fun onReady(s: RemoteSession)
        fun onClosed(s: RemoteSession, error: Throwable?, neverReady: Boolean)
        fun onVolume(s: RemoteSession, level: Int, max: Int, muted: Boolean)
    }

    private val socket: SSLSocket = Tls.connect(ctx, host, 6466, 8_000)
    private val out = socket.outputStream
    private val input = socket.inputStream

    @Volatile
    private var closed = false

    @Volatile
    private var ready = false

    init {
        // La tele manda un "ping" cada pocos segundos; si pasan 25 s sin nada, se cortó.
        socket.soTimeout = 25_000
        thread(name = "tv-remote", isDaemon = true) { readLoop() }
    }

    private fun readLoop() {
        var error: Throwable? = null
        try {
            while (!closed) handle(PbMsg(Frame.read(input)))
        } catch (e: Throwable) {
            error = e
        }
        val wasClosed = closed
        close()
        if (!wasClosed) listener.onClosed(this, error, !ready)
    }

    private fun handle(m: PbMsg) {
        when {
            m.has(1) -> { // RemoteConfigure
                val info = Pb()
                    .str(1, Build.MODEL)
                    .str(2, Build.MANUFACTURER)
                    .int(3, 1)
                    .str(4, "1")
                    .str(5, "atvremote")
                    .str(6, "1.0.0")
                send(Pb().msg(1, Pb().int(1, 622).msg(2, info)))
                if (!ready) {
                    ready = true
                    listener.onReady(this)
                }
            }
            m.has(2) -> send(Pb().msg(2, Pb().int(1, 622))) // RemoteSetActive
            m.has(8) -> { // Ping -> Pong
                val v = m.msg(8)?.int(1) ?: 0L
                send(Pb().msg(9, Pb().int(1, v.toInt())))
            }
            m.has(50) -> { // Volumen
                val v = m.msg(50) ?: return
                listener.onVolume(this, v.int(7).toInt(), v.int(6).toInt(), v.int(8) != 0L)
            }
        }
    }

    @Synchronized
    private fun send(p: Pb) {
        Frame.write(out, p.build())
    }

    /** direction: 1 = empieza a mantener, 2 = suelta, 3 = toque corto */
    fun key(code: Int, direction: Int = 3) {
        send(Pb().msg(10, Pb().int(1, code).int(2, direction)))
    }

    fun appLink(url: String) {
        send(Pb().msg(90, Pb().str(1, url)))
    }

    fun close() {
        closed = true
        try {
            socket.close()
        } catch (_: Exception) {
        }
    }
}
