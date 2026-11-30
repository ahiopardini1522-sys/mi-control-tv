package com.ahio.controltcl.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahio.controltcl.K
import com.ahio.controltcl.Tv
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// ---------- Botón base: vibra al tocar y, si repeat = true, repite mientras lo mantenés ----------

@Composable
fun PadKey(
    modifier: Modifier = Modifier,
    color: Color = KeyBg,
    shape: Shape = RoundedCornerShape(18.dp),
    repeat: Boolean = false,
    onPress: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val press by rememberUpdatedState(onPress)
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier
            .clip(shape)
            .background(color)
            .background(if (pressed) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .pointerInput(repeat) {
                detectTapGestures(onPress = {
                    pressed = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    press()
                    val job = if (repeat) scope.launch {
                        delay(450)
                        while (isActive) {
                            press()
                            delay(130)
                        }
                    } else null
                    tryAwaitRelease()
                    job?.cancel()
                    pressed = false
                })
            },
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun IconKey(
    icon: ImageVector,
    desc: String,
    code: Int,
    size: Dp = 60.dp,
    color: Color = KeyBg,
    repeat: Boolean = false
) {
    PadKey(Modifier.size(size), color = color, shape = CircleShape, repeat = repeat, onPress = { Tv.key(code) }) {
        Icon(icon, contentDescription = desc, tint = TextMain, modifier = Modifier.size(size * 0.45f))
    }
}

@Composable
fun SymbolKey(
    symbol: String,
    code: Int,
    size: Dp = 56.dp,
    color: Color = KeyBg,
    fontSize: TextUnit = 20.sp,
    repeat: Boolean = false
) {
    PadKey(Modifier.size(size), color = color, shape = CircleShape, repeat = repeat, onPress = { Tv.key(code) }) {
        Text(symbol, color = TextMain, fontSize = fontSize)
    }
}

@Composable
fun LabelKey(label: String, code: Int, modifier: Modifier = Modifier, color: Color = KeyBg) {
    PadKey(modifier.height(46.dp), color = color, shape = RoundedCornerShape(23.dp), onPress = { Tv.key(code) }) {
        Text(label, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

// ---------- Pantalla principal ----------

@Composable
fun RemoteScreen(onChangeTv: () -> Unit) {
    var showNumbers by remember { mutableStateOf(false) }
    var showKeyboard by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header(onChangeTv)
        StatusBanner()
        Spacer(Modifier.height(14.dp))

        // Encender / entrada / ajustes / teclado
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SymbolKey("⏻", K.POWER, size = 60.dp, color = PowerRed, fontSize = 24.sp)
            LabelKey("Entrada", K.INPUT, Modifier.width(96.dp))
            IconKey(Icons.Filled.Settings, "Ajustes", K.SETTINGS)
            PadKey(Modifier.size(60.dp), shape = CircleShape, onPress = { showKeyboard = true }) {
                Text("⌨", color = TextMain, fontSize = 24.sp)
            }
        }

        Spacer(Modifier.height(22.dp))
        DPad()
        Spacer(Modifier.height(22.dp))

        // Atrás / inicio / menú
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            IconKey(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", K.BACK, size = 64.dp)
            IconKey(Icons.Filled.Home, "Inicio", K.HOME, size = 64.dp)
            IconKey(Icons.Filled.Menu, "Menú", K.MENU, size = 64.dp)
        }

        Spacer(Modifier.height(22.dp))

        // Volumen y canales
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Rocker("VOL", K.VOL_UP, K.VOL_DOWN)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SymbolKey(if (Tv.muted) "🔇" else "🔈", K.MUTE, size = 58.dp)
                LabelKey("Guía", K.GUIDE, Modifier.width(92.dp))
                LabelKey("Info", K.INFO, Modifier.width(92.dp))
            }
            Rocker("CH", K.CH_UP, K.CH_DOWN)
        }

        Spacer(Modifier.height(22.dp))

        // Multimedia
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SymbolKey("⏮︎", K.PREV, size = 52.dp, fontSize = 18.sp)
            SymbolKey("⏪︎", K.REWIND, size = 52.dp, fontSize = 18.sp, repeat = true)
            SymbolKey("⏯︎", K.PLAY_PAUSE, size = 60.dp, color = Accent, fontSize = 22.sp)
            SymbolKey("⏩︎", K.FFWD, size = 52.dp, fontSize = 18.sp, repeat = true)
            SymbolKey("⏭︎", K.NEXT, size = 52.dp, fontSize = 18.sp)
        }

        Spacer(Modifier.height(18.dp))

        // Botones de colores
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ColorKey(Color(0xFFE5484D), K.RED, Modifier.weight(1f))
            ColorKey(Color(0xFF3DD68C), K.GREEN, Modifier.weight(1f))
            ColorKey(Color(0xFFF5D90A), K.YELLOW, Modifier.weight(1f))
            ColorKey(Color(0xFF4F8CFF), K.BLUE, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))

        // Extras
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabelKey("TV", K.TV, Modifier.weight(1f))
            LabelKey("Subtít.", K.CAPTIONS, Modifier.weight(1f))
            LabelKey("Último", K.LAST_CHANNEL, Modifier.weight(1f))
            PadKey(
                Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(23.dp),
                onPress = { Tv.key(K.SEARCH) }
            ) {
                Icon(Icons.Filled.Search, "Buscar", tint = TextMain)
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabelKey("⏹︎ Stop", K.STOP, Modifier.weight(1f))
            LabelKey("🎤 Asistente", K.ASSIST, Modifier.weight(1.4f))
        }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { showNumbers = !showNumbers }) {
            Text(if (showNumbers) "Ocultar números" else "Mostrar números", color = Accent)
        }
        if (showNumbers) NumberPad()

        Spacer(Modifier.height(16.dp))
        AppsRow()
        Spacer(Modifier.height(30.dp))
    }

    if (showKeyboard) KeyboardDialog(onClose = { showKeyboard = false })
}

