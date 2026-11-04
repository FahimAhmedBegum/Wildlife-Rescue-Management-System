package uk.ac.greenwich.wildlife.domain

data class Staff(
    val staffId: String,
    val name: String,
    val role: String,                          // e.g. "Veterinarian", "Animal Caretaker"
    val skills: List<String> = emptyList(),
    val qualifications: List<String> = emptyList(),
    var isAvailable: Boolean = true,
    var assignedActivities: List<String> = emptyList()
)