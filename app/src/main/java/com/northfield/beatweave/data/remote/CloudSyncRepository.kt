package com.northfield.beatweave.data.remote

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.beatweave.BuildConfig
import com.northfield.beatweave.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userUid: String? = null,
    val userEmail: String? = null,
    val userDisplayName: String? = null,
    val lastSyncedAtEpochMs: Long? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
) {
    private val _accountState = MutableStateFlow(readCurrentAccountState())
    val accountState: StateFlow<CloudAccountState> = _accountState.asStateFlow()

    fun refreshAuthState() {
        _accountState.value = readCurrentAccountState()
    }

    private fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    private fun readCurrentAccountState(): CloudAccountState {
        val ready = isFirebaseReady()
        val auth = getTenantAuth()
        val user = auth?.currentUser
        return CloudAccountState(
            isFirebaseConfigured = ready,
            isSignedIn = user != null,
            userUid = user?.uid,
            userEmail = user?.email,
            userDisplayName = user?.displayName,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.Main) {
        val auth = getTenantAuth()
        if (auth == null) {
            _accountState.value = _accountState.value.copy(
                statusMessage = "Cloud sync is running in local preview mode on this build.",
            )
            return@withContext Result.failure(IllegalStateException("Firebase not initialized"))
        }

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        val webClientId = if (webClientIdRes != 0) context.getString(webClientIdRes) else ""
        if (webClientId.isBlank()) {
            _accountState.value = _accountState.value.copy(
                statusMessage = "Google Web OAuth Client ID is not provisioned yet for this tenant.",
            )
            return@withContext Result.failure(IllegalStateException("Missing default_web_client_id"))
        }

        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val customCred = result.credential as? CustomCredential
                ?: error("Unsupported credential type")
            require(customCred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                "Expected Google ID token credential"
            }
            val googleCred = GoogleIdTokenCredential.createFrom(customCred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            val user = auth.currentUser
            _accountState.value = _accountState.value.copy(
                isFirebaseConfigured = true,
                isSignedIn = user != null,
                userUid = user?.uid,
                userEmail = user?.email,
                userDisplayName = user?.displayName,
                statusMessage = "Signed in as ${user?.email ?: user?.displayName ?: "Author"}.",
            )
        }.onFailure { err ->
            _accountState.value = _accountState.value.copy(
                statusMessage = err.localizedMessage ?: "Google sign-in cancelled or unavailable.",
            )
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        _accountState.value = readCurrentAccountState().copy(
            statusMessage = "Signed out. All local stories remain saved offline.",
        )
    }

    suspend fun pushWorkspaceSnapshot(
        novels: List<NovelProject>,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
        sprints: List<WordSprintSession>,
        useDynamicColor: Boolean,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
        val db = getNamedFirestore()
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid == null) {
            _accountState.value = _accountState.value.copy(
                statusMessage = "Sign in to sync across devices. Offline data is safely stored on-device.",
            )
            return@withContext Result.failure(IllegalStateException("Not signed in"))
        }

        _accountState.value = _accountState.value.copy(isSyncing = true)
        return@withContext runCatching {
            val batch = db.batch()
            val userRoot = db.collection("users").document(uid)
            val count = stageNovelAndBeatWrites(batch, userRoot, novels, beats) +
                stageCharacterAndSprintWrites(batch, userRoot, characters, edges, sprints)

            batch.set(
                userRoot.collection("preferences").document("studio"),
                mapOf(
                    "useDynamicColor" to useDynamicColor,
                    "updatedAtEpochMs" to System.currentTimeMillis(),
                ),
                SetOptions.merge(),
            )

            batch.commit().await()
            val now = System.currentTimeMillis()
            _accountState.value = _accountState.value.copy(
                isSyncing = false,
                lastSyncedAtEpochMs = now,
                statusMessage = "Synced $count story records to BeatWeave cloud.",
            )
            count
        }.onFailure { err ->
            _accountState.value = _accountState.value.copy(
                isSyncing = false,
                statusMessage = err.localizedMessage ?: "Cloud sync failed. Offline data remains intact.",
            )
        }
    }

    private fun stageNovelAndBeatWrites(
        batch: com.google.firebase.firestore.WriteBatch,
        userRoot: com.google.firebase.firestore.DocumentReference,
        novels: List<NovelProject>,
        beats: List<BeatCard>,
    ): Int {
        var count = 0
        novels.forEach { novel ->
            val ref = userRoot.collection("records").document("novels").collection("items").document(novel.id)
            batch.set(
                ref,
                mapOf(
                    "id" to novel.id,
                    "title" to novel.title,
                    "logline" to novel.logline,
                    "genre" to novel.genre,
                    "targetTotalWords" to novel.targetTotalWords,
                    "templateType" to novel.templateType.name,
                    "updatedAtEpochMs" to novel.updatedAtEpochMs,
                ),
                SetOptions.merge(),
            )
            count++
        }
        beats.forEach { beat ->
            val ref = userRoot.collection("records").document("beat_cards").collection("items").document(beat.id)
            batch.set(
                ref,
                mapOf(
                    "id" to beat.id,
                    "novelId" to beat.novelId,
                    "orderIndex" to beat.orderIndex,
                    "title" to beat.title,
                    "beatName" to beat.beatName,
                    "act" to beat.act.name,
                    "targetPercent" to beat.targetPercent,
                    "synopsis" to beat.synopsis,
                    "povCharacter" to beat.povCharacter,
                    "wordCount" to beat.wordCount,
                    "targetWordCount" to beat.targetWordCount,
                    "emotionalCharge" to beat.emotionalCharge,
                    "isCompleted" to beat.isCompleted,
                    "updatedAtEpochMs" to beat.updatedAtEpochMs,
                ),
                SetOptions.merge(),
            )
            count++
        }
        return count
    }

    private fun stageCharacterAndSprintWrites(
        batch: com.google.firebase.firestore.WriteBatch,
        userRoot: com.google.firebase.firestore.DocumentReference,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
        sprints: List<WordSprintSession>,
    ): Int {
        var count = 0
        characters.forEach { node ->
            val ref = userRoot.collection("records").document("character_nodes").collection("items").document(node.id)
            batch.set(
                ref,
                mapOf(
                    "id" to node.id,
                    "novelId" to node.novelId,
                    "name" to node.name,
                    "role" to node.role.name,
                    "arcSummary" to node.arcSummary,
                    "xFraction" to node.xFraction,
                    "yFraction" to node.yFraction,
                    "updatedAtEpochMs" to node.updatedAtEpochMs,
                ),
                SetOptions.merge(),
            )
            count++
        }
        edges.forEach { edge ->
            val ref = userRoot.collection("records").document("character_edges").collection("items").document(edge.id)
            batch.set(
                ref,
                mapOf(
                    "id" to edge.id,
                    "novelId" to edge.novelId,
                    "fromCharacterId" to edge.fromCharacterId,
                    "toCharacterId" to edge.toCharacterId,
                    "relationType" to edge.relationType.name,
                    "tensionNote" to edge.tensionNote,
                    "updatedAtEpochMs" to edge.updatedAtEpochMs,
                ),
                SetOptions.merge(),
            )
            count++
        }
        sprints.forEach { sprint ->
            val ref = userRoot.collection("records").document("word_sprints").collection("items").document(sprint.id)
            batch.set(
                ref,
                mapOf(
                    "id" to sprint.id,
                    "novelId" to sprint.novelId,
                    "beatCardId" to sprint.beatCardId,
                    "durationMinutes" to sprint.durationMinutes,
                    "wordsWritten" to sprint.wordsWritten,
                    "wpm" to sprint.wpm,
                    "completedEpochDay" to sprint.completedEpochDay,
                    "createdAtEpochMs" to sprint.createdAtEpochMs,
                ),
                SetOptions.merge(),
            )
            count++
        }
        return count
    }

    suspend fun logAiAuditToCloud(
        novelId: String,
        report: ContinuityAuditReport,
    ) = withContext(Dispatchers.IO) {
        val uid = getTenantAuth()?.currentUser?.uid ?: return@withContext
        val db = getNamedFirestore() ?: return@withContext
        runCatching {
            db.collection("users").document(uid)
                .collection("ai_history")
                .document("audit_${novelId}_${report.generatedAtEpochMs}")
                .set(
                    mapOf(
                        "novelId" to novelId,
                        "source" to report.source,
                        "overallScore" to report.overallScore,
                        "summary" to report.summary,
                        "generatedAtEpochMs" to report.generatedAtEpochMs,
                    ),
                ).await()
        }
    }
}
