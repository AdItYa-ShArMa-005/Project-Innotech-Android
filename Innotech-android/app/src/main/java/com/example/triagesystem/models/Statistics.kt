data class Statistics(
    val totalPatients: Int = 0,
    val criticalCount: Int = 0,
    val urgentCount: Int = 0,
    val normalCount: Int = 0,
    val averageWaitTime: Int = 0, // in minutes
    val roomsOccupied: Int = 0,
    val roomsAvailable: Int = 0
)