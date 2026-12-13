# MotorTest

App Android para ayudar a encontrar la combinación correcta de cables entre un motor BLDC y su controladora cuando se desconoce la configuración.

El mecánico prueba combinaciones una a una; la app propone la siguiente sin repetir, registra qué pasó y guarda la combinación que funcionó. Todo funciona sin internet.

## Versión 0.2.1

- Crear trabajos sin introducir un nombre ni conocer el modelo del equipo.
- Guardar, de forma opcional, datos identificativos del motor y de la controladora.
- Confirmar cada intento mostrando la combinación probada, el resultado y la siguiente combinación antes de continuar.
- Deshacer el último registro, con confirmación, si se seleccionó un resultado por error.
- Mostrar el avance de combinaciones únicas probadas sobre 36.
- Bloquear nuevas pruebas después de vibración, ruido anormal o calentamiento hasta confirmar que se revisó la causa.
- Interfaz reorganizada para distinguir mejor la seguridad, la combinación actual, las acciones y el historial.
- Los trabajos creados con la versión 0.2.0 conservan sus datos; los campos nuevos se cargan vacíos cuando no existen.

## Seguridad

> **Importante.** Desconecta la alimentación antes de cambiar cualquier cable. Sujeta el motor y mantén las manos alejadas de las partes móviles. Ante vibración fuerte, calentamiento o ruido anormal, detén la prueba y desconecta. No continúes hasta revisar la causa.

Una combinación incorrecta puede dañar la controladora o el motor. Vigila también el consumo y el comportamiento del motor durante cada prueba.

## Cómo se conecta: 6 cables, 36 combinaciones

| Grupo | Cables | Órdenes posibles |
|---|---|---|
| Fases del motor | 3 gruesos | 6 |
| Sensores Hall | 3 finos | 6 |

6 × 6 = **36 combinaciones**. El código identifica los cables por posición (A, B, C); no presupone colores.

### Orden en que se proponen

1. Las **favoritas** (combinaciones que el mecánico ya conoce), primero.
2. El **barrido**: con los Hall fijos se prueban los 6 órdenes de fases; si ninguno sirve, se cambia el orden de los Hall y se repite.

> Este orden es una hipótesis que debe validarse con pruebas reales. El registro de trabajos permite evaluar si conviene modificarlo.

## Estructura

```
core/   Kotlin puro (JVM). Toda la lógica. Sin Android. Con pruebas.
app/    Android (Jetpack Compose). Interfaz y acceso al almacenamiento.
```

**Regla de oro:** `core` nunca depende de `app` ni de Android. Todo lo que se pueda decidir sin pantalla va en `core`, donde se prueba de forma automática.

### Piezas de `core`

| Archivo | Qué hace |
|---|---|
| `Orden.kt` | `Cable` (A, B, C) y `Orden`: una de las 6 formas de conectar 3 cables. |
| `Combinacion.kt` | Orden de fases + orden de Hall. Las 36 en orden de barrido. |
| `Resultado.kt` | Qué pasó al probar (funciona, gira atrás, no arranca, vibra, etc.). |
| `Trabajo.kt` | Una reparación: intentos registrados. Impide repetir y cerrar dos veces. |
| `Planificador.kt` | Decide la siguiente combinación (favoritas, luego barrido). |

## Pruebas y compilación

```bash
gradle test --continue
gradle :app:assembleDebug
```

El flujo de GitHub Actions ejecuta primero todas las tareas de pruebas (`gradle test --continue`). Si cualquier prueba falla, el trabajo de compilación queda bloqueado. Solo cuando todas pasan se compila el APK de depuración y se publica como artefacto descargable. También se ejecuta en `pull_request`.

## Compatibilidad

- `minSdk 24` (Android 7.0 en adelante).
- `applicationId`: `com.zabletmist.motortest`.
- Datos guardados localmente mediante SharedPreferences; no requiere internet.

## Convenciones

- Código y comentarios en español.
- Los textos que ve el usuario viven en `app`, nunca en `core`.
