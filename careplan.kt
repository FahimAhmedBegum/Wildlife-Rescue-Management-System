package domain.care

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class ResourceAllocation(
    val staffIds: Set<UUID> = emptySet(),
    val equipmentIds: Set<UUID> = emptySet(),
    val facilityId: UUID? = null
)

data class ScheduledCareActivity(
    val activity: CareActivity,
    val startTime: LocalDateTime,
    val allocation: ResourceAllocation
) {
    val endTime: LocalDateTime
        get() = startTime.plus(activity.duration)

    init {
        require(
            activity.permittedWindow.canContain(startTime, activity.duration)
        ) {
            "Activity must fit inside its permitted time window"
        }
    }

    fun overlaps(other: ScheduledCareActivity): Boolean =
        startTime < other.endTime && other.startTime < endTime

    fun hasResourceConflict(other: ScheduledCareActivity): Boolean {
        // TODO: A conflict exists during overlapping times when:
        // - staff IDs intersect,
        // - equipment IDs intersect, or
        // - the same non-null facility is used.
        return TODO("Implement resource-conflict detection")
    }
}

enum class CarePlanStatus {
    DRAFT,
    GENERATED,
    APPROVED,
    ACTIVE,
    COMPLETED,
    CANCELLED
}

class CarePlan(
    val id: UUID = UUID.randomUUID(),
    val planDate: LocalDate,
    val animalIds: Set<UUID>,
    initialActivities: List<ScheduledCareActivity> = emptyList(),
    var status: CarePlanStatus = CarePlanStatus.DRAFT
) {
    private val mutableActivities =
        initialActivities.toMutableList()

    val activities: List<ScheduledCareActivity>
        get() = mutableActivities
            .sortedBy(ScheduledCareActivity::startTime)
            .toList()

    init {
        require(animalIds.isNotEmpty()) {
            "A care plan must contain at least one animal"
        }

        // TODO: Check that initialActivities contain no conflicts.
    }

    fun addActivity(candidate: ScheduledCareActivity) {
        require(candidate.activity.animalId in animalIds) {
            "Activity belongs to an animal outside this care plan"
        }

        // TODO:
        // 1. Reject duplicate activity IDs.
        // 2. Reject resource conflicts.
        // 3. Check prerequisite ordering.
        // 4. Add the candidate only after every check succeeds.
    }

    fun removeActivity(activityId: UUID): Boolean {
        // TODO: Consider whether removal should be prohibited for active or
        // completed plans and whether dependent activities must be checked.
        return TODO("Implement removal")
    }

    fun validate(): List<String> {
        val errors = mutableListOf<String>()

        // TODO:
        // - Detect duplicate activity IDs.
        // - Detect pairwise resource conflicts.
        // - Confirm every activity belongs to animalIds.
        // - Confirm prerequisites exist and finish before dependent activities.
        // - Detect circular prerequisites if necessary.

        return errors
    }
}
