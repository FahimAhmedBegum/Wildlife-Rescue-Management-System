package domain.care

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

    override fun isValid(): Boolean {
        // TODO:
        // 1. Facility type must not be blank.
        // 2. Minimum capacity must be greater than zero.
        // 3. Suitable species must not be blank.
        // 4. Description must not be blank.
        return TODO("Implement validation")
    }
}

data class EquipmentRequirement(
    val equipmentType: String,
    val quantity: Int,
    override val description: String
) : ResourceRequirement {

    override fun isValid(): Boolean {
        // TODO: Require a non-blank type, positive quantity and description.
        return TODO("Implement validation")
    }
}

data class StaffRequirement(
    val role: String,
    val requiredSkills: Set<String>,
    val numberOfStaff: Int,
    override val description: String
) : ResourceRequirement {

    override fun isValid(): Boolean {
        // TODO:
        // - Role cannot be blank.
        // - At least one skill should be supplied.
        // - Skill names cannot be blank.
        // - Number of staff must be positive.
        return TODO("Implement validation")
    }
}
