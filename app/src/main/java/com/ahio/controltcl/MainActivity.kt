package com.ahio.controltcl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ahio.controltcl.ui.App
import com.ahio.controltcl.ui.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Tv.init(applicationContext)
        setContent {
            AppTheme { App() }
        }
    }

    override fun onResume() {
        super.onResume()
        // Al volver a la app, si se había cortado, reconecta sola.
        if (Tv.status == Tv.Status.Error && Tv.savedTv() != null && !Tv.pairingOpen) Tv.reconnect()
    }
}
