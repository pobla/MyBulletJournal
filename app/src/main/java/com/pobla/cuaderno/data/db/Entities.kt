package com.pobla.cuaderno.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pobla.cuaderno.model.EntryType
import com.pobla.cuaderno.model.TaskStatus

/**
 * Datos propios de un día. Las fechas se guardan como epochDay (LocalDate.toEpochDay()).
 *
 * - [transcribed]: está marcado como "pasado al cuaderno".
 * - [lastTranscribedAt]: última vez que se marcó; lo modificado después se resalta.
 */
@Entity(tableName = "days")
data class DayEntity(
    @PrimaryKey val epochDay: Long,
    val summary: String = "",
    val summaryUpdatedAt: Long = 0,
    val transcribed: Boolean = false,
    val lastTranscribedAt: Long? = null,
    val updatedAt: Long = 0,
    /** Tiempo (clave de [com.pobla.cuaderno.model.Weather]) y ánimo (1–5) del día (v6). */
    val weather: String? = null,
    val mood: Int? = null,
    @ColumnInfo(defaultValue = "0") val trackersUpdatedAt: Long = 0,
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val position: Int,
    val archived: Boolean = false,
    /** Para la sincronización con la nube (v2). */
    @ColumnInfo(defaultValue = "0") val updatedAt: Long = 0,
    /** Cuántas veces hay que hacerlo al día (v7), p. ej. 2 para un antibiótico. */
    @ColumnInfo(defaultValue = "1") val timesPerDay: Int = 1,
)

@Entity(
    tableName = "habit_checks",
    primaryKeys = ["epochDay", "habitId"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("habitId")],
)
data class HabitCheckEntity(
    val epochDay: Long,
    val habitId: Long,
    /** Hecho del todo: [count] >= veces al día del hábito. */
    val done: Boolean,
    val updatedAt: Long,
    /** Veces hechas ese día (v7). */
    @ColumnInfo(defaultValue = "0") val count: Int = if (done) 1 else 0,
)

@Entity(
    tableName = "entries",
    indices = [Index("epochDay"), Index(value = ["remoteId"], unique = true)],
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val type: EntryType,
    val status: TaskStatus = TaskStatus.OPEN,
    val text: String,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long,
    /** Borrado "blando" para que el borrado también llegue a la nube (v2). */
    @ColumnInfo(defaultValue = "0") val deleted: Boolean = false,
    /** Id del documento en Firestore si la entrada se creó fuera de la app (p. ej. en la web) (v3). */
    val remoteId: String? = null,
    /** Si la tarea se migró (>), día (epochDay) al que se copió (v4). */
    val migratedTo: Long? = null,
)

/**
 * Entrada de un mes (tareas del mes y registro futuro), no ligada a un día concreto (v5).
 * [ym] = año * 100 + mes (p. ej. 202611).
 */
@Entity(
    tableName = "month_entries",
    indices = [Index("ym"), Index(value = ["remoteId"], unique = true)],
)
data class MonthEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ym: Int,
    val type: EntryType,
    val status: TaskStatus = TaskStatus.OPEN,
    val text: String,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "0") val deleted: Boolean = false,
    val remoteId: String? = null,
    /** Si se pasó a otro mes, a cuál (ym). */
    val migratedTo: Int? = null,
)

/** Foto adjunta a un día ([entryId] nulo) o a una entrada concreta. Se usará en la fase 3. */
@Entity(
    tableName = "photos",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("epochDay"), Index("entryId")],
)
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val entryId: Long?,
    val fileName: String,
    val createdAt: Long,
)

/** Fila de la consulta de días pendientes (no es una tabla). */
data class PendingDayRow(
    val epochDay: Long,
    val summary: String,
    val lastTranscribedAt: Long?,
    val entryCount: Int,
    val habitCount: Int,
    val hasTrackers: Boolean = false,
)
