package io.github.el_ermitanho.eljuicio.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BitacoraTest {

    @Test
    fun lineaLegible() {
        val l = Bitacora.linea(
            0L, "MEDIDOR", "fin",
            linkedMapOf("resultado" to "detenido", "nivel" to -62.14, "nada" to null, "vacio" to "", "lista" to listOf("-60", "-61"), "texto" to "a | b\nc"),
        )
        val partes = l.split(" | ")
        assertEquals("MEDIDOR", partes[1])
        assertEquals("fin", partes[2])
        assertTrue(l, l.endsWith(" | resultado=detenido | nivel=-62,1 | lista=-60 -61 | texto=a / b ⏎ c"))
        assertFalse(l.contains("nada="))
        assertFalse(l.contains("vacio="))
    }

    @Test
    fun estadisticaDeSilencioTotal() {
        val e = Bitacora.Estadistica()
        repeat(30) { e.agregar(LevelMath.MIN_DB, LevelMath.MIN_DB, 1_600, 16_000, digital = true, silenciado = false, saturado = false) }
        val r = e.resumen()
        assertEquals("100 %", r["silencio_digital"])
        assertEquals("0 %", r["silenciado_por_android"])
        assertEquals(3.0, r["audio_s"] as Double, 1e-9)
        assertEquals(listOf("-100", "-100", "-100"), r["niveles_por_s"])
    }

    @Test
    fun estadisticaConVozYGrabacionLarga() {
        val e = Bitacora.Estadistica()
        // 10 min a 10 bloques/s: 600 segundos → se agrupa para no pasar de 120 valores.
        for (i in 0 until 6_000) e.agregar(if (i % 10 < 5) -30.0 else -60.0, -12.0, 4_410, 44_100, false, null, i == 0)
        val r = e.resumen()
        assertEquals("0 %", r["silencio_digital"])
        assertEquals("0 %", r["saturacion"]) // 1 de 6000 redondea a 0
        assertEquals(-12.0, r["pico_max_dbfs"] as Double, 1e-9)
        val clave = r.keys.first { it.startsWith("niveles_cada_") }
        assertEquals("niveles_cada_5s", clave)
        assertEquals(120, (r[clave] as List<*>).size)
    }

    @Test
    fun sinAudio() {
        assertEquals(mapOf("audio" to "no llegó audio"), Bitacora.Estadistica().resumen())
    }

    @Test
    fun ocultaTokensAunqueLaClaveNoLoDiga() {
        val pat = "abcdefghijklmnopqrstuvwxyz234567abcdefghijklmnopqrst" // 52, base32
        val l = Bitacora.linea(0L, "AZURE", "error", mapOf(
            "mensaje" to "fallo con $pat", "url" to "Authorization: Basic OnBhdHNlY3JldG8xMjM0NTY3OA==",
        ))
        assertFalse(l.contains(pat)); assertFalse(l.contains("OnBhdHNl"))
        assertTrue(l.contains("mensaje=fallo con ***"))
        assertEquals("proyecto Banco_de_Occidente #75779", Bitacora.ocultarSecretos("proyecto Banco_de_Occidente #75779"))
    }

    @Test
    fun elLogcatDeEnviarRegistroTambienSeTapa() {
        val pat = "abcdefghijklmnopqrstuvwxyz234567abcdefghijklmnopqrst" // 52, base32
        val logcat = "12-06 10:00:01.000 D/Red(123): intento con $pat y Authorization: Bearer abcdefghijklmnop12345678"
        val tapado = Bitacora.ocultarSecretos(logcat)
        assertFalse(tapado.contains(pat)); assertFalse(tapado.contains("abcdefghijklmnop12345678"))
        assertTrue(tapado.contains("intento con ***"))
        assertEquals("12-06 10:00:01.000 D/Red(123): conectado", Bitacora.ocultarSecretos("12-06 10:00:01.000 D/Red(123): conectado"))
    }

    @Test
    fun ocultaClavesDeGoogleYTokensLargosPeroNoHashes() {
        val google = "AIza" + "SyEJEMPLOfalso" + "x".repeat(21) // AIza + 35
        val largo = "A1b2C3d4E5A1b2C3d4E5A1b2C3d4E5A1b2C3d4E5A1b2C3d4E5A1b2C3d4E5A1b2C3d4E5A1b2C3d4E5wxyz" // 84 alfanuméricos
        assertEquals(39, google.length); assertEquals(84, largo.length)
        assertEquals("***", Bitacora.ocultarSecretos(google))
        assertEquals("***", Bitacora.ocultarSecretos(largo))
        assertEquals("clave=*** fin", Bitacora.ocultarSecretos("clave=$google fin"))
        val l = Bitacora.linea(0L, "GOOGLE", "error", mapOf("mensaje" to "falla con $google y despues $largo"))
        assertTrue(l.endsWith("mensaje=falla con *** y despues ***"))
        assertFalse(l.contains("AIza")); assertFalse(l.contains("A1b2C3d4E5"))
        // Lo que NO es un secreto debe quedar intacto.
        val sha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad" // hash en hex de 64 caracteres (El Mazo)
        assertEquals(64, sha256.length)
        for (limpio in listOf(
            sha256,
            "huella $sha256 verificada",
            "proyecto Banco_de_Occidente #75779 sumó 1234567890 en 2026-12-06 (v1.2.3)",
            "bearer corto",
            "Authorization: Bearer abc123",
            "Basic 1234",
            "código ABCD-EFGH-JKLM-NPQR",
            "AIza corta",
        )) assertEquals(limpio, Bitacora.ocultarSecretos(limpio))
    }
}
