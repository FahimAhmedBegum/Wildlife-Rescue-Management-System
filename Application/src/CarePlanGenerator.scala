

object CarePlanGenerator {
  def isStaffAvailable(
                        existingBookings: List[(Int, Int)],
                        start: Int,
                        end: Int
                      ): Boolean = {
    existingBookings.forall { case (bookedStart, bookedEnd) =>
      end <= bookedStart || start >= bookedEnd
    }
  }

  def fitsPermittedWindow(
                           earliestStart: java.time.LocalDateTime,
                           latestFinish: java.time.LocalDateTime,
                           start: java.time.LocalDateTime,
                           duration: java.time.Duration
                         ): Boolean = {
    val finish = start.plus(duration)

    !start.isBefore(earliestStart) &&
      !finish.isAfter(latestFinish)
  }
  def prerequisitesCompleted(
                              requiredIds: Set[String],
                              completedIds: Set[String]
                            ): Boolean = {
    requiredIds.subsetOf(completedIds)
  }
  def generateSchedule(
                        activities: List[
                          (String, java.time.LocalDateTime, java.time.LocalDateTime,
                            java.time.Duration, Set[String], Set[String])
                        ],
                        slotMinutes: Long = 15
                      ): List[(String, java.time.LocalDateTime, java.time.LocalDateTime)] = {

    require(slotMinutes > 0, "Slot interval must be positive")

    var scheduled =
      List.empty[(String, java.time.LocalDateTime,
        java.time.LocalDateTime, Set[String])]

    var remaining = activities

    while (remaining.nonEmpty) {
      var progress = false

      remaining.foreach {
        case (id, earliest, latest, duration, resources, prerequisites) =>

          val completed = scheduled.map(_._1).toSet

          if (prerequisites.subsetOf(completed)) {

            val prerequisiteFinish =
              scheduled
                .filter(s => prerequisites.contains(s._1))
                .map(_._3)
                .foldLeft(earliest) { (latestTime, finish) =>
                  if (finish.isAfter(latestTime)) finish else latestTime
                }

            var start = prerequisiteFinish
            var found = false

            while (!found && !start.plus(duration).isAfter(latest)) {

              val end = start.plus(duration)

              val conflict = scheduled.exists {
                case (_, existingStart, existingEnd, existingResources) =>
                  start.isBefore(existingEnd) &&
                    existingStart.isBefore(end) &&
                    resources.intersect(existingResources).nonEmpty
              }

              if (!conflict) {
                scheduled = scheduled :+ (id, start, end, resources)
                found = true
                progress = true
              } else {
                start = start.plusMinutes(slotMinutes)
              }
            }

            if (!found) {
              throw new IllegalArgumentException(
                s"No available time slot for activity $id"
              )
            }
          }
      }

      val scheduledIds = scheduled.map(_._1).toSet
      remaining = remaining.filterNot(a => scheduledIds.contains(a._1))

      if (!progress && remaining.nonEmpty) {
        throw new IllegalArgumentException(
          "Unresolved or circular activity prerequisites"
        )
      }
    }

    scheduled.map {
      case (id, start, end, _) => (id, start, end)
    }
  }
  def main(args: Array[String]): Unit = {

    val bookings = List((9, 10))

    println(isStaffAvailable(bookings, 8, 9))
    println(isStaffAvailable(bookings, 8, 10))


    println(isStaffAvailable(bookings, 9, 11))
    println(isStaffAvailable(bookings, 10, 11))
    val earliest = java.time.LocalDateTime.of(2026, 11, 20, 9, 0)
    val latest = java.time.LocalDateTime.of(2026, 11, 20, 17, 0)

    val duration = java.time.Duration.ofHours(1)
    val day = java.time.LocalDate.of(2026, 11, 20)

    val activities = List(
      (
        "feeding",
        day.atTime(9, 0),
        day.atTime(12, 0),
        java.time.Duration.ofMinutes(60),
        Set("staff-1"),
        Set.empty[String]
      ),
      (
        "medication",
        day.atTime(9, 0),
        day.atTime(12, 0),
        java.time.Duration.ofMinutes(30),
        Set("staff-1"),
        Set("feeding")
      )
    )

    val generated = generateSchedule(activities)

    generated.foreach {
      case (id, start, end) =>
        println(s"$id: $start to $end")
    }

    println(fitsPermittedWindow(
      earliest,
      latest,
      java.time.LocalDateTime.of(2026, 11, 20, 10, 0),
      duration
    ))

    println(fitsPermittedWindow(
      earliest,
      latest,
      java.time.LocalDateTime.of(2026, 11, 20, 17, 0),
      duration
    ))
    val required = Set("assessment", "medication")

    println(prerequisitesCompleted(
      required,
      Set("assessment", "medication")
    ))

    println(prerequisitesCompleted(
      required,
      Set("assessment")
    ))
    println("Scala is working!")
  }
}

