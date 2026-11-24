import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class RescueCasePanel(
    private val appData: AppData
) {

    private val panel = JPanel()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Case Reference",
            "Rescue Date",
            "Location",
            "Animal Species",
            "Number of Animals",
            "Reported Condition",
            "Initial Assessment",
            "Required Care",
            "Case Status",
            "Additional Notes"
        ),
        0
    )

    private val rescueCaseTable = JTable(tableModel)

    private val addButton = JButton("Add Rescue Case")
    private val editButton = JButton("Edit Rescue Case")
    private val deleteButton = JButton("Delete Rescue Case")

    private fun setupTable() {
        panel.layout = BorderLayout()

        val scrollPane = JScrollPane(rescueCaseTable)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun setupButtons() {
        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addRescueCase() }
        editButton.addActionListener { editRescueCase() }
        deleteButton.addActionListener { deleteRescueCase() }
    }

    private fun addRescueCase() {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val refField = JTextField()
        val dateField = JTextField()
        val locationField = JTextField()
        val speciesField = JTextField()
        val countField = JTextField()
        val conditionField = JTextField()
        val assessmentField = JTextField()
        val careField = JTextField()
        val statusField = JTextField()
        val notesField = JTextField()

        formPanel.add(JLabel("Case Reference:"))
        formPanel.add(refField)

        formPanel.add(JLabel("Rescue Date:"))
        formPanel.add(dateField)

        formPanel.add(JLabel("Location:"))
        formPanel.add(locationField)

        formPanel.add(JLabel("Animal Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Number of Animals:"))
        formPanel.add(countField)

        formPanel.add(JLabel("Reported Condition:"))
        formPanel.add(conditionField)

        formPanel.add(JLabel("Initial Assessment:"))
        formPanel.add(assessmentField)

        formPanel.add(JLabel("Required Care:"))
        formPanel.add(careField)

        formPanel.add(JLabel("Case Status:"))
        formPanel.add(statusField)

        formPanel.add(JLabel("Additional Notes:"))
        formPanel.add(notesField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Add New Rescue Case",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val ref = refField.text.trim()
        val date = dateField.text.trim()
        val location = locationField.text.trim()
        val species = speciesField.text.trim()
        val count = countField.text.trim().toIntOrNull()
        val condition = conditionField.text.trim()
        val assessment = assessmentField.text.trim()
        val care = careField.text.split(",").map { it.trim() }
        val status = statusField.text.trim()
        val notes = notesField.text.trim()

        if (!validateRescueCase(
                ref, date, location, species,
                count, condition, assessment, care, status
            )) return

        val rescueCase = RescueCase(
            ref,
            date,
            location,
            species,
            count!!,
            condition,
            assessment,
            care,
            status,
            notes
        )

        appData.rescueCases.add(rescueCase)
        refreshTable()
    }

    private fun editRescueCase() {

        val selectedRow = rescueCaseTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select a rescue case to edit."
            )
            return
        }

        val rescueCase = appData.rescueCases[selectedRow]

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val refField = JTextField(rescueCase.caseReference)
        val dateField = JTextField(rescueCase.rescueDate)
        val locationField = JTextField(rescueCase.location)
        val speciesField = JTextField(rescueCase.animalSpecies)
        val countField = JTextField(rescueCase.numberofAnimals.toString())
        val conditionField = JTextField(rescueCase.reportedCondition)
        val assessmentField = JTextField(rescueCase.initialAssessment)
        val careField = JTextField(rescueCase.requiredCare.joinToString(", "))
        val statusField = JTextField(rescueCase.caseStatus)
        val notesField = JTextField(rescueCase.additionalNotes)

        formPanel.add(JLabel("Case Reference:"))
        formPanel.add(refField)

        formPanel.add(JLabel("Rescue Date:"))
        formPanel.add(dateField)

        formPanel.add(JLabel("Location:"))
        formPanel.add(locationField)

        formPanel.add(JLabel("Animal Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Number of Animals:"))
        formPanel.add(countField)

        formPanel.add(JLabel("Reported Condition:"))
        formPanel.add(conditionField)

        formPanel.add(JLabel("Initial Assessment:"))
        formPanel.add(assessmentField)

        formPanel.add(JLabel("Required Care:"))
        formPanel.add(careField)

        formPanel.add(JLabel("Case Status:"))
        formPanel.add(statusField)

        formPanel.add(JLabel("Additional Notes:"))
        formPanel.add(notesField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Edit Rescue Case",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val ref = refField.text.trim()
        val date = dateField.text.trim()
        val location = locationField.text.trim()
        val species = speciesField.text.trim()
        val count = countField.text.trim().toIntOrNull()
        val condition = conditionField.text.trim()
        val assessment = assessmentField.text.trim()
        val care = careField.text.split(",").map { it.trim() }
        val status = statusField.text.trim()
        val notes = notesField.text.trim()

        if (!validateRescueCase(
                ref, date, location, species,
                count, condition, assessment, care, status
            )) return

        appData.rescueCases[selectedRow] = RescueCase(
            ref,
            date,
            location,
            species,
            count!!,
            condition,
            assessment,
            care,
            status,
            notes
        )

        refreshTable()
    }

    private fun deleteRescueCase() {

        val selectedRow = rescueCaseTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select a rescue case to delete."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this rescue case?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            appData.rescueCases.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun validateRescueCase(
        ref: String,
        date: String,
        location: String,
        species: String,
        count: Int?,
        condition: String,
        assessment: String,
        care: List<String>,
        status: String
    ): Boolean {

        if (
            ref.isEmpty() ||
            date.isEmpty() ||
            location.isEmpty() ||
            species.isEmpty() ||
            count == null ||
            count <= 0 ||
            condition.isEmpty() ||
            assessment.isEmpty() ||
            care.isEmpty() ||
            care.any { it.isEmpty() } ||
            status.isEmpty()
        ) {
            JOptionPane.showMessageDialog(
                panel,
                "Please complete all required fields and enter a valid number of animals."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (rc in appData.rescueCases) {
            tableModel.addRow(
                arrayOf<Any>(
                    rc.caseReference,
                    rc.rescueDate,
                    rc.location,
                    rc.animalSpecies,
                    rc.numberofAnimals,
                    rc.reportedCondition,
                    rc.initialAssessment,
                    rc.requiredCare.joinToString(", "),
                    rc.caseStatus,
                    rc.additionalNotes
                )
            )
        }
    }

    init {
        setupTable()
        setupButtons()
        refreshTable()
    }

    fun getRescueCases(): List<RescueCase> {
        return appData.rescueCases.toList()
    }

    fun getPanel(): JPanel {
        return panel
    }
}