@Composable
private fun Header(onChangeTv: () -> Unit) {
    val dot = when (Tv.status) {
        Tv.Status.Connected -> Ok
        Tv.Status.Connecting, Tv.Status.Pairing -> Warn
        else -> PowerRed
    }
    val statusText = when (Tv.status) {
        Tv.Status.Connected ->
            if (Tv.volume >= 0) "Conectado · volumen ${Tv.volume}" + (if (Tv.muted) " (mudo)" else "")
            else "Conectado"
        Tv.Status.Connecting -> "Conectando…"
        Tv.Status.Pairing -> "Emparejando…"
        Tv.Status.Error -> "Desconectado"
        Tv.Status.Idle -> "Sin conectar"
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dot)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                Tv.tvName.ifEmpty { "Tele TCL" },
                color = TextMain,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(statusText, color = TextDim, style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = onChangeTv) { Text("Cambiar tele", color = Accent) }
    }
}

@Composable
private fun StatusBanner() {
    if (Tv.status != Tv.Status.Error || Tv.message.isEmpty()) return
    Column(
        Modifier
            .padding(top = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Panel)
            .padding(14.dp)
    ) {
        Text(Tv.message, color = TextMain, style = MaterialTheme.typography.bodyMedium)
        Row {
            TextButton(onClick = { Tv.reconnect() }) { Text("Reintentar", color = Accent) }
            TextButton(onClick = { Tv.pairAgain() }) { Text("Emparejar", color = Accent) }
        }
    }
}

