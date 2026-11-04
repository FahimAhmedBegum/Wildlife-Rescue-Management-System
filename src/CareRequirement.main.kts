package uk.ac.greenwich.wildlife.domain

data class CareRequirement(
    val requirementId: String,
    val animalSpecies: String,
    val enclosureTypeNeeded: String,           // e.g. "Aviary", "Heated Paddock", "Aquatic Tank"
    val minimumSpaceSqMeters: Int,
    val medicalAttentionNeeded: Boolean = false,
    val requiredEquipment: List<String> = emptyList(),
    val requiredStaffSkills: List<String> = emptyList(),
    val specialConditions: String = ""
)