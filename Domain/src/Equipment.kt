import java.io.Serializable

data class Equipment(
    val equipmentId: String,
    val equipmentType: String,
    val quantity: Int,
    val location: String,
    val availability: Boolean
) : Serializable
