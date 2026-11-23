import java.io.Serializable

data class CareRequirement(
    val requirementId: String,
    val animalSpecies: String,
    val enclosureTypeNeeded: String,
    val minimumSpaceSqMeters: Int,
    val medicalAttentionNeeded: Boolean = false,
    val requiredEquipment: List<String> = emptyList(),
    val requiredStaffSkills: List<String> = emptyList(),
    val specialConditions: String = ""
) : Serializable
