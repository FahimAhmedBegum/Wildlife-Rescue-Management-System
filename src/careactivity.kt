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
            "Latest finish must be after earliest start"
        }
    }

    fun canContain(start: LocalDateTime, duration: Duration): Boolean {
        // TODO:
        // Calculate the finish time and check that the entire activity fits
        // between earliestStart and latestFinish.
        return TODO("Implement time-window check")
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
        require(name.isNotBlank()) { "Activity name cannot be blank" }
        require(!duration.isZero && !duration.isNegative) {
            "Activity duration must be positive"
        }
        require(id !in prerequisiteActivityIds) {
            "An activity cannot depend on itself"
        }
        require(resourceRequirements.all(ResourceRequirement::isValid)) {
            "Every resource requirement must be valid"
        }
    }

    fun changeStatus(newStatus: CareActivityStatus): CareActivity {
        // TODO:
        // Decide which status transitions are legal.
        // For example, COMPLETED should probably not return to IN_PROGRESS.
        return TODO("Implement legal status transitions")
    }
}
