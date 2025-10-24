data class Vitals(
    val bloodPressure: String = "",
    val pulse: Int = 0,
    val temperature: Double = 0.0,
    val respiratoryRate: Int = 0,
    val oxygenSaturation: Int = 0
) {
    constructor() : this("", 0, 0.0, 0, 0)
}