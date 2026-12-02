package com.motortest.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OrdenTest {

    @Test
    fun `hay exactamente seis ordenes distintos`() {
        assertEquals(6, Orden.todos.size)
        assertEquals(6, Orden.todos.toSet().size)
    }

    @Test
    fun `los ordenes salen en orden alfabetico`() {
        assertEquals(
            listOf("ABC", "ACB", "BAC", "BCA", "CAB", "CBA"),
            Orden.todos.map { it.clave },
        )
    }

    @Test
    fun `el orden directo es ABC y va primero`() {
        assertEquals("ABC", Orden.directo.clave)
        assertEquals(Orden.directo, Orden.todos.first())
    }

    @Test
    fun `no permite repetir cables`() {
        assertFailsWith<IllegalArgumentException> { Orden(Cable.A, Cable.A, Cable.B) }
    }

    @Test
    fun `la clave se convierte de ida y vuelta`() {
        for (orden in Orden.todos) {
            assertEquals(orden, Orden.desdeClave(orden.clave))
        }
    }

    @Test
    fun `desdeClave rechaza texto invalido`() {
        val invalidas = listOf("", "AB", "ABCD", "ABD", "AAB", "abc", "A-B")
        for (texto in invalidas) {
            assertFailsWith<IllegalArgumentException>("debía rechazar \"$texto\"") {
                Orden.desdeClave(texto)
            }
        }
    }
}
