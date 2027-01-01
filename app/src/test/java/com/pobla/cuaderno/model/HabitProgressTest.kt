package com.pobla.cuaderno.model

import org.junit.Assert.assertEquals
import org.junit.Test

class HabitProgressTest {

    @Test
    fun `una vez al dia se marca y desmarca`() {
        assertEquals(1, HabitProgress.next(done = false, count = 0, timesPerDay = 1))
        assertEquals(0, HabitProgress.next(done = true, count = 1, timesPerDay = 1))
    }

    @Test
    fun `dos veces al dia cuenta 0, 1, 2 y vuelve a 0`() {
        assertEquals(1, HabitProgress.next(done = false, count = 0, timesPerDay = 2))
        assertEquals(2, HabitProgress.next(done = false, count = 1, timesPerDay = 2))
        assertEquals(0, HabitProgress.next(done = true, count = 2, timesPerDay = 2))
    }

    @Test
    fun `marcas antiguas hechas cuentan como completas`() {
        // Antes de v7 "hecho" era count = 1; si luego pasa a 2 veces, ese día sigue completo.
        assertEquals(2, HabitProgress.effective(done = true, count = 1, timesPerDay = 2))
        assertEquals(1, HabitProgress.effective(done = false, count = 5, timesPerDay = 2))
    }
}
