package com.motortest.core

/**
 * Una conexión completa entre el motor y la controladora:
 * el orden de los 3 cables gruesos ([fases]) y el de los 3 cables finos ([hall]).
 */
data class Combinacion(val fases: Orden, val hall: Orden) {

    /** Texto compacto "fases-hall", por ejemplo "ABC-BCA". */
    val clave: String get() = "${fases.clave}-${hall.clave}"

    companion object {

        /**
         * Las 36 combinaciones (6 órdenes de fases x 6 órdenes de Hall), ya en orden de barrido:
         * primero las 6 de fases con los Hall fijos en ABC, luego las 6 con el siguiente
         * orden de Hall, y así hasta completar los 6.
         */
        val todas: List<Combinacion> = Orden.todos.flatMap { hall ->
            Orden.todos.map { fases -> Combinacion(fases, hall) }
        }

        /**
         * Reconstruye una combinación desde su [clave] (por ejemplo "ABC-BCA").
         *
         * @throws IllegalArgumentException si el formato no es "fases-hall" con claves válidas.
         */
        fun desdeClave(clave: String): Combinacion {
            val partes = clave.split("-")
            require(partes.size == 2) { "La clave debe tener el formato \"ABC-ABC\", pero es \"$clave\"" }
            return Combinacion(Orden.desdeClave(partes[0]), Orden.desdeClave(partes[1]))
        }
    }
}
