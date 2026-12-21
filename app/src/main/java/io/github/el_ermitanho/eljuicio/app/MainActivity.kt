package io.github.el_ermitanho.eljuicio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.el_ermitanho.eljuicio.app.ui.ElJuicioApp
import io.github.el_ermitanho.arcanos.ui.ArcanosTema
import io.github.el_ermitanho.arcanos.ui.arcanosFamiliasGoogle
import io.github.el_ermitanho.eljuicio.app.R

private val familias by lazy { arcanosFamiliasGoogle(R.array.arcanos_fuentes_certs) }

/** Única pantalla (Activity) de la app. Todo lo visible se dibuja con Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArcanosTema(familias = familias) {
                ElJuicioApp()
            }
        }
    }
}
