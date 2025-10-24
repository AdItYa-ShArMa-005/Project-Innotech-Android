package com.example.triagesystem.repository

import android.util.Log
import com.example.triagesystem.models.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TriageRepository {

    private val db = FirebaseFirestore.getInstance()
    private val patientsCollection = db.collection("patients")
    private val roomsCollection = db.collection("rooms")
    private val auditLogCollection = db.collection("audit_logs")

    companion object {
        private const val TAG = "TriageRepository"
    }

    // ==================== PATIENT OPERATIONS ====================

    /**
     * Add new patient
     */
    suspend fun addPatient(patient: Patient): Result<String> {
        return try {
            val docRef = patientsCollection.add(patient).await()
            logAuditAction("registered", docRef.id, patient.name, "System")
            Log.d(TAG, "Patient added: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding patient", e)
            Result.failure(e)
        }
    }

    /**
     * Get all waiting patients (real-time)
     */
    fun getAllWaitingPatients(): Flow<List<Patient>> = callbackFlow {
        val listener = patientsCollection
            .whereEqualTo("status", "waiting")
            .orderBy("priority", Query.Direction.ASCENDING)
            .orderBy("checkInTime", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e(TAG, "Listen failed", error)
                    close(error)
                    return@addSnapshotListener
                }

                val patients = snapshots?.toObjects(Patient::class.java) ?: emptyList()
                trySend(patients)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Get patients by priority
     */
    fun getPatientsByPriority(priority: String): Flow<List<Patient>> = callbackFlow {
        val listener = patientsCollection
            .whereEqualTo("status", "waiting")
            .whereEqualTo("priority", priority)
            .orderBy("checkInTime", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val patients = snapshots?.toObjects(Patient::class.java) ?: emptyList()
                trySend(patients)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Get single patient by ID
     */
    suspend fun getPatientById(patientId: String): Result<Patient> {
        return try {
            val document = patientsCollection.document(patientId).get().await()
            val patient = document.toObject(Patient::class.java)
            if (patient != null) {
                Result.success(patient)
            } else {
                Result.failure(Exception("Patient not found"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting patient", e)
            Result.failure(e)
        }
    }

    /**
     * Search patients by name or contact
     */
    suspend fun searchPatients(query: String): Result<List<Patient>> {
        return try {
            // Get all patients and filter locally (Firestore limitation)
            val allPatients = patientsCollection.get().await()
            val results = allPatients.toObjects(Patient::class.java).filter {
                it.name.contains(query, ignoreCase = true) || it.contact.contains(query)
            }
            Result.success(results)
        } catch (e: Exception) {
            Log.e(TAG, "Error searching patients", e)
            Result.failure(e)
        }
    }

    /**
     * Update patient
     */
    suspend fun updatePatient(patientId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            patientsCollection.document(patientId)
                .set(updates, SetOptions.merge())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating patient", e)
            Result.failure(e)
        }
    }

    /**
     * Assign room to patient
     */
    suspend fun assignRoom(patientId: String, roomId: String, patientName: String): Result<Unit> {
        return try {
            // Update patient
            patientsCollection.document(patientId)
                .update(
                    mapOf(
                        "assignedRoom" to roomId,
                        "status" to "in-treatment"
                    )
                ).await()

            // Update room
            roomsCollection.document(roomId)
                .update(
                    mapOf(
                        "status" to "occupied",
                        "assignedPatientId" to patientId,
                        "assignedPatientName" to patientName,
                        "assignedTime" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                ).await()

            logAuditAction("assigned_room", patientId, patientName, "System")
            Log.d(TAG, "Room assigned: $roomId to $patientName")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error assigning room", e)
            Result.failure(e)
        }
    }

    /**
     * Discharge patient (complete deletion)
     */
    suspend fun dischargePatient(patientId: String, patientName: String, roomId: String?): Result<Unit> {
        return try {
            // Delete patient completely
            patientsCollection.document(patientId).delete().await()

            // Free up room if assigned
            roomId?.let {
                roomsCollection.document(it)
                    .update(
                        mapOf(
                            "status" to "available",
                            "assignedPatientId" to null,
                            "assignedPatientName" to null,
                            "assignedTime" to null
                        )
                    ).await()
            }

            logAuditAction("discharged", patientId, patientName, "System")
            Log.d(TAG, "Patient discharged: $patientName")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error discharging patient", e)
            Result.failure(e)
        }
    }

    // ==================== ROOM OPERATIONS ====================

    /**
     * Get all rooms (real-time)
     */
    fun getAllRooms(): Flow<List<Room>> = callbackFlow {
        val listener = roomsCollection
            .orderBy("roomNumber", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val rooms = snapshots?.toObjects(Room::class.java) ?: emptyList()
                trySend(rooms)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Get available rooms
     */
    suspend fun getAvailableRooms(): Result<List<Room>> {
        return try {
            val snapshots = roomsCollection
                .whereEqualTo("status", "available")
                .get()
                .await()

            val rooms = snapshots.toObjects(Room::class.java)
                .sortedBy { it.roomNumber }
            Result.success(rooms)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting available rooms", e)
            Result.failure(e)
        }
    }

    /**
     * Add new room
     */
    suspend fun addRoom(room: Room): Result<String> {
        return try {
            val docRef = roomsCollection.add(room).await()
            Log.d(TAG, "Room added: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding room", e)
            Result.failure(e)
        }
    }

    /**
     * Initialize multiple rooms
     */
    suspend fun initializeRooms(count: Int): Result<Int> {
        return try {
            var successCount = 0
            for (i in 1..count) {
                val room = Room(
                    roomNumber = "R${i.toString().padStart(2, '0')}",
                    status = "available"
                )
                val result = addRoom(room)
                if (result.isSuccess) successCount++
            }
            Result.success(successCount)
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing rooms", e)
            Result.failure(e)
        }
    }

    // ==================== STATISTICS ====================

    /**
     * Get current statistics
     */
    suspend fun getStatistics(): Result<Statistics> {
        return try {
            val patientsSnapshot = patientsCollection
                .whereEqualTo("status", "waiting")
                .get()
                .await()

            val patients = patientsSnapshot.toObjects(Patient::class.java)

            val critical = patients.count { it.priority == "red" }
            val urgent = patients.count { it.priority == "yellow" }
            val normal = patients.count { it.priority == "green" }

            // Calculate average wait time
            val avgWaitTime = if (patients.isNotEmpty()) {
                val totalWait = patients.sumOf { patient ->
                    patient.checkInTime?.let {
                        (System.currentTimeMillis() - it.time) / 1000 / 60
                    } ?: 0
                }
                (totalWait / patients.size).toInt()
            } else {
                0
            }

            val roomsSnapshot = roomsCollection.get().await()
            val rooms = roomsSnapshot.toObjects(Room::class.java)
            val occupied = rooms.count { it.status == "occupied" }
            val available = rooms.count { it.status == "available" }

            val stats = Statistics(
                totalPatients = patients.size,
                criticalCount = critical,
                urgentCount = urgent,
                normalCount = normal,
                averageWaitTime = avgWaitTime,
                roomsOccupied = occupied,
                roomsAvailable = available
            )

            Result.success(stats)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting statistics", e)
            Result.failure(e)
        }
    }

    // ==================== AUDIT LOG ====================

    /**
     * Log audit action
     */
    private suspend fun logAuditAction(
        action: String,
        patientId: String,
        patientName: String,
        performedBy: String
    ) {
        try {
            val log = AuditLog(
                action = action,
                patientId = patientId,
                patientName = patientName,
                performedBy = performedBy,
                details = "$action: $patientName"
            )
            auditLogCollection.add(log).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error logging audit", e)
        }
    }

    /**
     * Get audit logs
     */
    suspend fun getAuditLogs(limit: Int = 50): Result<List<AuditLog>> {
        return try {
            val snapshots = auditLogCollection
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()

            val logs = snapshots.toObjects(AuditLog::class.java)
            Result.success(logs)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting audit logs", e)
            Result.failure(e)
        }
    }
}