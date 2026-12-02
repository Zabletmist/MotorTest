package com.motortest.core

/**
 * Un cable (o un terminal) identificado solo por su posición: A, B o C.
 *
 * El núcleo no sabe de colores. La interfaz decide cómo mostrarlos
 * (por ejemplo A = amarillo, B = verde, C = azul).
 */
enum class Cable { A, B, C }

/**
 * Una forma de conectar tres cables a los tres terminales de la controladora.
 *
 * Es una permutación: [enA], [enB] y [enC] son los cables que van a los
 * terminales A, B y C, y ninguno puede repetirse. Existen exactamente 6.
 */
data class Orden(val enA: Cable, val enB: Cable, val enC: Cable) {

    init {
        require(setOf(enA, enB, enC).size == 3) {
            "Un orden no puede repetir cables: $enA, $enB, $enC"
        }
    }

    /** Texto compacto, por ejemplo "ACB". Sirve para guardar y para mostrar. */
    val clave: String get() = "$enA$enB$enC"

    companion object {

        /** Los 6 órdenes posibles en orden alfabético: ABC, ACB, BAC, BCA, CAB, CBA. */
        val todos: List<Orden> = buildList {
            for (a in Cable.entries) {
                for (b in Cable.entries) {
                    for (c in Cable.entries) {
                        if (setOf(a, b, c).size == 3) add(Orden(a, b, c))
                    }
                }
            }
        }

        /** Cada cable en el terminal de su misma letra: ABC. */
        val directo: Orden = Orden(Cable.A, Cable.B, Cable.C)

        /**
         * Reconstruye un orden desde su [clave] (por ejemplo "BCA").
         *
         * @throws IllegalArgumentException si el texto no son tres letras A, B o C distintas.
         */
        fun desdeClave(clave: String): Orden {
            require(clave.length == 3) { "La clave debe tener 3 letras, pero es \"$clave\"" }
            val cables = clave.map { letra ->
                Cable.entries.firstOrNull { it.name == letra.toString() }
                    ?: throw IllegalArgumentException("Cable desconocido '$letra' en \"$clave\"")
            }
            return Orden(cables[0], cables[1], cables[2])
        }
    }
}
