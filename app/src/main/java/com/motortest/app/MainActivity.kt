package com.motortest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motortest.app.data.IntentoGuardado
import com.motortest.app.data.TrabajoGuardado
import com.motortest.app.data.TrabajoStore
import com.motortest.core.Combinacion
import com.motortest.core.Intento
import com.motortest.core.Planificador
import com.motortest.core.Resultado
import com.motortest.core.Trabajo
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = TrabajoStore(applicationContext)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MotorTestApp(store)
                }
            }
        }
    }
}

@Composable
private fun MotorTestApp(store: TrabajoStore) {
    var trabajos by remember { mutableStateOf(store.cargar()) }
    var trabajoSeleccionado by remember { mutableStateOf<String?>(null) }
    var mostrarNuevo by remember { mutableStateOf(false) }
    var nombreNuevo by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }
    var avisoSeguridad by remember { mutableStateOf<String?>(null) }

    fun guardar(nuevos: List<TrabajoGuardado>) {
        trabajos = nuevos
        store.guardar(nuevos)
    }

    val seleccionado = trabajos.firstOrNull { it.id == trabajoSeleccionado }
    val modelo = seleccionado?.let { it.aModelo() }
    val siguiente = modelo?.let { Planificador.siguiente(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("MotorTest", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Asistente para encontrar la conexión de un motor BLDC.")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("SEGURIDAD", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                Text("Desconecta la alimentación antes de cambiar cualquier cable. Sujeta el motor y mantén las manos alejadas de las partes móviles. Si vibra fuerte, se calienta o hace ruido anormal, detén la prueba y desconecta.")
            }
        }

        if (seleccionado == null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Trabajos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Button(onClick = { nombreNuevo = ""; mostrarNuevo = true }) { Text("Nuevo trabajo") }
            }
            if (trabajos.isEmpty()) {
                Text("Todavía no hay trabajos. Crea uno para comenzar.")
            }
            trabajos.sortedByDescending { it.creado }.forEach { trabajo ->
                val terminado = trabajo.intentos.any { it.resultado == Resultado.FUNCIONA.name }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(trabajo.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${trabajo.intentos.size} de 36 pruebas · ${if (terminado) "Encontrado" else "En curso"}")
                        Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(trabajo.creado)))
                        Button(onClick = { trabajoSeleccionado = trabajo.id }) { Text("Abrir trabajo") }
                    }
                }
            }
        } else if (seleccionado != null && modelo != null) {
            TextButton(onClick = { trabajoSeleccionado = null; observaciones = "" }) { Text("← Volver a trabajos") }
            Text(seleccionado.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${seleccionado.intentos.size} de 36 combinaciones probadas")

            when {
                modelo.terminado -> {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("COMBINACIÓN ENCONTRADA", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(modelo.combinacionExitosa?.clave ?: "", style = MaterialTheme.typography.headlineMedium)
                            Text("Guarda esta combinación. No es necesario seguir probando.")
                        }
                    }
                }
                siguiente == null -> {
                    Text("Se probaron las 36 combinaciones y ninguna funcionó. Revisa el cableado, los sensores y la compatibilidad del motor y la controladora.")
                }
                else -> {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("SIGUIENTE COMBINACIÓN", fontWeight = FontWeight.Bold)
                            Text(siguiente.clave, style = MaterialTheme.typography.displaySmall)
                            Text("Fases", fontWeight = FontWeight.SemiBold)
                            Text(mostrarOrden(siguiente.fases.clave))
                            Text("Sensores Hall", fontWeight = FontWeight.SemiBold)
                            Text(mostrarOrden(siguiente.hall.clave))
                        }
                    }
                    Text("Después de realizar la prueba, registra qué ocurrió:", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = observaciones,
                        onValueChange = { observaciones = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Observaciones (opcional)") },
                        minLines = 2,
                    )
                    Resultado.values().toList().chunked(2).forEach { fila ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            fila.forEach { resultado ->
                                OutlinedButton(
                                    onClick = {
                                        val actualizado = seleccionado.copy(
                                            intentos = seleccionado.intentos + IntentoGuardado(
                                                combinacion = siguiente.clave,
                                                resultado = resultado.name,
                                                observaciones = observaciones.trim(),
                                            ),
                                        )
                                        guardar(trabajos.map { if (it.id == actualizado.id) actualizado else it })
                                        observaciones = ""
                                        if (resultado.requiereDetener) {
                                            avisoSeguridad = "El resultado registrado (${resultadoTexto(resultado)}) requiere detener la prueba. Desconecta la alimentación y revisa el motor y la controladora antes de continuar."
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { Text(resultadoTexto(resultado)) }
                            }
                            if (fila.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            if (seleccionado.intentos.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Registro de pruebas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                seleccionado.intentos.forEachIndexed { index, intento ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${index + 1}. ${intento.combinacion} · ${resultadoTexto(runCatching { Resultado.valueOf(intento.resultado) }.getOrDefault(Resultado.NO_ARRANCA))}", fontWeight = FontWeight.SemiBold)
                            if (intento.observaciones.isNotBlank()) Text(intento.observaciones)
                        }
                    }
                }
            }
        }
    }

    if (mostrarNuevo) {
        AlertDialog(
            onDismissRequest = { mostrarNuevo = false },
            title = { Text("Nuevo trabajo") },
            text = {
                OutlinedTextField(
                    value = nombreNuevo,
                    onValueChange = { nombreNuevo = it },
                    label = { Text("Nombre o identificación del motor") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = nombreNuevo.isNotBlank(),
                    onClick = {
                        val nuevo = TrabajoGuardado(nombre = nombreNuevo.trim())
                        guardar(trabajos + nuevo)
                        trabajoSeleccionado = nuevo.id
                        mostrarNuevo = false
                    },
                ) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { mostrarNuevo = false }) { Text("Cancelar") } },
        )
    }

    avisoSeguridad?.let { mensaje ->
        AlertDialog(
            onDismissRequest = { avisoSeguridad = null },
            title = { Text("Detén la prueba") },
            text = { Text(mensaje) },
            confirmButton = { TextButton(onClick = { avisoSeguridad = null }) { Text("Entendido") } },
        )
    }
}

private fun TrabajoGuardado.aModelo(): Trabajo = Trabajo(
    nombre = nombre,
    intentos = intentos.map {
        Intento(
            combinacion = Combinacion.desdeClave(it.combinacion),
            resultado = Resultado.valueOf(it.resultado),
            observaciones = it.observaciones,
        )
    },
)

private fun mostrarOrden(clave: String): String =
    "Controladora A ← Motor ${clave[0]}\nControladora B ← Motor ${clave[1]}\nControladora C ← Motor ${clave[2]}"

private fun resultadoTexto(resultado: Resultado): String = when (resultado) {
    Resultado.FUNCIONA -> "Funciona"
    Resultado.GIRA_ATRAS -> "Gira al revés"
    Resultado.NO_ARRANCA -> "No arranca"
    Resultado.VIBRA -> "Vibra / da tirones"
    Resultado.POCA_FUERZA -> "Poca fuerza"
    Resultado.POCA_VELOCIDAD -> "Poca velocidad"
    Resultado.RUIDO -> "Ruido anormal"
    Resultado.CALIENTA -> "Se calienta"
}
