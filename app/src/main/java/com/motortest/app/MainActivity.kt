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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

private val VerdeMotor = Color(0xFF176B60)
private val VerdeSuave = Color(0xFFDCEFEA)
private val Fondo = Color(0xFFF4F7F6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = TrabajoStore(applicationContext)
        setContent {
            val esquema = lightColorScheme(
                primary = VerdeMotor,
                onPrimary = Color.White,
                primaryContainer = VerdeSuave,
                onPrimaryContainer = Color(0xFF103D37),
                secondary = Color(0xFF536B66),
                background = Fondo,
                surface = Color.White,
                error = Color(0xFFB3261E),
                errorContainer = Color(0xFFFCE8E6),
            )
            MaterialTheme(colorScheme = esquema) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MotorTestApp(store)
                }
            }
        }
    }
}

private data class ConfirmacionPrueba(
    val combinacionProbada: String,
    val resultado: Resultado,
    val siguiente: String?,
)

@Composable
private fun MotorTestApp(store: TrabajoStore) {
    var trabajos by remember { mutableStateOf(store.cargar()) }
    var trabajoSeleccionado by remember { mutableStateOf<String?>(null) }
    var mostrarNuevo by remember { mutableStateOf(false) }
    var motorNuevo by remember { mutableStateOf("") }
    var controladoraNueva by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf<ConfirmacionPrueba?>(null) }
    var confirmarDeshacer by remember { mutableStateOf(false) }
    var seguridadRevisadaTrabajoId by remember { mutableStateOf<String?>(null) }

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
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("MotorTest", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text("Asistente de conexión para motores BLDC", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
        }

        AvisoSeguridad()

        if (seleccionado == null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tus trabajos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Button(onClick = {
                    motorNuevo = ""
                    controladoraNueva = ""
                    mostrarNuevo = true
                }) { Text("Nuevo trabajo") }
            }
            if (trabajos.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Todavía no hay trabajos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Crea un trabajo para comenzar. No necesitas conocer el modelo del motor ni de la controladora.", color = MaterialTheme.colorScheme.secondary)
                        Button(onClick = { mostrarNuevo = true }) { Text("Comenzar") }
                    }
                }
            }
            trabajos.sortedByDescending { it.creado }.forEach { trabajo ->
                val terminado = trabajo.intentos.any { it.resultado == Resultado.FUNCIONA.name }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tituloTrabajo(trabajo), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(if (terminado) "Encontrado" else "En curso", color = if (terminado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                        }
                        if (trabajo.motor.isNotBlank()) Text("Motor: ${trabajo.motor}", style = MaterialTheme.typography.bodySmall)
                        if (trabajo.controladora.isNotBlank()) Text("Controladora: ${trabajo.controladora}", style = MaterialTheme.typography.bodySmall)
                        val progreso = combinacionesProbadas(trabajo)
                        Text("$progreso de 36 combinaciones", color = MaterialTheme.colorScheme.secondary)
                        LinearProgressIndicator(
                            progress = (progreso / 36f).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(trabajo.creado)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Button(onClick = { trabajoSeleccionado = trabajo.id }, modifier = Modifier.fillMaxWidth()) { Text("Abrir trabajo") }
                    }
                }
            }
        } else if (seleccionado != null && modelo != null) {
            TextButton(onClick = { trabajoSeleccionado = null; observaciones = ""; confirmacion = null }) { Text("← Todos los trabajos") }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tituloTrabajo(seleccionado), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                val detalles = listOfNotNull(
                    seleccionado.motor.takeIf { it.isNotBlank() }?.let { "Motor: $it" },
                    seleccionado.controladora.takeIf { it.isNotBlank() }?.let { "Controladora: $it" },
                )
                if (detalles.isNotEmpty()) Text(detalles.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                val progreso = combinacionesProbadas(seleccionado)
                Text("$progreso de 36 combinaciones probadas", color = MaterialTheme.colorScheme.secondary)
                LinearProgressIndicator(
                    progress = (progreso / 36f).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (seleccionado.intentos.isNotEmpty()) {
                OutlinedButton(
                    onClick = { confirmarDeshacer = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Deshacer último registro")
                }
            }

            val ultimoResultado = seleccionado.intentos.lastOrNull()?.resultado
                ?.let { runCatching { Resultado.valueOf(it) }.getOrNull() }
            val requiereRevision = ultimoResultado?.requiereDetener == true &&
                seguridadRevisadaTrabajoId != seleccionado.id

            when {
                requiereRevision -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("PRUEBA DETENIDA", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.ExtraBold)
                            Text("El último resultado fue: ${resultadoTexto(ultimoResultado!!)}. Desconecta la alimentación y revisa la causa. No se puede registrar otra combinación hasta confirmar que la revisión se realizó.")
                            Button(onClick = { seguridadRevisadaTrabajoId = seleccionado.id }) {
                                Text("He revisado la causa; continuar")
                            }
                        }
                    }
                }
                modelo.terminado -> {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("COMBINACIÓN ENCONTRADA", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Text(modelo.combinacionExitosa?.clave ?: "", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold)
                            Text("Guarda esta combinación. No es necesario seguir probando.")
                        }
                    }
                }
                siguiente == null -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Se completaron las 36 combinaciones", fontWeight = FontWeight.Bold)
                            Text("Ninguna funcionó. Revisa el cableado, los sensores y la compatibilidad del motor y la controladora.")
                        }
                    }
                }
                else -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("SIGUIENTE COMBINACIÓN", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(siguiente.clave, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("CABLES DE FASE", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Text(mostrarOrden(siguiente.fases.clave), style = MaterialTheme.typography.bodyLarge)
                            Text("SENSORES HALL", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Text(mostrarOrden(siguiente.hall.clave), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Text("¿Qué ocurrió al probar esta combinación?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Selecciona el comportamiento observado. La app registrará la prueba y te mostrará claramente qué sigue.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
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
                                        val probada = siguiente.clave
                                        val actualizado = seleccionado.copy(
                                            intentos = seleccionado.intentos + IntentoGuardado(
                                                combinacion = probada,
                                                resultado = resultado.name,
                                                observaciones = observaciones.trim(),
                                            ),
                                        )
                                        guardar(trabajos.map { if (it.id == actualizado.id) actualizado else it })
                                        if (resultado.requiereDetener) seguridadRevisadaTrabajoId = null
                                        observaciones = ""
                                        val proxima = Planificador.siguiente(actualizado.aModelo())?.clave
                                        confirmacion = ConfirmacionPrueba(probada, resultado, proxima)
                                    },
                                    modifier = Modifier.weight(1f).height(54.dp),
                                ) { Text(resultadoTexto(resultado), style = MaterialTheme.typography.labelLarge) }
                            }
                            if (fila.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            if (seleccionado.intentos.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Historial de pruebas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    seleccionado.intentos.forEachIndexed { index, intento ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Prueba ${index + 1} · ${intento.combinacion}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Text(resultadoTexto(runCatching { Resultado.valueOf(intento.resultado) }.getOrDefault(Resultado.NO_ARRANCA)), fontWeight = FontWeight.SemiBold)
                                if (intento.observaciones.isNotBlank()) Text(intento.observaciones, style = MaterialTheme.typography.bodySmall)
                            }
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Puedes empezar sin conocer los datos del equipo. Ambos campos son opcionales.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = motorNuevo,
                        onValueChange = { motorNuevo = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Datos del motor (opcional)") },
                        placeholder = { Text("Modelo, voltaje, referencia…") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = controladoraNueva,
                        onValueChange = { controladoraNueva = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Datos de la controladora (opcional)") },
                        placeholder = { Text("Modelo, referencia…") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val nuevo = TrabajoGuardado(
                            motor = motorNuevo.trim(),
                            controladora = controladoraNueva.trim(),
                        )
                        guardar(trabajos + nuevo)
                        trabajoSeleccionado = nuevo.id
                        mostrarNuevo = false
                    },
                ) { Text("Crear trabajo") }
            },
            dismissButton = { TextButton(onClick = { mostrarNuevo = false }) { Text("Cancelar") } },
        )
    }

    if (confirmarDeshacer && seleccionado != null) {
        val ultimo = seleccionado.intentos.lastOrNull()
        AlertDialog(
            onDismissRequest = { confirmarDeshacer = false },
            title = { Text("¿Deshacer el último registro?") },
            text = {
                if (ultimo != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Se eliminará únicamente el último intento:")
                        Text(ultimo.combinacion, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(resultadoTexto(runCatching { Resultado.valueOf(ultimo.resultado) }.getOrDefault(Resultado.NO_ARRANCA)))
                        Text("La combinación volverá a quedar disponible para probarse.")
                    }
                } else {
                    Text("No hay registros que deshacer.")
                }
            },
            confirmButton = {
                TextButton(
                    enabled = ultimo != null,
                    onClick = {
                        if (ultimo != null) {
                            val actualizado = seleccionado.copy(intentos = seleccionado.intentos.dropLast(1))
                            guardar(trabajos.map { if (it.id == actualizado.id) actualizado else it })
                            seguridadRevisadaTrabajoId = null
                            confirmacion = null
                        }
                        confirmarDeshacer = false
                    },
                ) { Text("Deshacer") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarDeshacer = false }) { Text("Conservar") }
            },
        )
    }

    confirmacion?.let { detalle ->
        AlertDialog(
            onDismissRequest = { confirmacion = null },
            title = { Text(if (detalle.resultado.requiereDetener) "Prueba registrada · Detén la prueba" else "Prueba registrada") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Combinación probada", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text(detalle.combinacionProbada, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Resultado: ${resultadoTexto(detalle.resultado)}", fontWeight = FontWeight.SemiBold)
                    if (detalle.resultado.requiereDetener) {
                        Text("Desconecta la alimentación y revisa el motor y la controladora. No cambies cables ni continúes hasta identificar la causa.", color = MaterialTheme.colorScheme.error)
                    } else if (detalle.resultado.exitoso) {
                        Text("Esta combinación funcionó. El trabajo queda terminado; no es necesario seguir probando.")
                    } else if (detalle.siguiente != null) {
                        Text("La siguiente combinación ya está preparada:", style = MaterialTheme.typography.bodyMedium)
                        Text(detalle.siguiente, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Antes de cambiar cables, desconecta la alimentación.")
                    } else {
                        Text("Se han probado las 36 combinaciones y no quedan más pruebas.")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { confirmacion = null }) {
                    Text(if (detalle.resultado.requiereDetener) "Entendido" else "Continuar")
                }
            },
        )
    }
}

@Composable
private fun AvisoSeguridad() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("SEGURIDAD", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge)
            Text(
                "Desconecta la alimentación antes de cambiar cables. Sujeta el motor y mantén las manos alejadas de las partes móviles. Ante vibración fuerte, calentamiento o ruido anormal, detén la prueba y desconecta.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun TrabajoGuardado.aModelo(): Trabajo = Trabajo(
    nombre = nombre.ifBlank { "Trabajo" },
    intentos = intentos.map {
        Intento(
            combinacion = Combinacion.desdeClave(it.combinacion),
            resultado = Resultado.valueOf(it.resultado),
            observaciones = it.observaciones,
        )
    },
)

private fun combinacionesProbadas(trabajo: TrabajoGuardado): Int =
    trabajo.intentos.map { it.combinacion }.distinct().size.coerceAtMost(36)

private fun tituloTrabajo(trabajo: TrabajoGuardado): String {
    if (trabajo.nombre.isNotBlank()) return trabajo.nombre
    val detalle = listOf(trabajo.motor, trabajo.controladora).filter { it.isNotBlank() }.joinToString(" · ")
    if (detalle.isNotBlank()) return detalle
    return "Trabajo · ${DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(trabajo.creado))}"
}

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
