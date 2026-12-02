package com.motortest.core

/** Una prueba hecha: qué combinación se probó, qué pasó y qué observó el mecánico. */
data class Intento(
    val combinacion: Combinacion,
    val resultado: Resultado,
    val observaciones: String = "",
)

/**
 * Una reparación: la secuencia de intentos sobre un mismo motor y controladora.
 *
 * Es inmutable: [registrar] devuelve un trabajo nuevo y deja el original intacto.
 * Garantiza que nunca se repite una combinación y que no se añaden intentos después del éxito.
 */
data class Trabajo(
    val nombre: String,
    val intentos: List<Intento> = emptyList(),
) {

    init {
        require(intentos.map { it.combinacion }.toSet().size == intentos.size) {
            "El trabajo \"$nombre\" tiene combinaciones repetidas"
        }
    }

    /** Combinaciones que ya se probaron en este trabajo. */
    val probadas: Set<Combinacion> get() = intentos.map { it.combinacion }.toSet()

    /** La combinación que funcionó, o null si todavía no se encontró. */
    val combinacionExitosa: Combinacion?
        get() = intentos.firstOrNull { it.resultado.exitoso }?.combinacion

    /** Un trabajo termina cuando se encuentra una combinación exitosa. */
    val terminado: Boolean get() = combinacionExitosa != null

    /**
     * Devuelve un trabajo nuevo con [intento] añadido al final.
     *
     * @throws IllegalStateException si el trabajo ya terminó.
     * @throws IllegalArgumentException si la combinación ya se probó en este trabajo.
     */
    fun registrar(intento: Intento): Trabajo {
        check(!terminado) { "El trabajo \"$nombre\" ya terminó" }
        require(intento.combinacion !in probadas) {
            "La combinación ${intento.combinacion.clave} ya se probó en este trabajo"
        }
        return copy(intentos = intentos + intento)
    }
}
