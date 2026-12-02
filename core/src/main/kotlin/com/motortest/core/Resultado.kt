package com.motortest.core

/**
 * Lo que pasó al probar una combinación.
 *
 * El núcleo no guarda textos para mostrar: la interfaz traduce cada valor con un `when`
 * exhaustivo, así que añadir un resultado nuevo obliga a actualizarla (si no, no compila).
 */
enum class Resultado(
    /** Solo el resultado exitoso cierra el trabajo. */
    val exitoso: Boolean = false,
    /** Si es true, la interfaz debe avisar de detener la prueba y desconectar. */
    val requiereDetener: Boolean = false,
) {
    FUNCIONA(exitoso = true),
    GIRA_ATRAS,
    NO_ARRANCA,

    /** Vibra o da tirones. Se trata como aviso de seguridad (resumen del proyecto, sección 7). */
    VIBRA(requiereDetener = true),
    POCA_FUERZA,
    POCA_VELOCIDAD,
    RUIDO(requiereDetener = true),

    /** Calentamiento o consumo excesivo. Aviso de seguridad (resumen del proyecto, sección 7). */
    CALIENTA(requiereDetener = true),
}
