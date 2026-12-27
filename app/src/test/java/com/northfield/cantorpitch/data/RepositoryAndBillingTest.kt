package com.northfield.cantorpitch.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.cantorpitch.data.ai.VocalCoachRepository
import com.northfield.cantorpitch.data.billing.BillingUiState
import com.northfield.cantorpitch.data.local.CantorDatabase
import com.northfield.cantorpitch.data.local.PracticeTakeEntity
import com.northfield.cantorpitch.domain.model.AppTier
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.range.VocalRangeMapper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RepositoryAndBillingTest {
    private lateinit var context: Context
    private lateinit var database: CantorDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, CantorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun billingStateCombinesSubscriptionsLifetimeAndDebugPreview() {
        val free = BillingUiState()
        assertEquals(AppTier.FREE, free.effectiveTier)
        assertFalse(free.isProUnlocked)

        val subUnlocked = BillingUiState(hasActiveSub = true, hasLifetimePurchase = false)
        assertEquals(AppTier.PRO, subUnlocked.effectiveTier)

        val lifetimeUnlocked = BillingUiState(hasActiveSub = false, hasLifetimePurchase = true)
        assertEquals(AppTier.PRO, lifetimeUnlocked.effectiveTier)

        val previewUnlocked = BillingUiState(debugProPreview = true)
        assertEquals(AppTier.PRO, previewUnlocked.effectiveTier)
    }

    @Test
    fun roomTakeUpsertAndDeletePersistCleanly() =
        runTest {
            val dao = database.practiceTakeDao()
            val take = PracticeTakeEntity(
                id = "take-1",
                title = "G4 Operatic",
                targetNote = "G4",
                targetMidi = 67,
                createdAtMs = 10_000L,
                durationSec = 8,
                inBandPercent = 92.0,
                meanCentsOffset = 1.5,
                vibratoRateHz = 5.8,
                vibratoExtentCents = 34.0,
                vibratoRegularityPercent = 90.0,
                onsetScoopCents = -4.0,
                toleranceCents = 15,
                temperament = "EQUAL",
            )
            dao.upsert(take)
            assertEquals(1, dao.observeAll().first().size)
            dao.upsert(take.copy(inBandPercent = 96.0))
            assertEquals(96.0, dao.observeAll().first().first().inBandPercent, 0.01)
            dao.deleteById("take-1")
            assertTrue(dao.observeAll().first().isEmpty())
        }

    @Test
    fun aiCoachFallsBackDeterministicallyWhenFirebaseUnprovisioned() =
        runTest {
            val coach = VocalCoachRepository(context)
            val analysis = VocalRangeMapper.analyzeRange(48, 72, 60)
            val takes = listOf(
                PracticeTakeRecord(
                    id = "t1",
                    title = "E4 Scoop",
                    targetNote = "E4",
                    targetMidi = 64,
                    createdAtMs = 100L,
                    durationSec = 6,
                    inBandPercent = 72.0,
                    meanCentsOffset = -9.0,
                    vibratoRateHz = 5.1,
                    vibratoExtentCents = 22.0,
                    vibratoRegularityPercent = 78.0,
                    onsetScoopCents = -28.0,
                    toleranceCents = 15,
                ),
            )
            val report = coach.generateCoachDiagnostic(takes, analysis)
            assertTrue(report.isPreviewFallback)
            assertTrue(report.warmupSteps.size >= 3)
            assertTrue(report.diagnosisTitle.isNotBlank())
        }
}
