package com.example.runup.data.tracking

enum class TrackingStatus {
    /** No hay sesión activa. */
    IDLE,

    /** Registrando puntos GPS. */
    RECORDING,

    /** Sesión abierta pero sin capturar puntos. */
    PAUSED,

    /** Hay una sesión sin finalizar en disco (proceso interrumpido). */
    INTERRUPTED,

    /** Sesión cerrada: se puede mostrar el resumen. */
    FINISHED
}

/**
 * Estado observable de la sesión de seguimiento. Es la única fuente de verdad
 * para la UI: no depende de que la pantalla esté viva.
 */
data class TrackingSnapshot(
    val status: TrackingStatus = TrackingStatus.IDLE,
    val sessionId: Long? = null,
    val startedAtEpochMillis: Long? = null,
    val endedAtEpochMillis: Long? = null,
    val pausedAtEpochMillis: Long? = null,
    val pausedTotalMillis: Long = 0,
    val distanceMeters: Double = 0.0,
    val lastFixAtEpochMillis: Long? = null,
    val lastAccuracyMeters: Double? = null
) {

    /**
     * Tiempo en movimiento en milisegundos. Se calcula desde marcas de tiempo,
     * no contando ticks, para que sobreviva a pausas y a rotaciones.
     */
    fun elapsedMillis(now: Long): Long {
        val start = startedAtEpochMillis ?: return 0
        val reference = endedAtEpochMillis ?: pausedAtEpochMillis ?: now
        return (reference - start - pausedTotalMillis).coerceAtLeast(0)
    }
}
