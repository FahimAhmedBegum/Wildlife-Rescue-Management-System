
import java.time.LocalDateTime

object ScalaSchedulerBridge {

    fun generate(
        activities: List<CareActivity>,
        allocations: Map<String, ResourceAllocation>
    ): List<ScheduledCareActivity> {

        require(activities.map { it.id }.distinct().size == activities.size) {
            "Duplicate activity IDs"
        }

        require(activities.all { allocations.containsKey(it.id) }) {
            "Every activity must have a resource allocation"
        }

        // Prepare input for the Scala scheduler.
        val scalaActivities = activities.map { activity ->
            val allocation = allocations.getValue(activity.id)

            val resources = buildSet {
                allocation.staffIds.forEach { add("staff:$it") }
                allocation.equipmentIds.forEach { add("equipment:$it") }
                allocation.facilityId?.let { add("facility:$it") }
            }

            ScalaInput(
                activity.id,
                activity.permittedWindow.earliestStart,
                activity.permittedWindow.latestFinish,
                activity.duration,
                resources,
                activity.prerequisiteActivityIds
            )
        }

        // Invoke Scala without a compile-time dependency.
        val schedulerClass = Class.forName("CarePlanGenerator$")
        val scheduler = schedulerClass.getField("MODULE$").get(null)

        val scalaList = scala.collection.immutable.List.from(
            scala.jdk.javaapi.CollectionConverters.asScala(scalaActivities)
        )

        // A typed adapter is still needed because ScalaInput is
        // not the tuple type expected by generateSchedule.
        TODO("Add typed Scala adapter for scheduler invocation")
    }

    private data class ScalaInput(
        val id: String,
        val earliest: LocalDateTime,
        val latest: LocalDateTime,
        val duration: java.time.Duration,
        val resources: Set<String>,
        val prerequisites: Set<String>
    )
}
