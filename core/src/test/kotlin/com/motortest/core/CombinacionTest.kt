package com.motortest.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CombinacionTest {

    @Test
    fun `hay exactamente 36 combinaciones distintas`() {
        assertEquals(36, Combinacion.todas.size)
        assertEquals(36, Combinacion.todas.toSet().size)
    }

    @Test
    fun `las primeras seis barren las fases con los Hall fijos`() {
        val primeras = Combinacion.todas.take(6)
        assertEquals(List(6) { Orden.directo }, primeras.map { it.hall })
        assertEquals(Orden.todos, primeras.map { it.fases })
    }

    @Test
    fun `cada tanda de seis mantiene fijo el orden de Hall`() {
        Combinacion.todas.chunked(6).forEachIndexed { indice, tanda ->
            assertEquals(List(6) { Orden.todos[indice] }, tanda.map { it.hall })
        }
    }

    @Test
    fun `la clave tiene formato fases-hall`() {
        val combinacion = Combinacion(Orden.desdeClave("ACB"), Orden.desdeClave("BCA"))
        assertEquals("ACB-BCA", combinacion.clave)
    }

    @Test
    fun `la clave se convierte de ida y vuelta para las 36`() {
        for (combinacion in Combinacion.todas) {
            assertEquals(combinacion, Combinacion.desdeClave(combinacion.clave))
        }
    }

    @Test
    fun `desdeClave rechaza formatos invalidos`() {
        val invalidas = listOf("", "ABC", "ABC-", "-ABC", "ABC-ABC-ABC", "ABC-ABD", "AAB-ABC")
        for (texto in invalidas) {
            assertFailsWith<IllegalArgumentException>("debía rechazar \"$texto\"") {
                Combinacion.desdeClave(texto)
            }
        }
    }
}
