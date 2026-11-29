package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class TraineeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Google hasaby bilen ulgama girmegiňizi haýyş edýäris.")
    }

    fun observeProfile(userId: String): Flow<TraineeProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val docPath = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            TraineeProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
                    }
                    throw error
                }
        )
    }

    fun observeSessions(userId: String): Flow<List<TrainingSession>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/sessions"
        emitAll(
            db.collection("users").document(userId)
                .collection("sessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TrainingSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(currentUserId: String): Flow<List<LeaderboardEntry>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .orderBy("totalXp", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfile(
        userId: String,
        defaultDisplayName: String,
        preferredCallsign: String = "UTAM-TWR"
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeName = defaultDisplayName.trim().ifBlank { "Dispetçer" }.take(60)
            val safeCallsign = preferredCallsign.trim().uppercase().ifBlank { "UTAM-TWR" }.take(24)

            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "controllerCallsign" to safeCallsign,
                    "totalXp" to 0L,
                    "radarBestScore" to 0L,
                    "phraseologyBestScore" to 0L,
                    "totalLandedAircraft" to 0L,
                    "phraseologyCorrect" to 0L,
                    "phraseologyAttempts" to 0L,
                    "phraseologyDrillsCompleted" to emptyList<String>(),
                    "totalSimulationSeconds" to 0L,
                    "scenariosCompleted" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }

            // Ensure leaderboard entry exists too
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (!lbSnap.exists()) {
                val existingName = snap.getString("displayName") ?: safeName
                val existingCallsign = snap.getString("controllerCallsign") ?: safeCallsign
                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to existingName,
                    "controllerCallsign" to existingCallsign,
                    "totalXp" to (snap.getLong("totalXp") ?: 0L),
                    "radarBestScore" to (snap.getLong("radarBestScore") ?: 0L),
                    "phraseologyScore" to (snap.getLong("phraseologyBestScore") ?: 0L),
                    "totalLandedAircraft" to (snap.getLong("totalLandedAircraft") ?: 0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                lbRef.set(lbPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateIdentity(
        userId: String,
        displayName: String,
        controllerCallsign: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val cleanName = displayName.trim().take(60)
            val cleanCallsign = controllerCallsign.trim().uppercase().take(24)
            require(cleanName.isNotEmpty()) { "Adyňyz boş bolmaly däl" }
            require(cleanCallsign.length >= 2) { "Çagyryş nyşany azyndan 2 harp bolmaly" }
            ensureProfile(uid, cleanName, cleanCallsign).getOrThrow()
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "controllerCallsign" to cleanCallsign,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "controllerCallsign" to cleanCallsign,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordTrainingSession(
        userId: String,
        moduleType: String,
        title: String,
        scenarioId: String?,
        completedDrillIds: List<String> = emptyList(),
        score: Long,
        accuracyPercent: Long,
        aircraftHandled: Long,
        conflictsCount: Long,
        durationSeconds: Long,
        phraseologyCorrectDelta: Long = 0L,
        phraseologyAttemptsDelta: Long = 0L,
        landedDelta: Long = 0L
    ): Result<Unit> {
        val safeModule = if (moduleType in setOf("RADAR", "PHRASEOLOGY", "SCENARIO")) moduleType else "RADAR"
        val cleanTitle = title.trim().ifBlank { "Türgenleşik" }.take(120)
        val safeScore = score.coerceIn(0L, 100000L)
        val safeAccuracy = accuracyPercent.coerceIn(0L, 100L)
        val safeHandled = aircraftHandled.coerceIn(0L, 500L)
        val safeConflicts = conflictsCount.coerceIn(0L, 500L)
        val safeDuration = durationSeconds.coerceIn(0L, 86400L)

        val sessionId = "sess_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val sessionPath = "users/$userId/sessions/$sessionId"

        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val fallbackName = auth.currentUser?.displayName ?: "Dispetçer"
            ensureProfile(uid, fallbackName).getOrThrow()

            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val displayName = snap.getString("displayName") ?: fallbackName.take(60)
            val callsign = snap.getString("controllerCallsign") ?: "UTAM-TWR"
            val currentXp = (snap.getLong("totalXp") ?: 0L).coerceAtLeast(0L)
            val currentRadarBest = (snap.getLong("radarBestScore") ?: 0L).coerceAtLeast(0L)
            val currentPhraseBest = (snap.getLong("phraseologyBestScore") ?: 0L).coerceAtLeast(0L)
            val currentLanded = (snap.getLong("totalLandedAircraft") ?: 0L).coerceAtLeast(0L)
            val currentCorrect = (snap.getLong("phraseologyCorrect") ?: 0L).coerceAtLeast(0L)
            val currentAttempts = (snap.getLong("phraseologyAttempts") ?: 0L).coerceAtLeast(0L)
            val currentSimSecs = (snap.getLong("totalSimulationSeconds") ?: 0L).coerceAtLeast(0L)

            @Suppress("UNCHECKED_CAST")
            val existingCompleted = (snap.get("scenariosCompleted") as? List<*>)
                ?.filterIsInstance<String>()
                ?.toMutableList()
                ?: mutableListOf()
            if (!scenarioId.isNullOrBlank() && !existingCompleted.contains(scenarioId) && existingCompleted.size < 30) {
                existingCompleted.add(scenarioId.take(64))
            }

            @Suppress("UNCHECKED_CAST")
            val existingDrills = (snap.get("phraseologyDrillsCompleted") as? List<*>)
                ?.filterIsInstance<String>()
                ?.toMutableList()
                ?: mutableListOf()
            completedDrillIds.forEach { dId ->
                if (dId.isNotBlank() && !existingDrills.contains(dId) && existingDrills.size < 30) {
                    existingDrills.add(dId.take(64))
                }
            }

            val xpEarned = (safeScore / 5L).coerceIn(25L, 400L)
            val newTotalXp = (currentXp + xpEarned).coerceAtMost(10000000L)
            val newRadarBest = if (safeModule == "RADAR") maxOf(currentRadarBest, safeScore) else currentRadarBest
            val newPhraseBest = if (safeModule == "PHRASEOLOGY") maxOf(currentPhraseBest, safeScore) else currentPhraseBest
            val newLanded = (currentLanded + landedDelta.coerceAtLeast(0L)).coerceAtMost(1000000L)
            val newAttempts = (currentAttempts + phraseologyAttemptsDelta.coerceAtLeast(0L)).coerceAtMost(1000000L)
            val newCorrect = (currentCorrect + phraseologyCorrectDelta.coerceAtLeast(0L)).coerceAtMost(newAttempts)
            val newSimSecs = (currentSimSecs + safeDuration).coerceAtMost(100000000L)

            val sessionPayload = mapOf(
                "userId" to uid,
                "moduleType" to safeModule,
                "title" to cleanTitle,
                "score" to safeScore,
                "accuracyPercent" to safeAccuracy,
                "aircraftHandled" to safeHandled,
                "conflictsCount" to safeConflicts,
                "durationSeconds" to safeDuration,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userRef.collection("sessions").document(sessionId).set(sessionPayload).await()

            userRef.update(
                mapOf(
                    "totalXp" to newTotalXp,
                    "radarBestScore" to newRadarBest.coerceAtMost(1000000L),
                    "phraseologyBestScore" to newPhraseBest.coerceAtMost(1000000L),
                    "totalLandedAircraft" to newLanded,
                    "phraseologyCorrect" to newCorrect,
                    "phraseologyAttempts" to newAttempts,
                    "phraseologyDrillsCompleted" to existingDrills,
                    "totalSimulationSeconds" to newSimSecs,
                    "scenariosCompleted" to existingCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (lbSnap.exists()) {
                lbRef.update(
                    mapOf(
                        "displayName" to displayName,
                        "controllerCallsign" to callsign,
                        "totalXp" to newTotalXp,
                        "radarBestScore" to newRadarBest.coerceAtMost(1000000L),
                        "phraseologyScore" to newPhraseBest.coerceAtMost(1000000L),
                        "totalLandedAircraft" to newLanded,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "controllerCallsign" to callsign,
                        "totalXp" to newTotalXp,
                        "radarBestScore" to newRadarBest.coerceAtMost(1000000L),
                        "phraseologyScore" to newPhraseBest.coerceAtMost(1000000L),
                        "totalLandedAircraft" to newLanded,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, sessionPath)
            Result.failure(e)
        }
    }
}
