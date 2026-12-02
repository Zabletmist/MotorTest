package com.motortest.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TrabajoTest {

    private val primera = Combinacion.todas[0]
    private val segunda = Combinacion.todas[1]

    @Test
    fun `un trabajo nuevo no tiene intentos ni esta terminado`() {
        val trabajo = Trabajo("motor de prueba")
        assertTrue(trabajo.intentos.isEmpty())
        assertFalse(trabajo.terminado)
        assertNull(trabajo.combinacionExitosa)
    }

    @Test
    fun `registrar agrega el intento sin modificar el original`() {
        val original = Trabajo("motor")
        val nuevo = original.registrar(Intento(primera, Resultado.NO_ARRANCA, "ni un zumbido"))

        assertEquals(0, original.intentos.size)
        assertEquals(1, nuevo.intentos.size)
        assertEquals("ni un zumbido", nuevo.intentos.single().observaciones)
        assertEquals(setOf(primera), nuevo.probadas)
    }

    @Test
    fun `no permite repetir una combinacion en el mismo trabajo`() {
        val trabajo = Trabajo("motor").registrar(Intento(primera, Resultado.VIBRA))
        assertFailsWith<IllegalArgumentException> {
            trabajo.registrar(Intento(primera, Resultado.GIRA_ATRAS))
        }
    }

    @Test
    fun `un resultado exitoso termina el trabajo y guarda la combinacion`() {
        val trabajo = Trabajo("motor")
            .registrar(Intento(primera, Resultado.NO_ARRANCA))
            .registrar(Intento(segunda, Resultado.FUNCIONA))

        assertTrue(trabajo.terminado)
        assertEquals(segunda, trabajo.combinacionExitosa)
    }

    @Test
    fun `no permite registrar despues del exito`() {
        val trabajo = Trabajo("motor").registrar(Intento(primera, Resultado.FUNCIONA))
        assertFailsWith<IllegalStateException> {
            trabajo.registrar(Intento(segunda, Resultado.NO_ARRANCA))
        }
    }

    @Test
    fun `construir un trabajo con combinaciones repetidas falla`() {
        assertFailsWith<IllegalArgumentException> {
            Trabajo(
                "corrupto",
                listOf(Intento(primera, Resultado.VIBRA), Intento(primera, Resultado.RUIDO)),
            )
        }
    }

    @Test
    fun `solo FUNCIONA es un resultado exitoso`() {
        assertEquals(listOf(Resultado.FUNCIONA), Resultado.entries.filter { it.exitoso })
    }

    @Test
    fun `los resultados que piden detener la prueba son VIBRA, RUIDO y CALIENTA`() {
        assertEquals(
            setOf(Resultado.VIBRA, Resultado.RUIDO, Resultado.CALIENTA),
            Resultado.entries.filter { it.requiereDetener }.toSet(),
        )
    }
}
