package io.github.el_ermitanho.eljuicio.app.registro

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import io.github.el_ermitanho.eljuicio.app.datos.Registro

/** Arranca el registro apenas se crea el proceso (antes de pantallas y servicios), para no perder cierres inesperados. */
class RegistroInicio : ContentProvider() {
    override fun onCreate(): Boolean {
        context?.let { Registro.iniciar(it) }
        return true
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
