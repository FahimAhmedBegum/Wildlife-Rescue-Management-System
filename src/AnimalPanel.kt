
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class AnimalPanel {

    private val panel = JPanel()

    private val animals = mutableListOf<Animal>()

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
        val careRequirementsField = JTextField()
        val rehabilitationField = JComboBox(rehabilitationOptions)

        formPanel.add(JLabel("Animal ID:"))
        formPanel.add(animalIdField)

        formPanel.add(JLabel("Rescue Case Reference:"))
        formPanel.add(rescueCaseField)

        formPanel.add(JLabel("Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Condition:"))
        formPanel.add(conditionField)

        formPanel.add(JLabel("Care Requirements:"))
        formPanel.add(careRequirementsField)

        formPanel.add(JLabel("Rehabilitation Status:"))
        formPanel.add(rehabilitationField)

        val result = JOptionPane.showConfirmDialog(
            panel, formPanel, "Add New Animal",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val animalId = animalIdField.text.trim()
        val rescueCaseReference = rescueCaseField.text.trim()
        val species = speciesField.text.trim()
        val condition = conditionField.text.trim()
        val careRequirements = careRequirementsField.text
            .split(",").map { it.trim() }
        val rehabilitationStatus = rehabilitationField.selectedItem.toString()

        if (!validateAnimal(
                animalId, rescueCaseReference, species,
                condition, careRequirements
            )) return

        val animal = Animal(
            animalId,
            rescueCaseReference,
            species,
            condition,
            careRequirements,
            rehabilitationStatus
        )

        animals.add(animal)
        refreshTable()
    }

    private fun editAnimal() {

        val selectedRow = animalTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select an animal to edit."
            )
            return
        }

        val animal = animals[selectedRow]

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val animalIdField = JTextField(animal.animalId)
        val rescueCaseField = JTextField(animal.rescueCaseReference)
        val speciesField = JTextField(animal.species)
        val conditionField = JTextField(animal.condition)
        val careRequirementsField = JTextField(
            animal.careRequirements.joinToString(", ")
        )
        val rehabilitationField = JComboBox(rehabilitationOptions)

        rehabilitationField.selectedItem = animal.rehabilitationStatus

        formPanel.add(JLabel("Animal ID:"))
        formPanel.add(animalIdField)

        formPanel.add(JLabel("Rescue Case Reference:"))
        formPanel.add(rescueCaseField)

        formPanel.add(JLabel("Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Condition:"))
        formPanel.add(conditionField)

        formPanel.add(JLabel("Care Requirements:"))
        formPanel.add(careRequirementsField)

        formPanel.add(JLabel("Rehabilitation Status:"))
        formPanel.add(rehabilitationField)

        val result = JOptionPane.showConfirmDialog(
            panel, formPanel, "Edit Animal",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val animalId = animalIdField.text.trim()
        val rescueCaseReference = rescueCaseField.text.trim()
        val species = speciesField.text.trim()
        val condition = conditionField.text.trim()
        val careRequirements = careRequirementsField.text
            .split(",").map { it.trim() }
        val rehabilitationStatus = rehabilitationField.selectedItem.toString()

        if (!validateAnimal(
                animalId, rescueCaseReference, species,
                condition, careRequirements, selectedRow
            )) return

        animals[selectedRow] = Animal(
            animalId,
            rescueCaseReference,
            species,
            condition,
            careRequirements,
            rehabilitationStatus
        )

        refreshTable()
    }

    private fun deleteAnimal() {

        val selectedRow = animalTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select an animal to delete."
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
            animals.removeAt(selectedRow)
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
            careRequirements.isEmpty() ||
            careRequirements.any { it.isEmpty() }
        ) {
            JOptionPane.showMessageDialog(
                panel, "Please complete all fields."
            )
            return false
        }

        val duplicateId = animals.anyIndexed { index, animal ->
            index != currentRow &&
                    animal.animalId.equals(animalId, ignoreCase = true)
        }

        if (duplicateId) {
            JOptionPane.showMessageDialog(
                panel, "This Animal ID already exists."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (animal in animals) {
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
