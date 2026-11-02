data class ResourceAllocation(
    val allocationId: String,
    val caseReference: String,
    val assignedFacility: String,
    val assignedEquipment: List<String>,
    val allocationStaff: String,
    val allocationDate: String,
    val status: String
)
