package com.ahio.controltcl

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ahio.controltcl.net.PairingException
import com.ahio.controltcl.net.PairingSession
import com.ahio.controltcl.net.RemoteSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import javax.net.ssl.SSLException

/** Todo el estado de la conexión con la tele. */
object Tv {
    enum class Status { Idle, Connecting, Connected, Pairing, Error }

    var status by mutableStateOf(Status.Idle)
        private set
    var message by mutableStateOf("")
        private set
    var tvName by mutableStateOf("")
        private set
    var volume by mutableStateOf(-1)
        private set
    var muted by mutableStateOf(false)
        private set
    var pairingOpen by mutableStateOf(false)
        private set
    var pairingMessage by mutableStateOf("")
        private set

    private lateinit var app: Context
    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Executors.newSingleThreadExecutor().asCoroutineDispatcher())

    @Volatile private var session: RemoteSession? = null
    @Volatile private var pairing: PairingSession? = null
    @Volatile private var targetHost = ""
    @Volatile private var targetName = ""

    fun init(ctx: Context) {
        if (!::app.isInitialized) app = ctx.applicationContext
    }

    private fun prefs() = app.getSharedPreferences("tv", Context.MODE_PRIVATE)

    fun savedTv(): Pair<String, String>? {
        val host = prefs().getString("host", null) ?: return null
        return host to (prefs().getString("name", null) ?: "Tele TCL")
    }

    private fun ui(block: () -> Unit) {
        main.post(block)
    }

    private val listener = object : RemoteSession.Listener {
        override fun onReady(s: RemoteSession) {
            ui {
                if (session === s) {
                    status = Status.Connected
                    message = ""
                }
            }
        }

        override fun onClosed(s: RemoteSession, error: Throwable?, neverReady: Boolean) {
            scope.launch {
                if (session !== s) return@launch
                session = null
                if (neverReady && error !is java.net.SocketTimeoutException) {
                    // La tele no nos reconoce todavía: hay que emparejar.
                    beginPairing()
                } else {
                    ui {
                        status = Status.Error
                        message = "Se cortó la conexión con la tele."
                    }
                }
            }
        }

        override fun onVolume(s: RemoteSession, level: Int, max: Int, muted: Boolean) {
            ui {
                volume = if (max > 0) level * 100 / max else level
                this@Tv.muted = muted
            }
        }
    }

    fun connect(host: String, name: String) {
        targetHost = host
        targetName = name
        prefs().edit().putString("host", host).putString("name", name).apply()
        ui {
            tvName = name
            status = Status.Connecting
            message = ""
        }
        scope.launch {
            session?.close()
            session = null
            try {
                session = RemoteSession(app, host, listener)
            } catch (e: SSLException) {
                beginPairing()
            } catch (e: Exception) {
                ui {
                    status = Status.Error
                    message = "No encuentro la tele. Fijate que esté prendida y en el mismo wifi que el celular."
                }
            }
        }
    }

    fun reconnect() {
        if (targetHost.isNotEmpty()) connect(targetHost, targetName)
        else savedTv()?.let { connect(it.first, it.second) }
    }

    /** Corre dentro de [scope]. */
    private fun beginPairing() {
        pairing?.close()
        pairing = null
        ui {
            status = Status.Pairing
            message = "Preparando el emparejamiento…"
        }
        try {
            val p = PairingSession(app, targetHost)
            p.start()
            pairing = p
            ui {
                pairingMessage = ""
                pairingOpen = true
            }
        } catch (e: Exception) {
            ui {
                status = Status.Error
                message = "No pude empezar el emparejamiento (${e.message ?: e.javaClass.simpleName})."
            }
        }
    }

    fun pairAgain() {
        scope.launch {
            session?.close()
            session = null
            beginPairing()
        }
    }

    fun submitCode(code: String) {
        ui { pairingMessage = "Verificando…" }
        scope.launch {
            val p = pairing ?: return@launch
            try {
                p.finish(code)
                pairing = null
                ui {
                    pairingOpen = false
                    pairingMessage = ""
                }
                connect(targetHost, targetName)
            } catch (e: PairingException) {
                ui { pairingMessage = e.message ?: "" }
            } catch (e: Exception) {
                p.close()
                pairing = null
                ui {
                    pairingOpen = false
                    status = Status.Error
                    message = "Falló el emparejamiento. Tocá «Emparejar» para probar otra vez."
                }
            }
        }
    }

    fun cancelPairing() {
        pairingOpen = false
        status = Status.Error
        message = "Emparejamiento cancelado."
        scope.launch {
            pairing?.close()
            pairing = null
        }
    }

    fun key(code: Int) {
        scope.launch {
            val s = session
            if (s == null) {
                ui { if (status == Status.Error || status == Status.Idle) reconnect() }
                return@launch
            }
            try {
                s.key(code)
            } catch (_: Exception) {
            }
        }
    }

    fun type(text: String) {
        scope.launch {
            val s = session ?: return@launch
            try {
                for (c in K.normalize(text)) {
                    val code = K.forChar(c) ?: continue
                    s.key(code)
                    Thread.sleep(40)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun openApp(link: String) {
        scope.launch {
            try {
                session?.appLink(link)
            } catch (_: Exception) {
            }
        }
    }
}
