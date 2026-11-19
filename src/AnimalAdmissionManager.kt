
class AnimalAdmissionManager(
    private val appData: AppData
) {

    fun registerAnimal(
        animal: Animal,
        rescueCases: List<RescueCase>
    ): Boolean {

        if (animal.animalId.isBlank() ||
            animal.species.isBlank() ||
            animal.condition.isBlank() ||
            animal.rescueCaseReference.isBlank() ||
            animal.careRequirements.isEmpty()
        ) {
            return false
        }

        val rescueCase = rescueCases.find {
            it.caseReference.equals(
                animal.rescueCaseReference,
                ignoreCase = true
            )
        } ?: return false

        if (appData.animals.any {
                it.animalId.equals(animal.animalId, ignoreCase = true)
            }) {
            return false
        }

        if (!animal.species.equals(
                rescueCase.animalSpecies,
                ignoreCase = true
            )) {
            return false
        }

        val registeredCount = appData.animals.count {
            it.rescueCaseReference.equals(
                rescueCase.caseReference,
                ignoreCase = true
            )
        }

        if (registeredCount >= rescueCase.numberofAnimals) {
            return false
        }

        appData.animals.add(animal)
        return true
    }

    fun updateAnimal(
        oldAnimalId: String,
        updatedAnimal: Animal,
        rescueCases: List<RescueCase>
    ): Boolean {

        val index = appData.animals.indexOfFirst {
            it.animalId.equals(oldAnimalId, ignoreCase = true)
        }

        if (index == -1) return false

        if (updatedAnimal.animalId.isBlank() ||
            updatedAnimal.species.isBlank() ||
            updatedAnimal.condition.isBlank() ||
            updatedAnimal.rescueCaseReference.isBlank() ||
            updatedAnimal.careRequirements.isEmpty()
        ) {
            return false
        }

        val duplicateId = appData.animals.any {
            it.animalId.equals(
                updatedAnimal.animalId,
                ignoreCase = true
            ) && !it.animalId.equals(oldAnimalId, ignoreCase = true)
        }

        if (duplicateId) return false

        val rescueCase = rescueCases.find {
            it.caseReference.equals(
                updatedAnimal.rescueCaseReference,
                ignoreCase = true
            )
        } ?: return false

        if (!updatedAnimal.species.equals(
                rescueCase.animalSpecies,
                ignoreCase = true
            )) {
            return false
        }

        val registeredCount = appData.animals.count {
            it.rescueCaseReference.equals(
                rescueCase.caseReference,
                ignoreCase = true
            ) && !it.animalId.equals(oldAnimalId, ignoreCase = true)
        }

        if (registeredCount >= rescueCase.numberofAnimals) return false

        appData.animals[index] = updatedAnimal
        return true
    }

    fun deleteAnimal(animalId: String): Boolean {
        return appData.animals.removeIf {
            it.animalId.equals(animalId, ignoreCase = true)
        }
    }

    fun getAnimals(): List<Animal> {
        return appData.animals.toList()
    }
}
