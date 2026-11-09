import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class CarePlanPanel {

    private val panel = JPanel(BorderLayout())

    private val carePlans = mutableListOf<CarePlan>()

    private val dateFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Plan ID",
            "Plan Date",
            "Animal IDs",
            "Number of Activities",
            "Status"
        ),
        0
    )

    private val carePlanTable = JTable(tableModel)

    private val addButton = JButton("Add Care Plan")
    private val editButton = JButton("Edit Care Plan")
    private val deleteButton = JButton("Delete Care Plan")

    private fun setupTable() {
        panel.add(
            JScrollPane(carePlanTable),
            BorderLayout.CENTER
        )
    }

    private fun setupButtons() {

        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addCarePlan() }
        editButton.addActionListener { editCarePlan() }
        deleteButton.addActionListener { deleteCarePlan() }
    }

    private fun createForm(
        carePlan: CarePlan? = null
    ): Array<Any> {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val dateField = JTextField(
            carePlan?.planDate?.format(dateFormatter) ?: ""
        )

        val animalIdsField = JTextField(
            carePlan?.animalIds?.joinToString(", ") ?: ""
        )

        val statusBox = JComboBox(CarePlanStatus.values())

        if (carePlan != null) {
            statusBox.selectedItem = carePlan.status
        }

        formPanel.add(JLabel("Plan Date (yyyy-MM-dd):"))
        formPanel.add(dateField)

        formPanel.add(JLabel("Animal IDs (comma-separated):"))
        formPanel.add(animalIdsField)

        formPanel.add(JLabel("Plan Status:"))
        formPanel.add(statusBox)

        return arrayOf(
            formPanel,
            dateField,
            animalIdsField,
            statusBox
        )
    }

    private fun addCarePlan() {

        val form = createForm()

        val result = JOptionPane.showConfirmDialog(
            panel,
            form[0] as JPanel,
            "Add Care Plan",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        try {

            val planDate = LocalDate.parse(
                (form[1] as JTextField).text.trim(),
                dateFormatter
            )

            val animalIds = (form[2] as JTextField).text
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()

            val status = form[3] as CarePlanStatus

            if (!validateCarePlan(animalIds)) return

            val carePlan = CarePlan(
                id = UUID.randomUUID().toString(),
                planDate = planDate,
                animalIds = animalIds,
                initialActivities = emptyList(),
                status = status
            )

            carePlans.add(carePlan)
            refreshTable()

        } catch (e: Exception) {

            JOptionPane.showMessageDialog(
                panel,
                "Invalid date. Please use the format yyyy-MM-dd."
            )
        }
    }

    private fun editCarePlan() {

        val selectedRow = carePlanTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a care plan to edit."
            )
            return
        }

        val carePlan = carePlans[selectedRow]
        val form = createForm(carePlan)

        val result = JOptionPane.showConfirmDialog(
            panel,
            form[0] as JPanel,
            "Edit Care Plan",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        try {

            val planDate = LocalDate.parse(
                (form[1] as JTextField).text.trim(),
                dateFormatter
            )

            val animalIds = (form[2] as JTextField).text
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()

            val status = form[3] as CarePlanStatus

            if (!validateCarePlan(animalIds)) return

            val updatedCarePlan = CarePlan(
                id = carePlan.id,
                planDate = planDate,
                animalIds = animalIds,
                initialActivities = carePlan.activities,
                status = status
            )

            carePlans[selectedRow] = updatedCarePlan
            refreshTable()

        } catch (e: Exception) {

            JOptionPane.showMessageDialog(
                panel,
                "Invalid date or care plan details. Please check your entries."
            )
        }
    }

    private fun deleteCarePlan() {

        val selectedRow = carePlanTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a care plan to delete."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this care plan?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            carePlans.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun validateCarePlan(
        animalIds: Set<String>
    ): Boolean {

        if (animalIds.isEmpty()) {
            JOptionPane.showMessageDialog(
                panel,
                "A care plan must contain at least one Animal ID."
            )
            return false
        }

        if (animalIds.any { it.isBlank() }) {
            JOptionPane.showMessageDialog(
                panel,
                "Animal IDs cannot be blank."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (carePlan in carePlans) {

            tableModel.addRow(
                arrayOf<Any>(
                    carePlan.id,
                    carePlan.planDate.format(dateFormatter),
                    carePlan.animalIds.joinToString(", "),
                    carePlan.activities.size,
                    carePlan.status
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
