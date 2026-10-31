package uk.ac.greenwich.wildlife.domain

import java.util.Locale

enum class StaffRole(val displayName: String) {
    VETERINARIAN("Veterinarian"),
    ANIMAL_CARETAKER("Animal Caretaker"),
    RESCUE_COORDINATOR("Rescue Coordinator")
}

enum class AssignmentResult { ASSIGNED, NOT_AVAILABLE, ALREADY_ASSIGNED }

/**
 * A staff member at the wildlife rescue centre.
 * Captures role, skills, qualifications, and availability (Features b, c, f).
 *
 * Identity is defined by [staffId]; two Staff with the same id are equal.
 * This is a regular class (not a data class) because it holds mutable state.
 */
class Staff(
    val staffId: String,
    val name: String,
    val role: StaffRole,
    skills: Collection<String> = emptyList(),          // e.g. "Wildlife Handling", "Surgery"
    qualifications: Collection<String> = emptyList(),  // e.g. "RCVS Registered Vet", "First Aid"
    isAvailable: Boolean = true
) {
    val skills: List<String> = skills.cleaned()
    val qualifications: List<String> = qualifications.cleaned()

    /** Whether the person is on duty / able to take work. */
    var isAvailable: Boolean = isAvailable

    private val assignedActivities: MutableSet<String> = linkedSetOf()

    // Pre-normalised for fast, case-insensitive lookups
    private val normalisedCredentials: Set<String> =
        (this.skills + this.qualifications).map { it.normalise() }.toSet()

    init {
        require(staffId.isNotBlank()) { "staffId must not be blank" }
        require(name.isNotBlank()) { "name must not be blank" }
    }

    fun hasSkillOrQualification(requirement: String): Boolean =
        requirement.normalise() in normalisedCredentials

    /** True if the staff member holds every one of the given requirements. */
    fun hasAll(requirements: Collection<String>): Boolean =
        requirements.all(::hasSkillOrQualification)

    /** True if the staff member holds at least one of the given requirements. */
    fun hasAny(requirements: Collection<String>): Boolean =
        requirements.any(::hasSkillOrQualification)

    /** Assigns an activity, reporting why it failed if it did. */
    fun assignActivity(activityId: String): AssignmentResult {
        require(activityId.isNotBlank()) { "activityId must not be blank" }
        return when {
            !isAvailable -> AssignmentResult.NOT_AVAILABLE
            !assignedActivities.add(activityId) -> AssignmentResult.ALREADY_ASSIGNED
            else -> AssignmentResult.ASSIGNED
        }
    }

    fun removeActivity(activityId: String): Boolean = assignedActivities.remove(activityId)

    /** Read-only snapshot of currently assigned activity IDs. */
    fun getAssignedActivities(): List<String> = assignedActivities.toList()

    override fun equals(other: Any?): Boolean =
        this === other || (other is Staff && staffId == other.staffId)

    override fun hashCode(): Int = staffId.hashCode()

    override fun toString(): String =
        "Staff(staffId=$staffId, name=$name, role=${role.displayName}, available=$isAvailable)"
}

private fun String.normalise() = trim().lowercase(Locale.ROOT)

private fun Collection<String>.cleaned(): List<String> =
    map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.normalise() }