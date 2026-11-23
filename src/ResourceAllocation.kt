import java.io.Serializable

data class ResourceAllocation(
    val staffIds: Set<String> = emptySet(),
    val equipmentIds: Set<String> = emptySet(),
    val facilityId: String? = null
) : Serializable
