package domain.care

import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID

enum class CareActivityType {
    HEALTH_ASSESSMENT,
    FEEDING,
    MEDICATION,
    ENCLOSURE_CLEANING,
    EXERCISE,
    REHABILITATION,
    FOLLOW_UP_ASSESSMENT,
    OTHER
}

enum class CareActivityStatus {
    UNSCHEDULED,
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

data class TimeWindow(
    val earliestStart: LocalDateTime,
    val latestFinish: LocalDateTime
) {
    init {
        require(latestFinish.isAfter(earliestStart)) {
            "Latest finish must be strictly after earliest start."
        }
    }

    fun canContain(start: LocalDateTime, duration: Duration): Boolean {
        val finish = start.plus(duration)
        return !start.isBefore(earliestStart) && !finish.isAfter(latestFinish)
    }
}

data class CareActivity(
    val id: UUID = UUID.randomUUID(),
    val animalId: UUID,
    val name: String,
    val type: CareActivityType,
    val duration: Duration,
    val permittedWindow: TimeWindow,
    val resourceRequirements: List<ResourceRequirement> = emptyList(),
    val prerequisiteActivityIds: Set<UUID> = emptySet(),
    val notes: String = "",
    val status: CareActivityStatus = CareActivityStatus.UNSCHEDULED
) {
    init {
        require(name.isNotBlank()) { "Activity name cannot be blank." }
        require(!duration.isZero && !duration.isNegative) { "Activity duration must be positive." }
        require(id !in prerequisiteActivityIds) { "An activity cannot depend on itself." }
        require(resourceRequirements.all { it.isValid() }) { "All resource requirements must be valid." }
    }

    fun changeStatus(newStatus: CareActivityStatus): CareActivity {
        val isLegal = when (this.status) {
            CareActivityStatus.UNSCHEDULED -> newStatus == CareActivityStatus.SCHEDULED || newStatus == CareActivityStatus.CANCELLED
            CareActivityStatus.SCHEDULED -> newStatus == CareActivityStatus.IN_PROGRESS || newStatus == CareActivityStatus.CANCELLED || newStatus == CareActivityStatus.UNSCHEDULED
            CareActivityStatus.IN_PROGRESS -> newStatus == CareActivityStatus.COMPLETED || newStatus == CareActivityStatus.CANCELLED
            CareActivityStatus.COMPLETED, CareActivityStatus.CANCELLED -> false
        }
        require(isLegal) { "Illegal status transition from ${this.status} to $newStatus." }
        return copy(status = newStatus)
    }
}

