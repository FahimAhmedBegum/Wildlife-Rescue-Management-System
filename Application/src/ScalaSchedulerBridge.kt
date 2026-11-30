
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


// Convert each ScalaInput into the six-element Scala tuple
// expected by CarePlanGenerator.generateSchedule().

        val tupleActivities: List<
                scala.Tuple6<
                        String,
                        LocalDateTime,
                        LocalDateTime,
                        java.time.Duration,
                        scala.collection.immutable.Set<String>,
                        scala.collection.immutable.Set<String>
                        >
                > = scalaActivities.map { activity ->

            val resources: scala.collection.immutable.Set<String> =
                scala.jdk.javaapi.CollectionConverters
                    .asScala(activity.resources)
                    .toSet()

            val prerequisites: scala.collection.immutable.Set<String> =
                scala.jdk.javaapi.CollectionConverters
                    .asScala(activity.prerequisites)
                    .toSet()

            scala.Tuple6(
                activity.id,
                activity.earliest,
                activity.latest,
                activity.duration,
                resources,
                prerequisites
            )
        }


// Convert the tuples into a Scala immutable List.
        val scalaList = scala.collection.immutable.List.from(
            scala.jdk.javaapi.CollectionConverters.asScala(tupleActivities)
        )

// Find the generateSchedule method.
        val method = schedulerClass.methods.first {
            it.name == "generateSchedule" && it.parameterCount == 2
        }

// Invoke the original Scala scheduling algorithm.
        @Suppress("UNCHECKED_CAST")
        val generated = method.invoke(
            scheduler,
            scalaList,
            15L
        ) as scala.collection.immutable.List<
                scala.Tuple3<String, LocalDateTime, LocalDateTime>
                >

// Convert the generated Scala schedule into Kotlin objects.
        val result = mutableListOf<ScheduledCareActivity>()

        val activityMap = activities.associateBy { it.id }
        val iterator = generated.iterator()

        while (iterator.hasNext()) {

            val scheduled = iterator.next()

            val activity = activityMap.getValue(scheduled._1())
            val allocation = allocations.getValue(activity.id)

            result.add(
                ScheduledCareActivity(
                    activity = activity,
                    startTime = scheduled._2(),
                    allocation = allocation
                )
            )
        }

        return result.sortedBy { it.startTime }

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
