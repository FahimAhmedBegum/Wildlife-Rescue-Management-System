import java.io.Serializable

data class AppData(

    // Animal admission records
    val animals: MutableList<Animal> = mutableListOf(),
    val rescueCases: MutableList<RescueCase> = mutableListOf(),

    // Facilities and equipment
    val facilities: MutableList<Facility> = mutableListOf(),
    val equipment: MutableList<Equipment> = mutableListOf(),
    val staff: MutableList<Staff> = mutableListOf(),

    // Care management
    val careRequirements: MutableList<CareRequirement> = mutableListOf(),
    val careActivities: MutableList<CareActivity> = mutableListOf(),
    val carePlans: MutableList<CarePlan> = mutableListOf(),

    // Resource management
    val resourceRequirements: MutableList<ResourceRequirement> = mutableListOf(),
    val resourceAllocations: MutableList<ResourceAllocation> = mutableListOf(),

    // Animal-to-facility allocations
    val animalFacilityAllocations: MutableMap<String, String> = mutableMapOf()
) : Serializable
