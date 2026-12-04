package io.github.el_ermitanho.eljuicio.app.registro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import io.github.el_ermitanho.eljuicio.app.datos.Registro

/** «Enviar registro» desde el atajo del ícono (mantener presionado el ícono de la app). Sin pantalla propia. */
class EnviarRegistroActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Registro.iniciar(this)
        Registro.evento("REGISTRO", "enviar")
        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Registro de XX · El Juicio")
            putExtra(Intent.EXTRA_TEXT, Registro.textoParaEnviar())
        }
        try {
            startActivity(Intent.createChooser(enviar, "Enviar registro de El Juicio"))
        } catch (e: Exception) {
            Toast.makeText(this, "No hay una app para compartir texto.", Toast.LENGTH_LONG).show()
        }
        finish()
    }
}
