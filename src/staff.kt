import java.io.Serializable

data class Staff(
    val staffId: String,
    val name: String,
    val role: String,
    val skills: List<String> = emptyList(),
    val qualifications: List<String> = emptyList(),
    var isAvailable: Boolean = true,
    var assignedActivities: List<String> = emptyList()
) : Serializable
