package com.example.data

import android.content.Context
import com.example.R
import com.example.model.DeviceGuardProfile
import com.example.model.LocationLog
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

class GuardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val PRIMARY_DEVICE_ID = "primary_device"
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeDeviceProfile(userId: String): Flow<DeviceGuardProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val docRef = db.collection("users").document(uid)
            .collection("devices").document(PRIMARY_DEVICE_ID)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            DeviceGuardProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeLocationLogs(userId: String): Flow<List<LocationLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val query = db.collection("users").document(uid)
            .collection("location_logs")
            .orderBy("recordedAtMillis", Query.Direction.DESCENDING)
            .limit(20)
        val path = "users/$uid/location_logs"
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LocationLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDeviceProfile(
        userId: String,
        deviceName: String,
        osVersion: String,
        defaultEmail: String,
        networkStatus: String
    ): Result<Unit> {
        var docPath = "users/$userId/devices/$PRIMARY_DEVICE_ID"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
                .collection("devices").document(PRIMARY_DEVICE_ID)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeStatus = if (networkStatus == "OFFLINE") "OFFLINE" else "ONLINE"
                val payload = mapOf(
                    "userId" to uid,
                    "deviceName" to deviceName.trim().take(100).ifBlank { "Android Device" },
                    "osVersion" to osVersion.trim().take(40).ifBlank { "Android" },
                    "ownerEmail" to defaultEmail.trim().take(160),
                    "consentEnabled" to false,
                    "lostModeActive" to false,
                    "lastNetworkStatus" to safeStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOwnerSharingSettings(
        userId: String,
        ownerEmail: String,
        consentEnabled: Boolean
    ): Result<Unit> {
        var docPath = "users/$userId/devices/$PRIMARY_DEVICE_ID"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val trimmedEmail = ownerEmail.trim()
            require(trimmedEmail.length <= 160) { "Email must be 160 characters or fewer" }
            val docRef = db.collection("users").document(uid)
                .collection("devices").document(PRIMARY_DEVICE_ID)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "ownerEmail" to trimmedEmail,
                    "consentEnabled" to consentEnabled,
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

    suspend fun setLostMode(userId: String, lostModeActive: Boolean): Result<Unit> {
        var docPath = "users/$userId/devices/$PRIMARY_DEVICE_ID"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
                .collection("devices").document(PRIMARY_DEVICE_ID)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "lostModeActive" to lostModeActive,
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

    suspend fun syncLocationTelemetry(
        userId: String,
        deviceName: String,
        osVersion: String,
        latitude: Double,
        longitude: Double,
        accuracyMeters: Double,
        recordedAtMillis: Long,
        networkStatus: String,
        source: String,
        appendHistoryLog: Boolean
    ): Result<Unit> {
        var docPath = "users/$userId/devices/$PRIMARY_DEVICE_ID"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(latitude in -90.0..90.0) { "Invalid latitude" }
            require(longitude in -180.0..180.0) { "Invalid longitude" }
            val safeAccuracy = accuracyMeters.coerceIn(0.0, 100000.0)
            val safeMillis = recordedAtMillis.coerceAtLeast(0L)
            val safeStatus = if (networkStatus == "OFFLINE") "OFFLINE" else "ONLINE"
            val safeSource = if (source in setOf("MANUAL_REFRESH", "FOREGROUND_SYNC", "LOST_MODE_CHECK")) {
                source
            } else {
                "MANUAL_REFRESH"
            }

            val deviceRef = db.collection("users").document(uid)
                .collection("devices").document(PRIMARY_DEVICE_ID)
            docPath = deviceRef.path

            deviceRef.update(
                mapOf(
                    "deviceName" to deviceName.trim().take(100).ifBlank { "Android Device" },
                    "osVersion" to osVersion.trim().take(40).ifBlank { "Android" },
                    "lastLatitude" to latitude,
                    "lastLongitude" to longitude,
                    "lastAccuracyMeters" to safeAccuracy,
                    "lastLocationUpdatedAtMillis" to safeMillis,
                    "lastNetworkStatus" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (appendHistoryLog) {
                val logId = "log_${safeMillis}_${UUID.randomUUID().toString().take(8)}"
                val logRef = db.collection("users").document(uid)
                    .collection("location_logs").document(logId)
                docPath = logRef.path
                logRef.set(
                    mapOf(
                        "userId" to uid,
                        "deviceId" to PRIMARY_DEVICE_ID,
                        "latitude" to latitude,
                        "longitude" to longitude,
                        "accuracyMeters" to safeAccuracy,
                        "source" to safeSource,
                        "recordedAtMillis" to safeMillis,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearLocationHistory(userId: String): Result<Unit> {
        val path = "users/$userId/location_logs"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val snapshots = db.collection("users").document(uid)
                .collection("location_logs")
                .get()
                .await()
            if (!snapshots.isEmpty) {
                val batch = db.batch()
                snapshots.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
