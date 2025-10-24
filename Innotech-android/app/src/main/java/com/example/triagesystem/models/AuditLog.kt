data class AuditLog(
    @DocumentId
    val id: String = "",
    val action: String = "", // registered, updated, discharged
    val patientId: String = "",
    val patientName: String = "",
    val performedBy: String = "",
    @ServerTimestamp
    val timestamp: Date? = null,
    val details: String = ""
)