package com.motortest.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Persistencia local sencilla. No requiere internet ni dependencias externas. */
data class IntentoGuardado(
    val combinacion: String,
    val resultado: String,
    val observaciones: String = "",
)

data class TrabajoGuardado(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val creado: Long = System.currentTimeMillis(),
    val intentos: List<IntentoGuardado> = emptyList(),
)

class TrabajoStore(context: Context) {
    private val preferences = context.getSharedPreferences("motortest_datos", Context.MODE_PRIVATE)

    fun cargar(): List<TrabajoGuardado> {
        val raw = preferences.getString(KEY_TRABAJOS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val intentosJson = item.optJSONArray("intentos") ?: JSONArray()
                    val intentos = buildList {
                        for (j in 0 until intentosJson.length()) {
                            val intento = intentosJson.getJSONObject(j)
                            add(
                                IntentoGuardado(
                                    combinacion = intento.getString("combinacion"),
                                    resultado = intento.getString("resultado"),
                                    observaciones = intento.optString("observaciones"),
                                ),
                            )
                        }
                    }
                    add(
                        TrabajoGuardado(
                            id = item.getString("id"),
                            nombre = item.getString("nombre"),
                            creado = item.optLong("creado", 0L),
                            intentos = intentos,
                        ),
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun guardar(trabajos: List<TrabajoGuardado>) {
        val array = JSONArray()
        trabajos.forEach { trabajo ->
            val intentos = JSONArray()
            trabajo.intentos.forEach { intento ->
                intentos.put(
                    JSONObject()
                        .put("combinacion", intento.combinacion)
                        .put("resultado", intento.resultado)
                        .put("observaciones", intento.observaciones),
                )
            }
            array.put(
                JSONObject()
                    .put("id", trabajo.id)
                    .put("nombre", trabajo.nombre)
                    .put("creado", trabajo.creado)
                    .put("intentos", intentos),
            )
        }
        preferences.edit().putString(KEY_TRABAJOS, array.toString()).apply()
    }

    private companion object {
        const val KEY_TRABAJOS = "trabajos_json"
    }
}
