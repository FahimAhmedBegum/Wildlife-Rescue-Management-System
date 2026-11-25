
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

object PersistenceTest {

    @JvmStatic
    fun main(args: Array<String>) {

        val testFile = File.createTempFile("wildlife_test", ".dat")
        val persistenceManager = PersistenceManager(testFile.absolutePath)

        val appData = AppData()

        val admissionManager = AnimalAdmissionManager(appData)
        val allocationManager = FacilityAllocationManager(appData)

        try {

            // Sample rescue case
            appData.rescueCases.add(
                RescueCase(
                    "A01",
                    "25/11/2026",
                    "London",
                    "Fox",
                    1,
                    "Injured leg",
                    "Requires treatment",
                    listOf("Medication"),
                    "Open",
                    "Found in a garden"
                )
            )

            // Sample animal
            val animal = Animal(
                "B01",
                "A01",
                "Fox",
                "Injured leg",
                listOf("Medication"),
                "In Rehabilitation"
            )

            check(
                admissionManager.registerAnimal(
                    animal,
                    appData.rescueCases
                )
            )

            // Sample facility
            appData.facilities.add(
                Facility(
                    "C01",
                    "Rehabilitation Centre",
                    "London",
                    10,
                    listOf("Fox"),
                    listOf("Enclosure")
                )
            )

            // Sample equipment
            appData.equipment.add(
                Equipment(
                    "D01",
                    "Animal Carrier",
                    5,
                    "London",
                    true
                )
            )

            // Sample staff member
            appData.staff.add(
                Staff(
                    "E01",
                    "Test Staff",
                    "Veterinarian",
                    listOf("Animal Care"),
                    listOf("Veterinary Medicine")
                )
            )

            // Sample animal allocation
            check(
                allocationManager.assignAnimal(
                    "B01",
                    "C01",
                    appData.animals,
                    appData.facilities
                )
            )

            // Sample care requirement
            appData.careRequirements.add(
                CareRequirement(
                    "F01",
                    "Fox",
                    "Enclosure",
                    5,
                    true,
                    listOf("Animal Carrier"),
                    listOf("Animal Care")
                )
            )

            // Sample resource requirements
            val facilityRequirement = FacilityRequirement(
                "Enclosure",
                1,
                "Fox",
                "Suitable enclosure"
            )

            val equipmentRequirement = EquipmentRequirement(
                "Animal Carrier",
                1,
                "Safe animal transport"
            )

            val staffRequirement = StaffRequirement(
                "Veterinarian",
                setOf("Animal Care"),
                1,
                "Medical treatment"
            )

            appData.resourceRequirements.add(facilityRequirement)
            appData.resourceRequirements.add(equipmentRequirement)
            appData.resourceRequirements.add(staffRequirement)

            // Sample resource allocation
            val allocation = ResourceAllocation(
                setOf("E01"),
                setOf("D01"),
                "C01"
            )

            appData.resourceAllocations.add(allocation)

            // Sample care activity
            val startTime = LocalDateTime.of(
                2026, 11, 25, 10, 0
            )

            val activity = CareActivity(
                id = "G01",
                animalId = "B01",
                name = "Medication",
                type = CareActivityType.MEDICATION,
                duration = Duration.ofMinutes(30),
                permittedWindow = TimeWindow(
                    startTime,
                    startTime.plusHours(2)
                ),
                resourceRequirements = listOf(
                    facilityRequirement,
                    equipmentRequirement,
                    staffRequirement
                ),
                status = CareActivityStatus.SCHEDULED
            )

            appData.careActivities.add(activity)

            // Sample scheduled activity
            val scheduledActivity = ScheduledCareActivity(
                activity,
                startTime,
                allocation
            )

            // Sample care plan
            val carePlan = CarePlan(
                "H01",
                LocalDate.of(2026, 11, 25),
                setOf("B01"),
                listOf(scheduledActivity),
                CarePlanStatus.GENERATED
            )

            appData.carePlans.add(carePlan)

            // Save application data
            val saved = persistenceManager.saveData(appData)

            check(saved) { "Save test failed" }
            println("Save test passed")

            // Load application data
            val loadedData = PersistenceManager(
                testFile.absolutePath
            ).loadData()

            check(loadedData.rescueCases == appData.rescueCases)
            println("Rescue case test passed")

            check(loadedData.animals == appData.animals)
            println("Animal test passed")

            check(loadedData.facilities == appData.facilities)
            println("Facility test passed")

            check(loadedData.equipment == appData.equipment)
            println("Equipment test passed")

            check(loadedData.staff == appData.staff)
            println("Staff test passed")

            check(
                loadedData.animalFacilityAllocations ==
                        appData.animalFacilityAllocations
            )
            println("Animal allocation test passed")

            check(
                loadedData.careRequirements ==
                        appData.careRequirements
            )
            println("Care requirement test passed")

            check(
                loadedData.resourceRequirements ==
                        appData.resourceRequirements
            )
            println("Resource requirement test passed")

            check(
                loadedData.resourceAllocations ==
                        appData.resourceAllocations
            )
            println("Resource allocation test passed")

            check(
                loadedData.careActivities ==
                        appData.careActivities
            )
            println("Care activity test passed")

            // Compare care plan properties
            check(loadedData.carePlans.size == 1)

            val loadedCarePlan = loadedData.carePlans.first()

            check(loadedCarePlan.id == carePlan.id)
            check(loadedCarePlan.planDate == carePlan.planDate)
            check(loadedCarePlan.animalIds == carePlan.animalIds)
            check(loadedCarePlan.activities == carePlan.activities)
            check(loadedCarePlan.status == carePlan.status)

            println("Care plan test passed")

            println("All persistence tests passed")

        } finally {

            testFile.delete()
        }
    }
}
