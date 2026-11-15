
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class ResourceRequirementPanel {

    private val panel = JPanel(BorderLayout())

    private val requirementsList = mutableListOf<ResourceRequirement>()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Requirement Type",
            "Description",
            "Requirement Details"
        ),
        0
    )

    private val requirementTable = JTable(tableModel)

    private val addButton = JButton("Add Requirement")
    private val editButton = JButton("Edit Requirement")
    private val deleteButton = JButton("Delete Requirement")

    private fun setupTable() {
        panel.add(
            JScrollPane(requirementTable),
            BorderLayout.CENTER
        )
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

    private fun createForm(
        requirement: ResourceRequirement? = null
    ): Array<Any> {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val typeBox = JComboBox(
            arrayOf("Facility", "Equipment", "Staff")
        )

        val descriptionField = JTextField(
            requirement?.description ?: ""
        )

        val facilityTypeField = JTextField()
        val minimumCapacityField = JTextField()
        val suitableSpeciesField = JTextField()

        val equipmentTypeField = JTextField()
        val quantityField = JTextField()

        val roleField = JTextField()
        val skillsField = JTextField()
        val numberOfStaffField = JTextField()

        when (requirement) {

            is FacilityRequirement -> {
                typeBox.selectedItem = "Facility"
                facilityTypeField.text = requirement.facilityType
                minimumCapacityField.text =
                    requirement.minimumCapacity.toString()
                suitableSpeciesField.text = requirement.suitableSpecies
            }

            is EquipmentRequirement -> {
                typeBox.selectedItem = "Equipment"
                equipmentTypeField.text = requirement.equipmentType
                quantityField.text = requirement.quantity.toString()
            }

            is StaffRequirement -> {
                typeBox.selectedItem = "Staff"
                roleField.text = requirement.role
                skillsField.text =
                    requirement.requiredSkills.joinToString(", ")
                numberOfStaffField.text =
                    requirement.numberOfStaff.toString()
            }

            null -> {}
        }

        formPanel.add(JLabel("Requirement Type:"))
        formPanel.add(typeBox)

        formPanel.add(JLabel("Description:"))
        formPanel.add(descriptionField)

        formPanel.add(JLabel("Facility Type:"))
        formPanel.add(facilityTypeField)

        formPanel.add(JLabel("Minimum Capacity:"))
        formPanel.add(minimumCapacityField)

        formPanel.add(JLabel("Suitable Species:"))
        formPanel.add(suitableSpeciesField)

        formPanel.add(JLabel("Equipment Type:"))
        formPanel.add(equipmentTypeField)

        formPanel.add(JLabel("Equipment Quantity:"))
        formPanel.add(quantityField)

        formPanel.add(JLabel("Staff Role:"))
        formPanel.add(roleField)

        formPanel.add(JLabel("Required Staff Skills (comma-separated):"))
        formPanel.add(skillsField)

        formPanel.add(JLabel("Number of Staff:"))
        formPanel.add(numberOfStaffField)

        return arrayOf(
            formPanel,
            typeBox,
            descriptionField,
            facilityTypeField,
            minimumCapacityField,
            suitableSpeciesField,
            equipmentTypeField,
            quantityField,
            roleField,
            skillsField,
            numberOfStaffField
        )
    }

    private fun createRequirement(form: Array<Any>): ResourceRequirement? {

        val type = (form[1] as JComboBox<*>).selectedItem.toString()
        val description = (form[2] as JTextField).text.trim()

        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(
                panel,
                "Please enter a description."
            )
            return null
        }

        return try {

            when (type) {

                "Facility" -> {

                    val facilityType =
                        (form[3] as JTextField).text.trim()

                    val capacity =
                        (form[4] as JTextField).text.trim().toIntOrNull()

                    val species =
                        (form[5] as JTextField).text.trim()

                    val requirement = FacilityRequirement(
                        facilityType,
                        capacity ?: 0,
                        species,
                        description
                    )

                    if (!requirement.isValid()) {
                        throw IllegalArgumentException()
                    }

                    requirement
                }

                "Equipment" -> {

                    val equipmentType =
                        (form[6] as JTextField).text.trim()

                    val quantity =
                        (form[7] as JTextField).text.trim().toIntOrNull()

                    val requirement = EquipmentRequirement(
                        equipmentType,
                        quantity ?: 0,
                        description
                    )

                    if (!requirement.isValid()) {
                        throw IllegalArgumentException()
                    }

                    requirement
                }

                "Staff" -> {

                    val role =
                        (form[8] as JTextField).text.trim()

                    val skills = (form[9] as JTextField).text
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .toSet()

                    val numberOfStaff =
                        (form[10] as JTextField).text.trim().toIntOrNull()

                    val requirement = StaffRequirement(
                        role,
                        skills,
                        numberOfStaff ?: 0,
                        description
                    )

                    if (!requirement.isValid()) {
                        throw IllegalArgumentException()
                    }

                    requirement
                }

                else -> null
            }

        } catch (e: Exception) {

            JOptionPane.showMessageDialog(
                panel,
                "Please complete the fields for the selected requirement type with valid values."
            )

            null
        }
    }

    private fun addRequirement() {

        val form = createForm()

        val result = JOptionPane.showConfirmDialog(
            panel,
            form[0] as JPanel,
            "Add Resource Requirement",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val requirement = createRequirement(form) ?: return

        requirementsList.add(requirement)

        refreshTable()
    }

    private fun editRequirement() {

        val selectedRow = requirementTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a requirement to edit."
            )
            return
        }

        val requirement = requirementsList[selectedRow]
        val form = createForm(requirement)

        val result = JOptionPane.showConfirmDialog(
            panel,
            form[0] as JPanel,
            "Edit Resource Requirement",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val updatedRequirement = createRequirement(form) ?: return

        requirementsList[selectedRow] = updatedRequirement

        refreshTable()
    }

    private fun deleteRequirement() {

        val selectedRow = requirementTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a requirement to delete."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this requirement?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            requirementsList.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (requirement in requirementsList) {

            val type: String
            val details: String

            when (requirement) {

                is FacilityRequirement -> {
                    type = "Facility"
                    details =
                        "Type: ${requirement.facilityType}, " +
                                "Capacity: ${requirement.minimumCapacity}, " +
                                "Species: ${requirement.suitableSpecies}"
                }

                is EquipmentRequirement -> {
                    type = "Equipment"
                    details =
                        "Type: ${requirement.equipmentType}, " +
                                "Quantity: ${requirement.quantity}"
                }

                is StaffRequirement -> {
                    type = "Staff"
                    details =
                        "Role: ${requirement.role}, " +
                                "Skills: ${requirement.requiredSkills.joinToString(", ")}, " +
                                "Number: ${requirement.numberOfStaff}"
                }
            }

            tableModel.addRow(
                arrayOf(
                    type,
                    requirement.description,
                    details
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
