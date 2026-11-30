@file:OptIn(ExperimentalMaterial3Api::class)

package com.ahio.controltcl.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahio.controltcl.K
import com.ahio.controltcl.Tv
import com.ahio.controltcl.net.TvDiscovery

@Composable
fun App() {
    val saved = remember { Tv.savedTv() }
    var onRemote by remember { mutableStateOf(saved != null) }

    LaunchedEffect(Unit) {
        if (saved != null) Tv.connect(saved.first, saved.second)
    }

    if (onRemote) {
        RemoteScreen(onChangeTv = { onRemote = false })
    } else {
        ConnectScreen(
            canGoBack = Tv.savedTv() != null,
            onBack = { onRemote = true },
            onChosen = { host, name ->
                Tv.connect(host, name)
                onRemote = true
            }
        )
    }

    if (Tv.pairingOpen) PairingDialog()
}

@Composable
fun ConnectScreen(canGoBack: Boolean, onBack: () -> Unit, onChosen: (String, String) -> Unit) {
    val ctx = LocalContext.current
    val found = remember { mutableStateListOf<Pair<String, String>>() }
    var ip by remember { mutableStateOf("") }

    BackHandler(enabled = canGoBack) { onBack() }

    DisposableEffect(Unit) {
        val d = TvDiscovery(ctx) { name, host ->
            if (found.none { it.second == host }) found.add(name to host)
        }
        d.start()
        onDispose { d.stop() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text("Control TCL", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextMain)
        Spacer(Modifier.height(6.dp))
        Text(
            "El celular y la tele tienen que estar en el mismo wifi.",
            color = TextDim,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(28.dp))
        Text("Teles encontradas", style = MaterialTheme.typography.titleMedium, color = TextMain)
        Spacer(Modifier.height(10.dp))

        if (found.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Buscando…", color = TextDim)
            }
        }
        found.forEach { (name, host) ->
            Card(
                onClick = { onChosen(host, name) },
                colors = CardDefaults.cardColors(containerColor = KeyBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(name, fontWeight = FontWeight.SemiBold, color = TextMain)
                    Text(host, color = TextDim, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Text("¿No aparece? Escribí la IP", style = MaterialTheme.typography.titleMedium, color = TextMain)
        Spacer(Modifier.height(4.dp))
        Text(
            "En la TCL: Ajustes → Red e Internet → tu wifi → Dirección IP",
            color = TextDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = ip,
            onValueChange = { ip = it.trim() },
            placeholder = { Text("Ej: 192.168.0.25") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { if (ip.isNotBlank()) onChosen(ip, "Tele TCL") }),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onChosen(ip, "Tele TCL") },
            enabled = ip.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) { Text("Conectar") }
    }
}

@Composable
fun PairingDialog() {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = {},
        containerColor = Panel,
        title = { Text("Emparejar con la tele") },
        text = {
            Column {
                Text(
                    "En la pantalla de la TCL apareció un código de 6 caracteres. Escribilo acá:",
                    color = TextDim
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = { v -> code = v.uppercase().filter { it.isLetterOrDigit() }.take(6) },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 28.sp,
                        letterSpacing = 6.sp,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Monospace,
                        color = TextMain
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (code.length == 6) Tv.submitCode(code) }),
                    modifier = Modifier.fillMaxWidth()
                )
                if (Tv.pairingMessage.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(Tv.pairingMessage, color = Warn, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { Tv.submitCode(code) }, enabled = code.length == 6) { Text("Emparejar") }
        },
        dismissButton = {
            TextButton(onClick = { Tv.cancelPairing() }) { Text("Cancelar") }
        }
    )
}

@Composable
fun KeyboardDialog(onClose: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val send: () -> Unit = {
        if (text.isNotEmpty()) {
            Tv.type(text)
            text = ""
        }
    }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Panel,
        title = { Text("Escribir en la tele") },
        text = {
            Column {
                Text(
                    "Primero elegí el buscador o el campo de texto en la tele. Las letras llegan en minúscula y sin tildes.",
                    color = TextDim,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    placeholder = { Text("Ej: alabanzas") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { Tv.key(K.SPACE) }) { Text("Espacio") }
                    OutlinedButton(onClick = { Tv.key(K.DEL) }) { Text("⌫") }
                    OutlinedButton(onClick = { Tv.key(K.ENTER) }) { Text("Enter") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { send() }, enabled = text.isNotEmpty()) { Text("Enviar") }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text("Cerrar") }
        }
    )
}
