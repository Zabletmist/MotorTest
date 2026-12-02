// Módulo "core": Kotlin puro (JVM), sin nada de Android.
// Aquí vive toda la lógica del proyecto y por eso es lo que se prueba a fondo.
// Regla de oro: este módulo NO puede depender de Android ni de la interfaz.

plugins {
    id("org.jetbrains.kotlin.jvm")
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        showExceptions = true
        showCauses = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
