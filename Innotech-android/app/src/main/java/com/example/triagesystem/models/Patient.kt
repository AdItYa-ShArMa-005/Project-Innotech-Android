package com.example.triagesystem.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Patient(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val contact: String = "",
    val complaint: String = "",
    val priority: String = "green", // red, yellow, green
    val status: String = "waiting", // waiting, in-treatment, discharged
    val vitals: Vitals = Vitals(),
    val symptoms: List<String> = emptyList(),
    @ServerTimestamp
    val checkInTime: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null,
    val assignedRoom: String? = null,
    val assignedDoctor: String? = null,
    val notes: String = ""
) {
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        name = "",
        age = 0,
        contact = "",
        complaint = "",
        priority = "green",
        status = "waiting",
        vitals = Vitals(),
        symptoms = emptyList(),
        checkInTime = null,
        updatedAt = null,
        assignedRoom = null,
        assignedDoctor = null,
        notes = ""
    )

    // Helper functions
    fun getPriorityColor(): Int {
        return when (priority) {
            "red" -> android.graphics.Color.parseColor("#EF5350")
            "yellow" -> android.graphics.Color.parseColor("#FFA726")
            else -> android.graphics.Color.parseColor("#66BB6A")
        }
    }

    fun getPriorityText(): String {
        return when (priority) {
            "red" -> "CRITICAL"
            "yellow" -> "URGENT"
            else -> "NON-URGENT"
        }
    }

    fun getWaitTime(): String {
        checkInTime?.let {
            val diff = System.currentTimeMillis() - it.time
            val minutes = (diff / 1000 / 60).toInt()
            if (minutes < 60) return "$minutes mins"
            val hours = minutes / 60
            val mins = minutes % 60
            return "${hours}h ${mins}m"
        }
        return "Unknown"
    }

    fun getStatusText(): String {
        return when (status) {
            "waiting" -> "WAITING"
            "in-treatment" -> "IN TREATMENT"
            "discharged" -> "DISCHARGED"
            else -> "UNKNOWN"
        }
    }
}







