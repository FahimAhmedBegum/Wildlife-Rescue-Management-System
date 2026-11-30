import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class CarePlanPanel(
    private val appData: AppData
) {

    private val panel = JPanel(BorderLayout())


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
    private val generateButton = JButton("Generate Care Plan")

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
        buttonPanel.add(generateButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addCarePlan() }
        editButton.addActionListener { editCarePlan() }
        deleteButton.addActionListener { deleteCarePlan() }
        generateButton.addActionListener { generateCarePlan() }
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

            val status = (form[3] as JComboBox<*>).selectedItem as CarePlanStatus

            if (!validateCarePlan(animalIds)) return

            val carePlan = CarePlan(
                id = UUID.randomUUID().toString(),
                planDate = planDate,
                animalIds = animalIds,
                initialActivities = emptyList(),
                status = status
            )

            appData.carePlans.add(carePlan)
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

        val carePlan = appData.carePlans[selectedRow]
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

            val status = (form[3] as JComboBox<*>).selectedItem as CarePlanStatus

            if (!validateCarePlan(animalIds)) return

            val updatedCarePlan = CarePlan(
                id = carePlan.id,
                planDate = planDate,
                animalIds = animalIds,
                initialActivities = carePlan.activities,
                status = status
            )

            appData.carePlans[selectedRow] = updatedCarePlan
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
            appData.carePlans.removeAt(selectedRow)
            refreshTable()
        }
    }


    private fun generateCarePlan() {

        // Identify the selected care plan.
        val selectedRow = carePlanTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a care plan first."
            )
            return
        }

        val carePlan = appData.carePlans[selectedRow]

        // Find activities belonging to animals in this care plan.
        val activities = appData.careActivities.filter {
            it.animalId in carePlan.animalIds
        }

        if (activities.isEmpty()) {
            JOptionPane.showMessageDialog(
                panel,
                "There are no care activities for the selected animals."
            )
            return
        }

        // Retrieve available resource allocations.
        val availableAllocations = appData.resourceAllocations

        if (availableAllocations.isEmpty()) {
            JOptionPane.showMessageDialog(
                panel,
                "Please create resource allocations before generating a care plan."
            )
            return
        }

        // Create a selection dialog for assigning allocations to activities.
        val selectionPanel = JPanel(GridLayout(0, 2, 5, 5))

        val allocationSelections =
            mutableMapOf<String, JComboBox<String>>()

        activities.forEach { activity ->

            selectionPanel.add(JLabel(activity.name))

            val allocationBox = JComboBox<String>()

            availableAllocations.forEachIndexed { index, allocation ->

                allocationBox.addItem(
                    "Allocation ${index + 1} - " +
                            "Staff: ${allocation.staffIds.size}, " +
                            "Equipment: ${allocation.equipmentIds.size}"
                )
            }

            allocationSelections[activity.id] = allocationBox
            selectionPanel.add(allocationBox)
        }

        val result = JOptionPane.showConfirmDialog(
            panel,
            JScrollPane(selectionPanel),
            "Select Resource Allocations",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        // Build the allocation map required by ScalaSchedulerBridge.
        val allocations = mutableMapOf<String, ResourceAllocation>()

        activities.forEach { activity ->

            val selectedAllocation =
                allocationSelections.getValue(activity.id).selectedIndex

            allocations[activity.id] =
                availableAllocations[selectedAllocation]
        }

        try {

            // Generate the schedule using the Scala algorithm.
            val generatedActivities = ScalaSchedulerBridge.generate(
                activities,
                allocations
            )

            // Replace the selected care plan with its generated schedule.
            val updatedCarePlan = CarePlan(
                id = carePlan.id,
                planDate = carePlan.planDate,
                animalIds = carePlan.animalIds,
                initialActivities = generatedActivities,
                status = CarePlanStatus.GENERATED
            )

            appData.carePlans[selectedRow] = updatedCarePlan

            refreshTable()

            // Display the generated schedule.
            displayGeneratedSchedule(generatedActivities)

        } catch (e: Exception) {

            JOptionPane.showMessageDialog(
                panel,
                "Unable to generate care plan:\n${e.cause?.message ?: e.message}",
                "Generation Error",
                JOptionPane.ERROR_MESSAGE
            )
        }
    }


    private fun displayGeneratedSchedule(
        activities: List<ScheduledCareActivity>
    ) {

        val columns = arrayOf(
            "Activity",
            "Animal ID",
            "Start Time",
            "End Time",
            "Staff",
            "Equipment",
            "Facility"
        )

        val scheduleModel = DefaultTableModel(columns, 0)

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

        activities.sortedBy { it.startTime }.forEach { scheduled ->

            scheduleModel.addRow(
                arrayOf(
                    scheduled.activity.name,
                    scheduled.activity.animalId,
                    scheduled.startTime.format(formatter),
                    scheduled.endTime.format(formatter),
                    scheduled.allocation.staffIds.joinToString(", "),
                    scheduled.allocation.equipmentIds.joinToString(", "),
                    scheduled.allocation.facilityId ?: "None"
                )
            )
        }

        val scheduleTable = JTable(scheduleModel)

        JOptionPane.showMessageDialog(
            panel,
            JScrollPane(scheduleTable),
            "Generated Care Plan Schedule",
            JOptionPane.PLAIN_MESSAGE
        )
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

        for (carePlan in appData.carePlans) {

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
        refreshTable()
    }

    fun getPanel(): JPanel {
        return panel
    }
}
