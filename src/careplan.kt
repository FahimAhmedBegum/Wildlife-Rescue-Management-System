
import java.time.LocalDate
import java.time.LocalDateTime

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

    fun overlaps(other: ScheduledCareActivity): Boolean {
        return startTime < other.endTime &&
                other.startTime < endTime
    }

    fun hasResourceConflict(other: ScheduledCareActivity): Boolean {

        if (!overlaps(other)) return false

        val staffConflict =
            allocation.staffIds.intersect(other.allocation.staffIds).isNotEmpty()

        val equipmentConflict =
            allocation.equipmentIds.intersect(other.allocation.equipmentIds).isNotEmpty()

        val facilityConflict =
            allocation.facilityId != null &&
                    allocation.facilityId == other.allocation.facilityId

        return staffConflict || equipmentConflict || facilityConflict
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
    val id: String,
    val planDate: LocalDate,
    val animalIds: Set<String>,
    initialActivities: List<ScheduledCareActivity> = emptyList(),
    var status: CarePlanStatus = CarePlanStatus.DRAFT
) {

    private val mutableActivities = initialActivities.toMutableList()

    val activities: List<ScheduledCareActivity>
        get() = mutableActivities.sortedBy { it.startTime }

    init {
        require(id.isNotBlank()) {
            "Care plan ID cannot be blank."
        }

        require(animalIds.isNotEmpty()) {
            "A care plan must contain at least one animal."
        }

        val errors = validate()

        require(errors.isEmpty()) {
            "Initial care plan validation failed: ${errors.joinToString("; ")}"
        }
    }

    fun addActivity(candidate: ScheduledCareActivity) {

        require(candidate.activity.animalId in animalIds) {
            "Activity animal does not belong to this care plan."
        }

        require(mutableActivities.none {
            it.activity.id == candidate.activity.id
        }) {
            "Duplicate activity ID found."
        }

        require(mutableActivities.none {
            it.hasResourceConflict(candidate)
        }) {
            "Resource conflict detected for candidate activity."
        }

        for (prereqId in candidate.activity.prerequisiteActivityIds) {

            val prerequisite = mutableActivities.find {
                it.activity.id == prereqId
            }

            requireNotNull(prerequisite) {
                "Prerequisite activity $prereqId not found in plan."
            }

            require(!candidate.startTime.isBefore(prerequisite.endTime)) {
                "Dependent activity starts before prerequisite finishes."
            }
        }

        mutableActivities.add(candidate)
    }

    fun removeActivity(activityId: String): Boolean {

        require(status == CarePlanStatus.DRAFT ||
                status == CarePlanStatus.GENERATED) {
            "Cannot remove activities from a plan with status $status."
        }

        val hasDependents = mutableActivities.any {
            activityId in it.activity.prerequisiteActivityIds
        }

        require(!hasDependents) {
            "Cannot remove activity; other tasks depend on it."
        }

        return mutableActivities.removeIf {
            it.activity.id == activityId
        }
    }

    fun validate(): List<String> {

        val errors = mutableListOf<String>()

        val activityMap = mutableActivities.associateBy {
            it.activity.id
        }

        if (mutableActivities.size != activityMap.size) {
            errors.add("Duplicate activity IDs exist in the plan.")
        }

        for (i in mutableActivities.indices) {

            for (j in i + 1 until mutableActivities.size) {

                if (mutableActivities[i].hasResourceConflict(mutableActivities[j])) {
                    errors.add(
                        "Resource conflict between '${mutableActivities[i].activity.name}' " +
                                "and '${mutableActivities[j].activity.name}'."
                    )
                }
            }
        }

        for (scheduledActivity in mutableActivities) {

            val activity = scheduledActivity.activity

            if (activity.animalId !in animalIds) {
                errors.add(
                    "Activity '${activity.name}' belongs to an unassigned animal."
                )
            }

            for (prereqId in activity.prerequisiteActivityIds) {

                val prerequisite = activityMap[prereqId]

                if (prerequisite == null) {
                    errors.add(
                        "Missing prerequisite activity ID $prereqId for '${activity.name}'."
                    )
                } else if (scheduledActivity.startTime.isBefore(prerequisite.endTime)) {
                    errors.add(
                        "Activity '${activity.name}' starts before prerequisite " +
                                "'${prerequisite.activity.name}' finishes."
                    )
                }
            }
        }

        return errors
    }

    fun validateResourceRequirements(
        staffList: List<Staff>,
        equipmentList: List<Equipment>,
        facilityList: List<Facility>
    ): List<String> {

        val errors = mutableListOf<String>()

        for (scheduled in mutableActivities) {

            val activity = scheduled.activity
            val allocation = scheduled.allocation

            val allocatedStaff = staffList.filter {
                it.staffId in allocation.staffIds
            }

            val allocatedEquipment = equipmentList.filter {
                it.equipmentId in allocation.equipmentIds
            }

            val allocatedFacility = facilityList.find {
                it.facilityId == allocation.facilityId
            }

            for (requirement in activity.resourceRequirements) {

                when (requirement) {

                    is StaffRequirement -> {

                        val matchingStaff = allocatedStaff.filter { staff ->
                            staff.isAvailable &&
                                    staff.role.equals(requirement.role, ignoreCase = true) &&
                                    requirement.requiredSkills.all { skill ->
                                        staff.skills.any {
                                            it.equals(skill, ignoreCase = true)
                                        }
                                    }
                        }

                        if (matchingStaff.size < requirement.numberOfStaff) {
                            errors.add(
                                "Insufficient suitable staff for '${activity.name}'."
                            )
                        }
                    }

                    is EquipmentRequirement -> {

                        val matchingEquipment = allocatedEquipment.filter { equipment ->
                            equipment.availability &&
                                    equipment.equipmentType.equals(
                                        requirement.equipmentType,
                                        ignoreCase = true
                                    )
                        }

                        val totalQuantity = matchingEquipment.sumOf {
                            it.quantity
                        }

                        if (totalQuantity < requirement.quantity) {
                            errors.add(
                                "Insufficient ${requirement.equipmentType} for '${activity.name}'."
                            )
                        }
                    }

                    is FacilityRequirement -> {

                        val facility = allocatedFacility

                        if (facility == null ||
                            !facility.availableFacilities.any {
                                it.equals(requirement.facilityType, ignoreCase = true)
                            } ||
                            facility.capacity < requirement.minimumCapacity ||
                            !facility.suitableSpecies.any {
                                it.equals(requirement.suitableSpecies, ignoreCase = true)
                            }
                        ) {
                            errors.add(
                                "No suitable facility allocated for '${activity.name}'."
                            )
                        }
                    }
                }
            }
        }

        return errors
    }
}
