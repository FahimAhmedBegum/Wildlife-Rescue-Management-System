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
        require(activity.permittedWindow.canContain(startTime, activity.duration)) {
            "Scheduled activity must fit inside its permitted time window."
        }
    }

    fun overlaps(other: ScheduledCareActivity): Boolean =
        startTime < other.endTime && other.startTime < endTime

    fun hasResourceConflict(other: ScheduledCareActivity): Boolean {
        if (!overlaps(other)) return false

        val staffConflict = allocation.staffIds.intersect(other.allocation.staffIds).isNotEmpty()
        val equipmentConflict = allocation.equipmentIds.intersect(other.allocation.equipmentIds).isNotEmpty()
        val facilityConflict = allocation.facilityId != null && allocation.facilityId == other.allocation.facilityId

        return staffConflict || equipmentConflict || facilityConflict
    }
}

enum class CarePlanStatus {
    DRAFT, GENERATED, APPROVED, ACTIVE, COMPLETED, CANCELLED
}

class CarePlan(
    val id: UUID = UUID.randomUUID(),
    val planDate: LocalDate,
    val animalIds: Set<UUID>,
    initialActivities: List<ScheduledCareActivity> = emptyList(),
    var status: CarePlanStatus = CarePlanStatus.DRAFT
) {
    private val mutableActivities = initialActivities.toMutableList()

    val activities: List<ScheduledCareActivity>
        get() = mutableActivities.sortedBy { it.startTime }.toList()

    init {
        require(animalIds.isNotEmpty()) { "A care plan must contain at least one animal." }
        val errors = validate()
        require(errors.isEmpty()) { "Initial care plan validation failed: ${errors.joinToString("; ")}" }
    }

    fun addActivity(candidate: ScheduledCareActivity) {
        require(candidate.activity.animalId in animalIds) { "Activity animal does not belong to this care plan." }
        require(mutableActivities.none { it.activity.id == candidate.activity.id }) { "Duplicate activity ID found." }
        require(mutableActivities.none { it.hasResourceConflict(candidate) }) { "Resource conflict detected for candidate activity." }

        for (prereqId in candidate.activity.prerequisiteActivityIds) {
            val prereq = mutableActivities.find { it.activity.id == prereqId }
            requireNotNull(prereq) { "Prerequisite activity $prereqId not found in plan." }
            require(!candidate.startTime.isBefore(prereq.endTime)) { "Dependent activity starts before prerequisite finishes." }
        }

        mutableActivities.add(candidate)
    }

    fun removeActivity(activityId: UUID): Boolean {
        require(status == CarePlanStatus.DRAFT || status == CarePlanStatus.GENERATED) {
            "Cannot remove activities from a plan with status $status."
        }
        val hasDependents = mutableActivities.any { activityId in it.activity.prerequisiteActivityIds }
        require(!hasDependents) { "Cannot remove activity; other tasks depend on it." }

        return mutableActivities.removeIf { it.activity.id == activityId }
    }

    fun validate(): List<String> {
        val errors = mutableListOf<String>()
        val activityMap = mutableActivities.associateBy { it.activity.id }

        if (mutableActivities.size != activityMap.size) {
            errors.add("Duplicate activity IDs exist in the plan.")
        }

        for (i in mutableActivities.indices) {
            for (j in i + 1 until mutableActivities.size) {
                if (mutableActivities[i].hasResourceConflict(mutableActivities[j])) {
                    errors.add("Resource conflict between '${mutableActivities[i].activity.name}' and '${mutableActivities[j].activity.name}'.")
                }
            }
        }

        for (act in mutableActivities) {
            if (act.activity.animalId !in animalIds) {
                errors.add("Activity '${act.activity.name}' belongs to an unassigned animal.")
            }
            for (prereqId in act.activity.prerequisiteActivityIds) {
                val prereq = activityMap[prereqId]
                if (prereq == null) {
                    errors.add("Missing prerequisite activity ID $prereqId for '${act.activity.name}'.")
                } else if (act.startTime.isBefore(prereq.endTime)) {
                    errors.add("Activity '${act.activity.name}' starts before prerequisite '${prereq.activity.name}' finishes.")
                }
            }
        }
        return errors
    }
}
