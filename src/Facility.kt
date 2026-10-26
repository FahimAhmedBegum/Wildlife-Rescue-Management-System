data class Facility(
    val name: String,
    val location: String,
    val capacity: Int,
    val suitableSpecies: List<String>,
    val availableFacilities: List<String>
)