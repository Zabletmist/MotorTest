# MotorTest

App Android para ayudar a encontrar la combinación correcta de cables entre un motor BLDC y su controladora cuando se desconoce la configuración.

El mecánico prueba combinaciones una a una; la app propone la siguiente sin repetir, registra qué pasó y guarda la combinación que funcionó. Todo funciona sin internet.

> [!WARNING]
> **Seguridad.** Una combinación incorrecta puede dañar la controladora o el motor. Probar con precauciones eléctricas, vigilando corriente, calentamiento y comportamiento del motor. Ante vibración fuerte, consumo anormal o calentamiento, detener la prueba y desconectar.

## Cómo se conecta: 6 cables, 36 combinaciones

| Grupo | Cables | Órdenes posibles |
|---|---|---|
| Fases del motor | 3 gruesos | 6 |
| Sensores Hall | 3 finos | 6 |

6 × 6 = **36 combinaciones**. El código identifica los cables por posición (A, B, C); la interfaz los muestra con su color.

### Orden en que se proponen

1. Las **favoritas** (combinaciones que el mecánico ya conoce), primero.
2. El **barrido**: con los Hall fijos se prueban los 6 órdenes de fases; si ninguno sirve, se cambia el orden de los Hall y se repite.

> [!NOTE]
> Este orden es una hipótesis. Cada trabajo guardado permite comprobar si las primeras 6 pruebas resuelven la mayoría de los casos o si conviene barrer las 36.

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

## Pruebas y compuerta de calidad

```bash
gradle :core:test
```

El flujo de GitHub (`.github/workflows/build.yml`) ejecuta primero las pruebas de `core`. **Si una falla, no se compila el APK.** Los informes se suben como artefacto `informe-pruebas` cuando algo falla.

## Hoja de ruta

- [x] Etapa 1: lógica pura (`core`), pruebas y compuerta en GitHub
- [ ] Etapa 2: guardado local (trabajos, intentos y favoritas, sin internet)
- [ ] Etapa 3: pantallas (nuevo trabajo, prueba, resultado, historial, favoritas)
- [ ] Etapa 4: pulido (tema visual, iconos, documentación)

## Compatibilidad

`minSdk 24` (Android 7.0 en adelante).

## Convenciones

- Código y comentarios en español.
- Los textos que ve el usuario viven en `app`, nunca en `core`.
