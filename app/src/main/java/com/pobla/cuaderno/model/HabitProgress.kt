package com.pobla.cuaderno.model

/**
 * Hábitos de varias veces al día (p. ej. un antibiótico cada 12 h).
 * Cada toque suma una vez; al pasar del total vuelve a cero.
 */
object HabitProgress {
    const val MAX_TIMES = 6

    /** Veces hechas a mostrar: "hecho" siempre cuenta como completo aunque luego cambie el total. */
    fun effective(done: Boolean, count: Int, timesPerDay: Int): Int {
        val times = timesPerDay.coerceAtLeast(1)
        return if (done) times else count.coerceIn(0, times - 1)
    }

    /** Veces hechas tras un toque. */
    fun next(done: Boolean, count: Int, timesPerDay: Int): Int {
        val times = timesPerDay.coerceAtLeast(1)
        val current = effective(done, count, times)
        return if (current >= times) 0 else current + 1
    }
}
