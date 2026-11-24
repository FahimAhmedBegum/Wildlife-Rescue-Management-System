import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class ResourceMatchingPanel(
    private val admissionManager: AnimalAdmissionManager,
    private val allocationManager: FacilityAllocationManager,
    private val facilityPanel: FacilityPanel,
    private val equipmentPanel: EquipmentPanel,
    private val staffPanel: StaffPanel,
    private val careRequirementPanel: CareRequirementPanel,
    private val resourceAllocationPanel: ResourceAllocationPanel
) {
    private val panel = JPanel(BorderLayout(8, 8))

    private val animalComboBox = JComboBox<String>()
    private val requirementComboBox = JComboBox<String>()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Match Score",
            "Facility ID & Name",
            "Location",
            "Matched Equipment IDs",
            "Matched Staff IDs"
        ),
        0
    )

    private val resultsTable = JTable(tableModel)
    private var currentMatches: kotlin.collections.List<ResourceMatch> = emptyList()
    private val findMatchesButton = JButton("Find Suitable Resources (Scala)")
    private val applyMatchButton = JButton("Apply Selected Match")

    private fun setupLayout() {
        val formPanel = JPanel(GridLayout(0, 2, 6, 6))

        formPanel.add(JLabel("Select Animal:"))
        formPanel.add(animalComboBox)

        formPanel.add(JLabel("Select Care Requirement:"))
        formPanel.add(requirementComboBox)

        formPanel.add(findMatchesButton)
        formPanel.add(applyMatchButton)

        panel.add(formPanel, BorderLayout.NORTH)
        panel.add(JScrollPane(resultsTable), BorderLayout.CENTER)
    }

    private fun refreshChoices() {
        animalComboBox.removeAllItems()
        for (animal in admissionManager.getAnimals()) {
            animalComboBox.addItem("${animal.animalId} - ${animal.species}")
        }

        requirementComboBox.removeAllItems()
        for (req in careRequirementPanel.getRequirements()) {
            requirementComboBox.addItem("${req.requirementId} - ${req.animalSpecies} (${req.enclosureTypeNeeded})")
        }
    }

    private fun findMatches() {
        val animalIndex = animalComboBox.selectedIndex
        val reqIndex = requirementComboBox.selectedIndex

        val animals = admissionManager.getAnimals()
        val requirements = careRequirementPanel.getRequirements()

        if (animalIndex < 0 || reqIndex < 0) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select both an animal and a care requirement first."
            )
            return
        }

        val selectedAnimal = animals[animalIndex]
        val selectedRequirement = requirements[reqIndex]

        // Direct Kotlin -> Scala JVM call!
        val matches = ResourceMatcher.findMatches(
            selectedAnimal,
            selectedRequirement,
            facilityPanel.getFacilities(),
            equipmentPanel.getEquipment(),
            staffPanel.getStaff(),
            allocationManager
        )

        currentMatches = matches
        tableModel.setRowCount(0)

        if (matches.isEmpty()) {
            val reasons = ResourceMatcher.explainNoMatch(
                selectedAnimal,
                selectedRequirement,
                facilityPanel.getFacilities(),
                equipmentPanel.getEquipment(),
                staffPanel.getStaff(),
                allocationManager
            )

            JOptionPane.showMessageDialog(
                panel,
                "No valid resource combinations found:\n• " + reasons.joinToString("\n• "),
                "No Suitable Matches",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        for (match in matches) {
            tableModel.addRow(
                arrayOf<Any>(
                    match.score(),
                    "${match.facility().facilityId} - ${match.facility().name}",
                    match.facility().location,
                    match.equipmentIdsAsJava().joinToString(", "),
                    match.staffIdsAsJava().joinToString(", ")
                )
            )
        }
    }

    private fun applySelectedMatch() {
        val selectedRow = resultsTable.selectedRow

        if (selectedRow < 0 || selectedRow >= currentMatches.size) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a match row from the table first."
            )
            return
        }

        val chosenMatch = currentMatches[selectedRow]
        val allocation = chosenMatch.toResourceAllocation()

        // 1. Save into Resource Allocations table
        resourceAllocationPanel.addMatchedAllocation(allocation)

        // 2. Assign the animal to the matched facility
        val animalIndex = animalComboBox.selectedIndex
        val animals = admissionManager.getAnimals()
        if (animalIndex >= 0 && animalIndex < animals.size) {
            val animal = animals[animalIndex]
            allocationManager.assignAnimal(
                animal.animalId,
                chosenMatch.facility().facilityId,
                animals,
                facilityPanel.getFacilities()
            )
        }

        JOptionPane.showMessageDialog(
            panel,
            "Match successfully applied and recorded in Resource Allocations!"
        )
    }

    init {
        setupLayout()
        findMatchesButton.addActionListener { findMatches() }
        applyMatchButton.addActionListener { applySelectedMatch() }

        refreshChoices()
    }

    fun getPanel(): JPanel {
        refreshChoices()
        return panel
    }
}