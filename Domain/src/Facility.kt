import java.io.Serializable

data class Facility(
    val facilityId: String,
    val name: String,
    val location: String,
    val capacity: Int,
    val suitableSpecies: List<String>,
    val availableFacilities: List<String>
) : Serializable
