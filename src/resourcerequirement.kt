
sealed interface ResourceRequirement {
    val description: String

    fun isValid(): Boolean
}

data class FacilityRequirement(
    val facilityType: String,
    val minimumCapacity: Int,
    val suitableSpecies: String,
    override val description: String
) : ResourceRequirement {

    override fun isValid(): Boolean =
        facilityType.isNotBlank() &&
                minimumCapacity > 0 &&
                suitableSpecies.isNotBlank() &&
                description.isNotBlank()
}

data class EquipmentRequirement(
    val equipmentType: String,
    val quantity: Int,
    override val description: String
) : ResourceRequirement {

    override fun isValid(): Boolean =
        equipmentType.isNotBlank() &&
                quantity > 0 &&
                description.isNotBlank()
}

data class StaffRequirement(
    val role: String,
    val requiredSkills: Set<String>,
    val numberOfStaff: Int,
    override val description: String
) : ResourceRequirement {

    override fun isValid(): Boolean =
        role.isNotBlank() &&
                numberOfStaff > 0 &&
                description.isNotBlank() &&
                requiredSkills.isNotEmpty() &&
                requiredSkills.all { it.isNotBlank() }
}
