data class Room(
    @DocumentId
    val id: String = "",
    val roomNumber: String = "",
    val status: String = "available", // available, occupied, maintenance
    val assignedPatientId: String? = null,
    val assignedPatientName: String? = null,
    @ServerTimestamp
    val assignedTime: Date? = null
) {
    constructor() : this("", "", "available", null, null, null)

    fun isAvailable(): Boolean = status == "available"
    fun isOccupied(): Boolean = status == "occupied"
}