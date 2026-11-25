
import java.io.File

object PersistenceTest {

    @JvmStatic
    fun main(args: Array<String>) {

        val testFile = File.createTempFile("wildlife_test", ".dat")
        val persistenceManager = PersistenceManager(testFile.absolutePath)

        val appData = AppData()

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
        appData.animals.add(
            Animal(
                "B01",
                "A01",
                "Fox",
                "Injured leg",
                listOf("Medication"),
                "In Rehabilitation"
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
        appData.animalFacilityAllocations["B01"] = "C01"

        try {

            val saved = persistenceManager.saveData(appData)

            check(saved) { "Save test failed" }
            println("Save test passed")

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

            check(loadedData == appData)

            println("All persistence tests passed")

        } finally {

            testFile.delete()
        }
    }
}
