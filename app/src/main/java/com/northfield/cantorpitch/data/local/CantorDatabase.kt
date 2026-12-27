package com.northfield.cantorpitch.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.cantorpitch.domain.model.AiCoachDiagnostic
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.model.ScaleTemperament
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Database(
    entities = [
        PracticeTakeEntity::class,
        VocalProfileEntity::class,
        AiCoachReportEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CantorDatabase : RoomDatabase() {
    abstract fun practiceTakeDao(): PracticeTakeDao
    abstract fun vocalProfileDao(): VocalProfileDao
    abstract fun aiCoachReportDao(): AiCoachReportDao

    companion object {
        @Volatile
        private var instance: CantorDatabase? = null

        fun getInstance(context: Context): CantorDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CantorDatabase::class.java,
                    "cantorpitch_conservatory.db",
                ).build().also { instance = it }
            }
    }
}

@Entity(tableName = "practice_takes")
data class PracticeTakeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetNote: String,
    val targetMidi: Int,
    val createdAtMs: Long,
    val durationSec: Int,
    val inBandPercent: Double,
    val meanCentsOffset: Double,
    val vibratoRateHz: Double,
    val vibratoExtentCents: Double,
    val vibratoRegularityPercent: Double,
    val onsetScoopCents: Double,
    val toleranceCents: Int,
    val temperament: String,
)

@Entity(tableName = "vocal_profiles")
data class VocalProfileEntity(
    @PrimaryKey val id: String = "primary",
    val lowMidi: Int,
    val highMidi: Int,
    val comfortCenterMidi: Int,
    val detectedFachId: String,
    val updatedAtMs: Long,
)

@Entity(tableName = "ai_coach_reports")
data class AiCoachReportEntity(
    @PrimaryKey val id: String,
    val createdAtMs: Long,
    val diagnosisTitle: String,
    val summary: String,
    val scoopFindings: String,
    val vibratoAssessment: String,
    val warmupDrillTitle: String,
    val warmupStepsJson: String,
    val isPreviewFallback: Boolean,
)

@Dao
interface PracticeTakeDao {
    @Query("SELECT * FROM practice_takes ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<PracticeTakeEntity>>

    @Query("SELECT * FROM practice_takes ORDER BY createdAtMs DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 20): List<PracticeTakeEntity>

    @Upsert
    suspend fun upsert(take: PracticeTakeEntity)

    @Upsert
    suspend fun upsertAll(takes: List<PracticeTakeEntity>)

    @Query("DELETE FROM practice_takes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface VocalProfileDao {
    @Query("SELECT * FROM vocal_profiles WHERE id = 'primary' LIMIT 1")
    fun observePrimary(): Flow<VocalProfileEntity?>

    @Query("SELECT * FROM vocal_profiles WHERE id = 'primary' LIMIT 1")
    suspend fun getPrimary(): VocalProfileEntity?

    @Upsert
    suspend fun upsert(profile: VocalProfileEntity)
}

@Dao
interface AiCoachReportDao {
    @Query("SELECT * FROM ai_coach_reports ORDER BY createdAtMs DESC LIMIT 10")
    fun observeRecent(): Flow<List<AiCoachReportEntity>>

    @Upsert
    suspend fun upsert(report: AiCoachReportEntity)
}

fun PracticeTakeEntity.toDomain(): PracticeTakeRecord =
    PracticeTakeRecord(
        id = id,
        title = title,
        targetNote = targetNote,
        targetMidi = targetMidi,
        createdAtMs = createdAtMs,
        durationSec = durationSec,
        inBandPercent = inBandPercent,
        meanCentsOffset = meanCentsOffset,
        vibratoRateHz = vibratoRateHz,
        vibratoExtentCents = vibratoExtentCents,
        vibratoRegularityPercent = vibratoRegularityPercent,
        onsetScoopCents = onsetScoopCents,
        toleranceCents = toleranceCents,
        temperament = temperament.ifBlank { ScaleTemperament.EQUAL.name },
    )

fun PracticeTakeRecord.toEntity(): PracticeTakeEntity =
    PracticeTakeEntity(
        id = id,
        title = title,
        targetNote = targetNote,
        targetMidi = targetMidi,
        createdAtMs = createdAtMs,
        durationSec = durationSec,
        inBandPercent = inBandPercent,
        meanCentsOffset = meanCentsOffset,
        vibratoRateHz = vibratoRateHz,
        vibratoExtentCents = vibratoExtentCents,
        vibratoRegularityPercent = vibratoRegularityPercent,
        onsetScoopCents = onsetScoopCents,
        toleranceCents = toleranceCents,
        temperament = temperament,
    )

fun AiCoachReportEntity.toDomain(): AiCoachDiagnostic {
    val steps = runCatching { Json.decodeFromString<List<String>>(warmupStepsJson) }.getOrDefault(emptyList())
    return AiCoachDiagnostic(
        id = id,
        createdAtMs = createdAtMs,
        diagnosisTitle = diagnosisTitle,
        summary = summary,
        scoopFindings = scoopFindings,
        vibratoAssessment = vibratoAssessment,
        warmupDrillTitle = warmupDrillTitle,
        warmupSteps = steps,
        isPreviewFallback = isPreviewFallback,
    )
}

fun AiCoachDiagnostic.toEntity(): AiCoachReportEntity =
    AiCoachReportEntity(
        id = id,
        createdAtMs = createdAtMs,
        diagnosisTitle = diagnosisTitle,
        summary = summary,
        scoopFindings = scoopFindings,
        vibratoAssessment = vibratoAssessment,
        warmupDrillTitle = warmupDrillTitle,
        warmupStepsJson = Json.encodeToString(warmupSteps),
        isPreviewFallback = isPreviewFallback,
    )
