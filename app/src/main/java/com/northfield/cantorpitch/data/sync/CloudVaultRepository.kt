package com.northfield.cantorpitch.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.cantorpitch.BuildConfig
import com.northfield.cantorpitch.data.prefs.ConservatoryPreferences
import com.northfield.cantorpitch.domain.model.AiCoachDiagnostic
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.model.RangeAnalysis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class CloudVaultRepository(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val _authState = MutableStateFlow(CloudAuthState())
    val authState: StateFlow<CloudAuthState> = _authState.asStateFlow()

    init {
        refreshCurrentUser()
    }

    fun refreshCurrentUser() {
        val auth = getTenantAuth() ?: return
        val user = auth.currentUser
        _authState.value = CloudAuthState(
            isSignedIn = user != null,
            userEmail = user?.email ?: user?.displayName,
            uid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activity: Activity?): Boolean =
        withContext(Dispatchers.Main) {
            if (activity == null) return@withContext false
            val auth = getTenantAuth()
            val webClientIdRes = appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
            if (auth == null || webClientIdRes == 0) {
                _authState.value = _authState.value.copy(
                    statusMessage = "unavailable",
                )
                return@withContext false
            }

            val webClientId = appContext.getString(webClientIdRes)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            return@withContext runCatching {
                val credentialManager = CredentialManager.create(activity)
                val response = credentialManager.getCredential(activity, request)
                val googleCred = GoogleIdTokenCredential.createFrom(response.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                auth.signInWithCredential(firebaseCred).await()
                refreshCurrentUser()
                true
            }.getOrElse {
                _authState.value = _authState.value.copy(statusMessage = "unavailable")
                false
            }
        }

    fun signOut() {
        getTenantAuth()?.signOut()
        _authState.value = CloudAuthState()
    }

    suspend fun syncVault(
        takes: List<PracticeTakeRecord>,
        rangeAnalysis: RangeAnalysis,
        prefs: ConservatoryPreferences,
        latestDiagnostic: AiCoachDiagnostic?,
    ): Boolean =
        withContext(Dispatchers.IO) {
            val auth = getTenantAuth()
            val firestore = getNamedFirestore()
            val uid = auth?.currentUser?.uid
            if (uid == null || firestore == null) {
                _authState.value = _authState.value.copy(isSyncing = false, statusMessage = "unavailable")
                return@withContext false
            }

            _authState.value = _authState.value.copy(isSyncing = true, statusMessage = null)
            return@withContext runCatching {
                val userRoot = firestore.collection("users").document(uid)

                userRoot.collection("records")
                    .document("vocal_profiles")
                    .collection("items")
                    .document("primary")
                    .set(
                        mapOf(
                            "lowMidi" to rangeAnalysis.lowMidi,
                            "highMidi" to rangeAnalysis.highMidi,
                            "comfortCenterMidi" to rangeAnalysis.comfortCenterMidi,
                            "fachId" to rangeAnalysis.detectedFach.id,
                            "updatedAtMs" to System.currentTimeMillis(),
                        ),
                    ).await()

                takes.take(50).forEach { take ->
                    userRoot.collection("records")
                        .document("practice_takes")
                        .collection("items")
                        .document(take.id)
                        .set(
                            mapOf(
                                "title" to take.title,
                                "targetNote" to take.targetNote,
                                "inBandPercent" to take.inBandPercent,
                                "vibratoRateHz" to take.vibratoRateHz,
                                "vibratoExtentCents" to take.vibratoExtentCents,
                                "createdAtMs" to take.createdAtMs,
                            ),
                        ).await()
                }

                userRoot.collection("preferences")
                    .document("studio")
                    .set(
                        mapOf(
                            "a4ReferenceHz" to prefs.a4ReferenceHz,
                            "toleranceCents" to prefs.toleranceCents,
                            "temperament" to prefs.temperament.name,
                            "streakDays" to prefs.streakDays,
                        ),
                    ).await()

                userRoot.collection("backups")
                    .document("latest")
                    .set(
                        mapOf(
                            "takeCount" to takes.size,
                            "updatedAtMs" to System.currentTimeMillis(),
                        ),
                    ).await()

                if (latestDiagnostic != null) {
                    userRoot.collection("ai_history")
                        .document(latestDiagnostic.id)
                        .set(
                            mapOf(
                                "diagnosisTitle" to latestDiagnostic.diagnosisTitle,
                                "summary" to latestDiagnostic.summary,
                                "warmupDrillTitle" to latestDiagnostic.warmupDrillTitle,
                                "createdAtMs" to latestDiagnostic.createdAtMs,
                            ),
                        ).await()
                }

                _authState.value = _authState.value.copy(isSyncing = false, statusMessage = "synced")
                true
            }.getOrElse {
                _authState.value = _authState.value.copy(isSyncing = false, statusMessage = "unavailable")
                false
            }
        }

    private fun getTenantAuth(): FirebaseAuth? =
        runCatching {
            if (FirebaseApp.getApps(appContext).isEmpty()) return null
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()

    private fun getNamedFirestore(): FirebaseFirestore? =
        runCatching {
            if (FirebaseApp.getApps(appContext).isEmpty()) return null
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
}

data class CloudAuthState(
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val uid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)
