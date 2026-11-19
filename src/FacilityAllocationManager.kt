class FacilityAllocationManager(
    private val appData: AppData
) {


    fun assignAnimal(
        animalId: String,
        facilityId: String,
        animals: List<Animal>,
        facilities: List<Facility>
    ): Boolean {

        val animal = animals.find {
            it.animalId.equals(animalId, ignoreCase = true)
        } ?: return false

        val facility = facilities.find {
            it.facilityId.equals(facilityId, ignoreCase = true)
        } ?: return false

        val speciesSuitable = facility.suitableSpecies.any {
            it.equals(animal.species, ignoreCase = true)
        }

        if (!speciesSuitable) {
            return false
        }

        if (appData.animalFacilityAllocations[animal.animalId] == facility.facilityId) {
            return false
        }

        val allocatedCount = appData.animalFacilityAllocations.count { (allocatedAnimalId, allocatedFacilityId) ->
            allocatedFacilityId.equals(facility.facilityId, ignoreCase = true) &&
                    !allocatedAnimalId.equals(animal.animalId, ignoreCase = true)
        }

        if (allocatedCount >= facility.capacity) {
            return false
        }

        appData.animalFacilityAllocations[animal.animalId] = facility.facilityId
        return true
    }

    fun getAllocations(): Map<String, String> {
        return appData.animalFacilityAllocations.toMap()
    }

    fun removeAllocation(animalId: String): Boolean {
        return appData.animalFacilityAllocations.remove(animalId) != null
    }

    fun isAnimalAllocated(animalId: String): Boolean {
        return appData.animalFacilityAllocations.keys.any {
            it.equals(animalId, ignoreCase = true)
        }
    }

    fun getAllocatedCount(facilityId: String): Int {
        return appData.animalFacilityAllocations.count { (_, allocatedFacilityId) ->
            allocatedFacilityId.equals(facilityId, ignoreCase = true)
        }
    }

    fun isFacilityAllocated(facilityId: String): Boolean {
        return appData.animalFacilityAllocations.values.any {
            it.equals(facilityId, ignoreCase = true)
        }
    }
}