import java.io.Serializable

data class Animal(
    val animalId: String,
    val rescueCaseReference: String,
    val species: String,
    val condition: String,
    val careRequirements: List<String>,
    val rehabilitationStatus: String
) : Serializable
