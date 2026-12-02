package com.motortest.core

/**
 * Decide qué combinación proponer a continuación.
 *
 * Criterio actual (simple, a validar con datos reales):
 * 1. Primero las combinaciones favoritas, en el orden en que se guardaron.
 * 2. Después el barrido de las 36 ([Combinacion.todas]): con los Hall fijos se prueban
 *    los 6 órdenes de fases, y solo entonces se cambia el orden de los Hall.
 * Nunca se propone una combinación que ya se probó en el trabajo.
 */
object Planificador {

    /**
     * Todas las combinaciones en el orden en que se proponen: [favoritas] primero y luego el
     * barrido. No hay repetidas, así que siempre son 36.
     */
    fun secuencia(favoritas: List<Combinacion> = emptyList()): List<Combinacion> =
        (favoritas + Combinacion.todas).distinct()

    /**
     * La siguiente combinación a probar en [trabajo], o null si ya no hay nada que proponer
     * (porque el trabajo terminó con éxito o porque ya se probaron las 36).
     */
    fun siguiente(trabajo: Trabajo, favoritas: List<Combinacion> = emptyList()): Combinacion? {
        if (trabajo.terminado) return null
        val probadas = trabajo.probadas
        return secuencia(favoritas).firstOrNull { it !in probadas }
    }
}
