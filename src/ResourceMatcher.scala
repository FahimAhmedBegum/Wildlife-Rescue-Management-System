import scala.jdk.CollectionConverters._

final case class ResourceMatch(
                                facility: Facility,
                                equipment: List[Equipment],
                                team: List[Staff],
                                score: Int = 0
                              ) {
  def staff: Staff = team.head
  def equipmentIdsAsJava: java.util.List[String] = equipment.map(_.getEquipmentId).asJava
  def staffIdsAsJava: java.util.List[String]     = team.map(_.getStaffId).asJava

  def toResourceAllocation: ResourceAllocation =
    new ResourceAllocation(
      team.map(_.getStaffId).toSet.asJava,
      equipment.map(_.getEquipmentId).toSet.asJava,
      facility.getFacilityId
    )
}

object ResourceMatcher {

  private final case class FacilityNeed(
                                         enclosureType: String,
                                         minTotalCapacity: Double,
                                         minFreeCapacity: Double,
                                         species: Option[String]
                                       )
  private final case class EquipmentNeed(equipmentType: String, quantity: Int)
  private final case class StaffNeed(role: Option[String], skills: List[String])

  private final case class Need(
                                 species: String,
                                 facility: List[FacilityNeed],
                                 equipment: List[EquipmentNeed],
                                 staff: List[StaffNeed]
                               )

  private val MaxAlternatives = 5

  private def norm(s: String): String = Option(s).fold("")(_.trim.toLowerCase)
  private def same(a: String, b: String): Boolean = norm(a) == norm(b)
  private def toScala[A](c: java.util.Collection[A]): List[A] =
    Option(c).fold(List.empty[A])(_.asScala.toList)
  private def strings(c: java.util.Collection[String]): List[String] =
    toScala(c).map(_.trim).filter(_.nonEmpty)

  private def fromCareRequirement(animal: Animal, r: CareRequirement): Need =
    Need(
      species   = norm(animal.getSpecies),
      facility  = List(FacilityNeed(norm(r.getEnclosureTypeNeeded), r.getMinimumSpaceSqMeters.toDouble, 1, None)),
      equipment = strings(r.getRequiredEquipment).map(EquipmentNeed(_, 1)),
      staff     = List(StaffNeed(None, strings(r.getRequiredStaffSkills)))
    )

  private def fromRequirements(animal: Animal, reqs: List[ResourceRequirement]): Need = {
    val facility = reqs.collect {
      case fr: FacilityRequirement if fr.isValid =>
        FacilityNeed(norm(fr.getFacilityType), 0, fr.getMinimumCapacity.toDouble.max(1), Some(norm(fr.getSuitableSpecies)))
    }
    val equipment = reqs.collect {
      case er: EquipmentRequirement if er.isValid =>
        EquipmentNeed(er.getEquipmentType, er.getQuantity.max(1))
    }
    val staff = reqs.collect {
      case sr: StaffRequirement if sr.isValid =>
        List.fill(sr.getNumberOfStaff.max(1))(StaffNeed(Some(norm(sr.getRole)), strings(sr.getRequiredSkills)))
    }.flatten

    Need(
      species   = norm(animal.getSpecies),
      facility  = if (facility.isEmpty) List(FacilityNeed("", 0, 1, None)) else facility,
      equipment = equipment,
      staff     = if (staff.isEmpty) List(StaffNeed(None, Nil)) else staff
    )
  }

  private def freeSlots(f: Facility, alloc: FacilityAllocationManager): Int =
    f.getCapacity - alloc.getAllocatedCount(f.getFacilityId)

  private def supportsSpecies(f: Facility, species: String): Boolean =
    toScala(f.getSuitableSpecies).exists(s => norm(s) == species)

  private def hasEnclosure(f: Facility, enclosure: String): Boolean =
    enclosure.isEmpty ||
      toScala(f.getAvailableFacilities).exists(a => norm(a) == enclosure) ||
      norm(f.getName).contains(enclosure)

  private def facilityOk(f: Facility, need: Need, alloc: FacilityAllocationManager): Boolean = {
    val free = freeSlots(f, alloc)
    free > 0 &&
      supportsSpecies(f, need.species) &&
      need.facility.forall { fn =>
        f.getCapacity >= fn.minTotalCapacity &&
          free >= fn.minFreeCapacity &&
          fn.species.forall(s => s.isEmpty || supportsSpecies(f, s)) &&
          hasEnclosure(f, fn.enclosureType)
      }
  }

