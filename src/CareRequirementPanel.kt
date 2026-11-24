
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class CareRequirementPanel(
    private val appData: AppData,
    private val admissionManager: AnimalAdmissionManager
){

    private val panel = JPanel()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Requirement ID",
            "Animal Species",
            "Enclosure Type",
            "Min Space (m²)",
            "Medical Needed?",
            "Required Equipment",
            "Staff Skills",
            "Special Conditions"
        ), 0
    )

    private val requirementTable = JTable(tableModel)

    private val addButton = JButton("Add Requirement")
    private val editButton = JButton("Edit Requirement")
    private val deleteButton = JButton("Delete Requirement")

    private val enclosureOptions = arrayOf(
        "Aviary",
        "Heated Paddock",
        "Aquatic Tank"
    )

    private val medicalOptions = arrayOf("False", "True")

    private fun setupTable() {
        panel.layout = BorderLayout()
        val scrollPane = JScrollPane(requirementTable)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun setupButtons() {
        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addRequirement() }
        editButton.addActionListener { editRequirement() }
        deleteButton.addActionListener { deleteRequirement() }
    }

    private fun addRequirement() {
        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val reqIdField = JTextField()
        val speciesField = JTextField()
        val enclosureField = JComboBox(enclosureOptions)
        val spaceField = JTextField()
        val medicalField = JComboBox(medicalOptions)
        val equipmentField = JTextField()
        val skillsField = JTextField()
        val conditionsField = JTextField()

        formPanel.add(JLabel("Requirement ID:"))
        formPanel.add(reqIdField)

        formPanel.add(JLabel("Animal Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Enclosure Type Needed:"))
        formPanel.add(enclosureField)

        formPanel.add(JLabel("Min Space (Sq Meters):"))
        formPanel.add(spaceField)

        formPanel.add(JLabel("Medical Attention Needed:"))
        formPanel.add(medicalField)

        formPanel.add(JLabel("Required Equipment (comma separated):"))
        formPanel.add(equipmentField)

        formPanel.add(JLabel("Required Staff Skills (comma separated):"))
        formPanel.add(skillsField)

        formPanel.add(JLabel("Special Conditions:"))
        formPanel.add(conditionsField)

        val result = JOptionPane.showConfirmDialog(
            panel, formPanel, "Add New Care Requirement",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val requirementId = reqIdField.text.trim()
        val animalSpecies = speciesField.text.trim()
        val enclosureTypeNeeded = enclosureField.selectedItem.toString()
        val minimumSpace = spaceField.text.trim().toIntOrNull()
        val medicalAttentionNeeded = medicalField.selectedItem.toString().toBoolean()
        val requiredEquipment = equipmentField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val requiredStaffSkills = skillsField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val specialConditions = conditionsField.text.trim()

        if (!validateRequirement(requirementId, animalSpecies, minimumSpace)) return

        val requirement = CareRequirement(
            requirementId,
            animalSpecies,
            enclosureTypeNeeded,
            minimumSpace!!,
            medicalAttentionNeeded,
            requiredEquipment,
            requiredStaffSkills,
            specialConditions
        )

        appData.careRequirements.add(requirement)
        refreshTable()
    }

    private fun editRequirement() {
        val selectedRow = requirementTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select a care requirement to edit."
            )
            return
        }

        val req = appData.careRequirements[selectedRow]

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val reqIdField = JTextField(req.requirementId)
        val speciesField = JTextField(req.animalSpecies)

        val enclosureField = JComboBox(enclosureOptions)
        enclosureField.selectedItem = req.enclosureTypeNeeded

        val spaceField = JTextField(req.minimumSpaceSqMeters.toString())

        val medicalField = JComboBox(medicalOptions)
        medicalField.selectedItem = req.medicalAttentionNeeded.toString()

        val equipmentField = JTextField(req.requiredEquipment.joinToString(", "))
        val skillsField = JTextField(req.requiredStaffSkills.joinToString(", "))
        val conditionsField = JTextField(req.specialConditions)

        formPanel.add(JLabel("Requirement ID:"))
        formPanel.add(reqIdField)

        formPanel.add(JLabel("Animal Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Enclosure Type Needed:"))
        formPanel.add(enclosureField)

        formPanel.add(JLabel("Min Space (Sq Meters):"))
        formPanel.add(spaceField)

        formPanel.add(JLabel("Medical Attention Needed:"))
        formPanel.add(medicalField)

        formPanel.add(JLabel("Required Equipment (comma separated):"))
        formPanel.add(equipmentField)

        formPanel.add(JLabel("Required Staff Skills (comma separated):"))
        formPanel.add(skillsField)

        formPanel.add(JLabel("Special Conditions:"))
        formPanel.add(conditionsField)

        val result = JOptionPane.showConfirmDialog(
            panel, formPanel, "Edit Care Requirement",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val requirementId = reqIdField.text.trim()
        val animalSpecies = speciesField.text.trim()
        val enclosureTypeNeeded = enclosureField.selectedItem.toString()
        val minimumSpace = spaceField.text.trim().toIntOrNull()
        val medicalAttentionNeeded = medicalField.selectedItem.toString().toBoolean()
        val requiredEquipment = equipmentField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val requiredStaffSkills = skillsField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val specialConditions = conditionsField.text.trim()

        if (!validateRequirement(requirementId, animalSpecies, minimumSpace, selectedRow)) return

        appData.careRequirements[selectedRow] = CareRequirement(
            requirementId,
            animalSpecies,
            enclosureTypeNeeded,
            minimumSpace!!,
            medicalAttentionNeeded,
            requiredEquipment,
            requiredStaffSkills,
            specialConditions
        )

        refreshTable()
    }


    private fun deleteRequirement() {

        val selectedRow = requirementTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a care requirement to delete."
            )
            return
        }

        val requirement = appData.careRequirements[selectedRow]

        // Check whether any registered animal uses this requirement
        val isBeingUsed = admissionManager.getAnimals().any { animal ->
            animal.careRequirements.any { requirementId ->
                requirementId.equals(
                    requirement.requirementId,
                    ignoreCase = true
                )
            }
        }

        if (isBeingUsed) {
            JOptionPane.showMessageDialog(
                panel,
                "This care requirement cannot be deleted because it is assigned to one or more animals."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this care requirement?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            appData.careRequirements.removeAt(selectedRow)
            refreshTable()
        }
    }


    private fun validateRequirement(
        requirementId: String,
        species: String,
        space: Int?,
        currentRow: Int = -1
    ): Boolean {

        if (requirementId.isEmpty() || species.isEmpty() || space == null || space <= 0) {
            JOptionPane.showMessageDialog(
                panel, "Please complete all fields and enter a valid positive space value."
            )
            return false
        }

        val duplicateId = appData.careRequirements.withIndex().any { (index, req) ->
            index != currentRow &&
                    req.requirementId.equals(requirementId, ignoreCase = true)
        }

        if (duplicateId) {
            JOptionPane.showMessageDialog(
                panel, "This Requirement ID already exists."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {
        tableModel.setRowCount(0)

        for (req in appData.careRequirements) {
            tableModel.addRow(
                arrayOf<Any>(
                    req.requirementId,
                    req.animalSpecies,
                    req.enclosureTypeNeeded,
                    req.minimumSpaceSqMeters,
                    req.medicalAttentionNeeded,
                    req.requiredEquipment.joinToString(", "),
                    req.requiredStaffSkills.joinToString(", "),
                    req.specialConditions
                )
            )
        }
    }

    init {
        setupTable()
        setupButtons()
        refreshTable()
    }

    fun getRequirements(): List<CareRequirement> {
        return appData.careRequirements.toList()
    }

    fun getPanel(): JPanel {
        return panel
    }
}