@Composable
private fun DPad() {
    Box(
        Modifier
            .size(260.dp)
            .clip(CircleShape)
            .background(KeyBg)
    ) {
        val arrow = Modifier.size(86.dp)
        PadKey(arrow.align(Alignment.TopCenter), color = Color.Transparent, shape = CircleShape, repeat = true, onPress = { Tv.key(K.UP) }) {
            Icon(Icons.Filled.KeyboardArrowUp, "Arriba", tint = TextMain, modifier = Modifier.size(40.dp))
        }
        PadKey(arrow.align(Alignment.BottomCenter), color = Color.Transparent, shape = CircleShape, repeat = true, onPress = { Tv.key(K.DOWN) }) {
            Icon(Icons.Filled.KeyboardArrowDown, "Abajo", tint = TextMain, modifier = Modifier.size(40.dp))
        }
        PadKey(arrow.align(Alignment.CenterStart), color = Color.Transparent, shape = CircleShape, repeat = true, onPress = { Tv.key(K.LEFT) }) {
            Icon(Icons.Filled.KeyboardArrowLeft, "Izquierda", tint = TextMain, modifier = Modifier.size(40.dp))
        }
        PadKey(arrow.align(Alignment.CenterEnd), color = Color.Transparent, shape = CircleShape, repeat = true, onPress = { Tv.key(K.RIGHT) }) {
            Icon(Icons.Filled.KeyboardArrowRight, "Derecha", tint = TextMain, modifier = Modifier.size(40.dp))
        }
        PadKey(
            Modifier
                .size(100.dp)
                .align(Alignment.Center),
            color = KeyBg2,
            shape = CircleShape,
            onPress = { Tv.key(K.OK) }
        ) {
            Text("OK", color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Rocker(label: String, upCode: Int, downCode: Int) {
    Column(
        Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(38.dp))
            .background(KeyBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PadKey(Modifier.size(76.dp), color = Color.Transparent, shape = CircleShape, repeat = true, onPress = { Tv.key(upCode) }) {
            Text("+", color = TextMain, fontSize = 30.sp)
        }
        Text(label, color = TextDim, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        PadKey(Modifier.size(76.dp), color = Color.Transparent, shape = CircleShape, repeat = true, onPress = { Tv.key(downCode) }) {
            Text("−", color = TextMain, fontSize = 30.sp)
        }
    }
}

@Composable
private fun ColorKey(color: Color, code: Int, modifier: Modifier) {
    PadKey(modifier.height(30.dp), color = color, shape = RoundedCornerShape(15.dp), onPress = { Tv.key(code) }) {}
}

@Composable
private fun NumberPad() {
    val rows = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { n -> SymbolKey(n.toString(), K.digit(n), size = 64.dp, fontSize = 22.sp) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            SymbolKey("⌫", K.DEL, size = 64.dp, fontSize = 20.sp)
            SymbolKey("0", K.digit(0), size = 64.dp, fontSize = 22.sp)
            SymbolKey("↵", K.ENTER, size = 64.dp, fontSize = 22.sp)
        }
    }
}

private data class TvApp(val name: String, val color: Color, val link: String)

private val apps = listOf(
    TvApp("YouTube", Color(0xFFCC1F1F), "https://www.youtube.com"),
    TvApp("Netflix", Color(0xFF8E0E12), "https://www.netflix.com/title"),
    TvApp("Prime Video", Color(0xFF146EB4), "https://app.primevideo.com"),
    TvApp("Disney+", Color(0xFF113CCF), "https://www.disneyplus.com"),
    TvApp("Max", Color(0xFF2B2BD9), "https://play.max.com"),
    TvApp("Spotify", Color(0xFF1C9C4A), "spotify://"),
    TvApp("Play Store", Color(0xFF3B4252), "market://details?id=com.google.android.youtube.tv")
)

@Composable
private fun AppsRow() {
    Column(Modifier.fillMaxWidth()) {
        Text("Apps", color = TextMain, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            apps.forEach { app ->
                PadKey(
                    Modifier
                        .height(56.dp)
                        .width(120.dp),
                    color = app.color,
                    shape = RoundedCornerShape(16.dp),
                    onPress = { Tv.openApp(app.link) }
                ) {
                    Text(app.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }
    }
}
