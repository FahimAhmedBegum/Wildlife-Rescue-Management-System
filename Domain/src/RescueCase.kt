import java.io.Serializable

data class RescueCase(
    val caseReference: String,
    val rescueDate: String,
    val location: String,
    val animalSpecies: String,
    val numberofAnimals: Int,
    val reportedCondition: String,
    val initialAssessment: String,
    val requiredCare: List<String>,
    val caseStatus: String,
    val additionalNotes: String
) : Serializable