  private def staffCandidates(sn: StaffNeed, all: List[Staff]): List[Staff] =
    all.filter { s =>
      val creds = (toScala(s.getSkills) ++ toScala(s.getQualifications)).map(norm).toSet
      s.isAvailable &&
        sn.role.forall(r => r.isEmpty || norm(s.getRole) == r) &&
        sn.skills.forall(sk => creds.contains(norm(sk)))
    }

  private def equipmentCandidates(en: EquipmentNeed, f: Facility, all: List[Equipment]): List[Equipment] =
    all
      .filter(e => e.getAvailability && e.getQuantity >= en.quantity && same(e.getEquipmentType, en.equipmentType))
      .sortBy(e => if (same(e.getLocation, f.getLocation)) 0 else 1)

  private def assign[A, N](needs: List[N], candidates: N => List[A], id: A => String, limit: Int): List[List[A]] =
    needs.foldLeft(List(List.empty[A])) { (partials, need) =>
      (for {
        chosen <- partials
        item   <- candidates(need) if !chosen.exists(c => id(c) == id(item))
      } yield chosen :+ item).take(limit)
    }

  private def score(f: Facility, eq: List[Equipment], free: Int): Int =
    eq.count(e => same(e.getLocation, f.getLocation)) * 10 + free.min(5)

  private def run(
                   need: Need,
                   facilities: List[Facility],
                   equipment: List[Equipment],
                   staff: List[Staff],
                   alloc: FacilityAllocationManager
                 ): List[ResourceMatch] = {
    val teams = assign[Staff, StaffNeed](need.staff, staffCandidates(_, staff), _.getStaffId, MaxAlternatives)

    (for {
      facility <- facilities.filter(facilityOk(_, need, alloc))
      kit      <- assign[Equipment, EquipmentNeed](
        need.equipment, equipmentCandidates(_, facility, equipment), _.getEquipmentId, MaxAlternatives)
      team     <- teams
    } yield ResourceMatch(facility, kit, team, score(facility, kit, freeSlots(facility, alloc))))
      .sortBy(m => -m.score)
  }

  def findMatches(
                   animal: Animal,
                   requirement: CareRequirement,
                   facilities: java.util.List[Facility],
                   equipmentList: java.util.List[Equipment],
                   staffList: java.util.List[Staff],
                   allocationManager: FacilityAllocationManager
                 ): java.util.List[ResourceMatch] =
    run(fromCareRequirement(animal, requirement),
      toScala(facilities), toScala(equipmentList), toScala(staffList), allocationManager).asJava

  def findMatchesFromRequirements(
                                   animal: Animal,
                                   requirements: java.util.List[ResourceRequirement],
                                   facilities: java.util.List[Facility],
                                   equipmentList: java.util.List[Equipment],
                                   staffList: java.util.List[Staff],
                                   allocationManager: FacilityAllocationManager
                                 ): java.util.List[ResourceMatch] =
    run(fromRequirements(animal, toScala(requirements)),
      toScala(facilities), toScala(equipmentList), toScala(staffList), allocationManager).asJava

  def explainNoMatch(
                      animal: Animal,
                      requirement: CareRequirement,
                      facilities: java.util.List[Facility],
                      equipmentList: java.util.List[Equipment],
                      staffList: java.util.List[Staff],
                      allocationManager: FacilityAllocationManager
                    ): java.util.List[String] = {
    val need  = fromCareRequirement(animal, requirement)
    val facs  = toScala(facilities)
    val okFac = facs.filter(facilityOk(_, need, allocationManager))

    val facilityMsg =
      if (okFac.isEmpty)
        List(s"No facility supports '${animal.getSpecies}' with the required enclosure/space and a free slot.")
      else Nil

    val staffMsg = need.staff.flatMap { sn =>
      if (staffCandidates(sn, toScala(staffList)).isEmpty) {
        val label = if (sn.skills.isEmpty) "(any)" else sn.skills.mkString(", ")
        List(s"No available staff with skills: $label.")
      } else Nil
    }

    val equipMsg = need.equipment.flatMap { en =>
      if (!toScala(equipmentList).exists(e =>
        e.getAvailability && e.getQuantity >= en.quantity && same(e.getEquipmentType, en.equipmentType)))
        List(s"No available equipment of type '${en.equipmentType}'.")
      else Nil
    }

    (facilityMsg ++ staffMsg ++ equipMsg).asJava
  }
}