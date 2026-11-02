package uk.ac.greenwich.wildlife.domain

enum class EnclosureType(val displayName: String) {
    AVIARY("Aviary"),
    HEATED_PADDOCK("Heated Paddock"),
    AQUATIC_TANK("Aquatic Tank");

    companion object {
        fun fromLabel(label: String): EnclosureType? =
            entries.firstOrNull {
                it.displayName.equals(label.trim(), ignoreCase = true) ||
                        it.name.equals(label.trim().replace(' ', '_'), ignoreCase = true)
            }
    }
}

/**
 * The care requirements for a rescued animal.
 * Captures medical needs, enclosure type, equipment and staff skills (Features c, e, f).
 *
 * Immutable: use [withSpecialConditions] to change the notes.
 * Identity is defined by [requirementId].
 */
class CareRequirement(
    val requirementId: String,
    val animalSpecies: String,
    val enclosureTypeNeeded: EnclosureType,
    val minimumSpaceSqMeters: Double,
    val medicalAttentionNeeded: Boolean = false,
    requiredEquipment: Collection<String> = emptyList(),   // e.g. "Incubator", "Feeding Tube"
    requiredStaffSkills: Collection<String> = emptyList(), // e.g. "Avian Handling", "Medication Admin"
    val specialConditions: String = ""                     // e.g. "Quiet environment, thick gloves"
) {
    val requiredEquipment: List<String> = requiredEquipment.cleaned()
    val requiredStaffSkills: List<String> = requiredStaffSkills.cleaned()

    init {
        require(requirementId.isNotBlank()) { "requirementId must not be blank" }
        require(animalSpecies.isNotBlank()) { "animalSpecies must not be blank" }
        require(minimumSpaceSqMeters.isFinite() && minimumSpaceSqMeters > 0.0) {
            "minimumSpaceSqMeters must be a positive number, was $minimumSpaceSqMeters"
        }
    }

    /** Does the enclosure type match? */
    fun satisfiesEnclosure(enclosureType: EnclosureType): Boolean =
        enclosureType == enclosureTypeNeeded

    
    fun satisfiesEnclosure(enclosureType: EnclosureType, availableSpaceSqMeters: Double): Boolean =
        satisfiesEnclosure(enclosureType) && availableSpaceSqMeters >= minimumSpaceSqMeters

    /** Skills this staff member lacks. Empty means they qualify. Useful for UI feedback. */
    fun missingSkills(staff: Staff): List<String> =
        requiredStaffSkills.filterNot(staff::hasSkillOrQualification)

    fun staffQualifies(staff: Staff): Boolean = staff.hasAll(requiredStaffSkills)

    /** Equipment required but not present in the given inventory (case-insensitive). */
    fun missingEquipment(available: Collection<String>): List<String> {
        val have = available.map { it.normalise() }.toSet()
        return requiredEquipment.filter { it.normalise() !in have }
    }

    fun hasRequiredEquipment(available: Collection<String>): Boolean =
        missingEquipment(available).isEmpty()

    /** Returns a copy with updated notes, leaving this instance unchanged. */
    fun withSpecialConditions(conditions: String) = CareRequirement(
        requirementId, animalSpecies, enclosureTypeNeeded, minimumSpaceSqMeters,
        medicalAttentionNeeded, requiredEquipment, requiredStaffSkills, conditions.trim()
    )

    override fun equals(other: Any?): Boolean =
        this === other || (other is CareRequirement && requirementId == other.requirementId)

    override fun hashCode(): Int = requirementId.hashCode()

    override fun toString(): String =
        "CareRequirement(id=$requirementId, species=$animalSpecies, " +
                "enclosure=${enclosureTypeNeeded.displayName}, minSpace=$minimumSpaceSqMeters m², " +
                "medical=$medicalAttentionNeeded)"
}