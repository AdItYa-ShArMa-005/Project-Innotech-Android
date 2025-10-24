package com.example.triagesystem.utils

import com.example.triagesystem.models.Vitals

object PriorityCalculator {

    /**
     * Calculate priority based on symptoms and vitals
     */
    fun calculatePriority(symptoms: List<String>, vitals: Vitals): String {
        val criticalSymptoms = listOf(
            "chest_pain",
            "difficulty_breathing",
            "severe_bleeding",
            "unconscious"
        )

        // Check for critical symptoms
        if (symptoms.any { it in criticalSymptoms }) {
            return "red"
        }

        // Check for urgent conditions
        if (symptoms.contains("high_fever") ||
            symptoms.contains("severe_pain") ||
            vitals.pulse > 120 ||
            vitals.temperature > 103.0 ||
            vitals.oxygenSaturation < 90
        ) {
            return "yellow"
        }

        return "green"
    }

    /**
     * Get priority level (1-3) for sorting
     */
    fun getPriorityLevel(priority: String): Int {
        return when (priority) {
            "red" -> 1
            "yellow" -> 2
            "green" -> 3
            else -> 4
        }
    }

    /**
     * Get priority description
     */
    fun getPriorityDescription(priority: String): String {
        return when (priority) {
            "red" -> "Immediate attention required"
            "yellow" -> "Urgent - within 30 minutes"
            "green" -> "Non-urgent - can wait"
            else -> "Unknown priority"
        }
    }
}