package com.motortest.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlanificadorTest {

    private val favoritaA = Combinacion.desdeClave("CBA-CBA")
    private val favoritaB = Combinacion.desdeClave("BAC-ACB")

    @Test
    fun `sin favoritas la secuencia es el barrido completo`() {
        assertEquals(Combinacion.todas, Planificador.secuencia())
    }

    @Test
    fun `las favoritas van primero y siguen siendo 36 sin repetir`() {
        val secuencia = Planificador.secuencia(listOf(favoritaA, favoritaB))

        assertEquals(listOf(favoritaA, favoritaB), secuencia.take(2))
        assertEquals(36, secuencia.size)
        assertEquals(36, secuencia.toSet().size)
    }

    @Test
    fun `una favorita repetida en la lista no duplica la secuencia`() {
        val secuencia = Planificador.secuencia(listOf(favoritaA, favoritaA))
        assertEquals(36, secuencia.size)
        assertEquals(favoritaA, secuencia.first())
    }

    @Test
    fun `en un trabajo nuevo propone la primera combinacion del barrido`() {
        assertEquals(Combinacion.todas.first(), Planificador.siguiente(Trabajo("motor")))
    }

    @Test
    fun `en un trabajo nuevo propone primero la favorita`() {
        assertEquals(favoritaA, Planificador.siguiente(Trabajo("motor"), listOf(favoritaA)))
    }

    @Test
    fun `salta las combinaciones ya probadas`() {
        val trabajo = Trabajo("motor")
            .registrar(Intento(Combinacion.todas[0], Resultado.NO_ARRANCA))
            .registrar(Intento(Combinacion.todas[1], Resultado.VIBRA))

        assertEquals(Combinacion.todas[2], Planificador.siguiente(trabajo))
    }

    @Test
    fun `salta una favorita que ya se probo`() {
        val trabajo = Trabajo("motor").registrar(Intento(favoritaA, Resultado.GIRA_ATRAS))
        assertEquals(favoritaB, Planificador.siguiente(trabajo, listOf(favoritaA, favoritaB)))
    }

    @Test
    fun `no propone nada cuando el trabajo ya termino`() {
        val trabajo = Trabajo("motor").registrar(Intento(Combinacion.todas[0], Resultado.FUNCIONA))
        assertNull(Planificador.siguiente(trabajo))
    }

    @Test
    fun `no propone nada cuando ya se probaron las 36 sin exito`() {
        val agotado = Combinacion.todas.fold(Trabajo("motor")) { trabajo, combinacion ->
            trabajo.registrar(Intento(combinacion, Resultado.NO_ARRANCA))
        }
        assertNull(Planificador.siguiente(agotado))
    }

    @Test
    fun `recorrer la secuencia completa prueba las 36 una sola vez`() {
        var trabajo = Trabajo("motor")
        val propuestas = mutableListOf<Combinacion>()
        while (true) {
            val siguiente = Planificador.siguiente(trabajo, listOf(favoritaA)) ?: break
            propuestas += siguiente
            trabajo = trabajo.registrar(Intento(siguiente, Resultado.POCA_FUERZA))
        }
        assertEquals(36, propuestas.size)
        assertEquals(36, propuestas.toSet().size)
    }
}
