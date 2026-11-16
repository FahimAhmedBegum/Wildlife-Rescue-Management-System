
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class AnimalPanel(
    private val admissionManager: AnimalAdmissionManager,
    private val rescueCasePanel: RescueCasePanel,
    private val allocationManager: FacilityAllocationManager,
    private val careRequirementPanel: CareRequirementPanel
) {

    private val panel = JPanel()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Animal ID",
            "Rescue Case Reference",
            "Species",
            "Condition",
            "Care Requirements",
            "Rehabilitation Status"
        ),
        0
    )

    private val animalTable = JTable(tableModel)

    private val addButton = JButton("Add Animal")
    private val editButton = JButton("Edit Animal")
    private val deleteButton = JButton("Delete Animal")

    private val rehabilitationOptions = arrayOf(
        "Awaiting Assessment",
        "Under Treatment",
        "Recovering",
        "Ready for Release",
        "Released"
    )

    private fun setupTable() {
        panel.layout = BorderLayout()

        val scrollPane = JScrollPane(animalTable)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun setupButtons() {
        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addAnimal() }
        editButton.addActionListener { editAnimal() }
        deleteButton.addActionListener { deleteAnimal() }
    }

    private fun addAnimal() {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val animalIdField = JTextField()
        val rescueCaseField = JTextField()
        val speciesField = JTextField()
        val conditionField = JTextField()

        // Retrieve existing care requirements
        val availableRequirements =
            careRequirementPanel.getRequirements()

        // Display requirement ID, species and enclosure type
        val requirementOptions = availableRequirements.map {
            "${it.requirementId} - ${it.animalSpecies} - ${it.enclosureTypeNeeded}"
        }.toTypedArray()

        val careRequirementsList = JList(requirementOptions)

        careRequirementsList.selectionMode =
            ListSelectionModel.MULTIPLE_INTERVAL_SELECTION

        val rehabilitationField =
            JComboBox(rehabilitationOptions)

        formPanel.add(JLabel("Animal ID:"))
        formPanel.add(animalIdField)

        formPanel.add(JLabel("Rescue Case Reference:"))
        formPanel.add(rescueCaseField)

        formPanel.add(JLabel("Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Condition:"))
        formPanel.add(conditionField)

        formPanel.add(JLabel("Care Requirements:"))
        formPanel.add(JScrollPane(careRequirementsList))

        formPanel.add(JLabel("Rehabilitation Status:"))
        formPanel.add(rehabilitationField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Add New Animal",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val animalId = animalIdField.text.trim()
        val rescueCaseReference = rescueCaseField.text.trim()
        val species = speciesField.text.trim()
        val condition = conditionField.text.trim()

        // Store selected requirement IDs
        val careRequirements =
            careRequirementsList.selectedValuesList.map {
                it.substringBefore(" - ")
            }

        val rehabilitationStatus =
            rehabilitationField.selectedItem.toString()

        // Check that selected requirements match the species
        val selectedRequirements = availableRequirements.filter {
            it.requirementId in careRequirements
        }

        if (selectedRequirements.any {
                !it.animalSpecies.equals(species, ignoreCase = true)
            }) {

            JOptionPane.showMessageDialog(
                panel,
                "Please select only care requirements matching the animal's species."
            )
            return
        }

        if (!validateAnimal(
                animalId,
                rescueCaseReference,
                species,
                condition,
                careRequirements
            )) return

        val animal = Animal(
            animalId,
            rescueCaseReference,
            species,
            condition,
            careRequirements,
            rehabilitationStatus
        )

        val registered = admissionManager.registerAnimal(
            animal,
            rescueCasePanel.getRescueCases()
        )

        if (!registered) {
            JOptionPane.showMessageDialog(
                panel,
                "Animal registration failed. Check the rescue case reference, species, animal limit and details."
            )
            return
        }

        refreshTable()
    }

    private fun editAnimal() {

        val selectedRow = animalTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select an animal to edit."
            )
            return
        }

        val animal = admissionManager.getAnimals()[selectedRow]

        val isAllocated =
            allocationManager.isAnimalAllocated(animal.animalId)

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val animalIdField = JTextField(animal.animalId)
        val rescueCaseField = JTextField(animal.rescueCaseReference)
        val speciesField = JTextField(animal.species)
        val conditionField = JTextField(animal.condition)

        // Prevent changes that could invalidate an allocation
        if (isAllocated) {
            animalIdField.isEditable = false
            rescueCaseField.isEditable = false
            speciesField.isEditable = false

            formPanel.add(JLabel("Allocation protection:"))
            formPanel.add(
                JLabel("ID, species and rescue case are locked.")
            )
        }

        // Retrieve existing care requirements
        val availableRequirements =
            careRequirementPanel.getRequirements()

        val requirementOptions = availableRequirements.map {
            "${it.requirementId} - ${it.animalSpecies} - ${it.enclosureTypeNeeded}"
        }.toTypedArray()

        val careRequirementsList = JList(requirementOptions)

        careRequirementsList.selectionMode =
            ListSelectionModel.MULTIPLE_INTERVAL_SELECTION

        // Preselect the animal's existing requirement IDs
        for (index in requirementOptions.indices) {

            val requirementId =
                requirementOptions[index].substringBefore(" - ")

            if (requirementId in animal.careRequirements) {
                careRequirementsList.addSelectionInterval(index, index)
            }
        }

        val rehabilitationField =
            JComboBox(rehabilitationOptions)

        rehabilitationField.selectedItem =
            animal.rehabilitationStatus

        formPanel.add(JLabel("Animal ID:"))
        formPanel.add(animalIdField)

        formPanel.add(JLabel("Rescue Case Reference:"))
        formPanel.add(rescueCaseField)

        formPanel.add(JLabel("Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Condition:"))
        formPanel.add(conditionField)

        formPanel.add(JLabel("Care Requirements:"))
        formPanel.add(JScrollPane(careRequirementsList))

        formPanel.add(JLabel("Rehabilitation Status:"))
        formPanel.add(rehabilitationField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Edit Animal",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val animalId = animalIdField.text.trim()
        val rescueCaseReference = rescueCaseField.text.trim()
        val species = speciesField.text.trim()
        val condition = conditionField.text.trim()

        val careRequirements =
            careRequirementsList.selectedValuesList.map {
                it.substringBefore(" - ")
            }

        val rehabilitationStatus =
            rehabilitationField.selectedItem.toString()

        // Check that selected requirements match the species
        val selectedRequirements = availableRequirements.filter {
            it.requirementId in careRequirements
        }

        if (selectedRequirements.any {
                !it.animalSpecies.equals(species, ignoreCase = true)
            }) {

            JOptionPane.showMessageDialog(
                panel,
                "Please select only care requirements matching the animal's species."
            )
            return
        }

        if (!validateAnimal(
                animalId,
                rescueCaseReference,
                species,
                condition,
                careRequirements,
                selectedRow
            )) return

        val updatedAnimal = Animal(
            animalId,
            rescueCaseReference,
            species,
            condition,
            careRequirements,
            rehabilitationStatus
        )

        val updated = admissionManager.updateAnimal(
            animal.animalId,
            updatedAnimal,
            rescueCasePanel.getRescueCases()
        )

        if (!updated) {
            JOptionPane.showMessageDialog(
                panel,
                "Animal update failed. Check the rescue case, species and animal ID."
            )
            return
        }

        refreshTable()
    }

    private fun deleteAnimal() {

        val selectedRow = animalTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select an animal to delete."
            )
            return
        }

        val animal = admissionManager.getAnimals()[selectedRow]

        // Prevent deletion if the animal has a facility allocation
        if (allocationManager.isAnimalAllocated(animal.animalId)) {
            JOptionPane.showMessageDialog(
                panel,
                "This animal cannot be deleted because it is currently allocated to a facility. Remove its allocation first."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this animal?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            admissionManager.deleteAnimal(animal.animalId)
            refreshTable()
        }
    }

    private fun validateAnimal(
        animalId: String,
        rescueCaseReference: String,
        species: String,
        condition: String,
        careRequirements: List<String>,
        currentRow: Int = -1
    ): Boolean {

        if (
            animalId.isEmpty() ||
            rescueCaseReference.isEmpty() ||
            species.isEmpty() ||
            condition.isEmpty() ||
            careRequirements.isEmpty()
        ) {
            JOptionPane.showMessageDialog(
                panel,
                "Please complete all fields and select at least one care requirement."
            )
            return false
        }

        val duplicateId = admissionManager.getAnimals().anyIndexed {
                index, animal ->

            index != currentRow &&
                    animal.animalId.equals(
                        animalId,
                        ignoreCase = true
                    )
        }

        if (duplicateId) {
            JOptionPane.showMessageDialog(
                panel,
                "This Animal ID already exists."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (animal in admissionManager.getAnimals()) {

            tableModel.addRow(
                arrayOf<Any>(
                    animal.animalId,
                    animal.rescueCaseReference,
                    animal.species,
                    animal.condition,
                    animal.careRequirements.joinToString(", "),
                    animal.rehabilitationStatus
                )
            )
        }
    }

    init {
        setupTable()
        setupButtons()
        refreshTable()
    }

    fun getPanel(): JPanel {
        return panel
    }
}

private inline fun <T> Iterable<T>.anyIndexed(
    predicate: (Int, T) -> Boolean
): Boolean {

    for ((index, item) in this.withIndex()) {
        if (predicate(index, item)) return true
    }

    return false
}
