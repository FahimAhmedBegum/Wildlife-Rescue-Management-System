import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class CareActivityPanel {

    private val panel = JPanel(BorderLayout())

    private val activitiesList = mutableListOf<CareActivity>()

    private val dateFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Activity ID",
            "Animal ID",
            "Name",
            "Type",
            "Duration (minutes)",
            "Earliest Start",
            "Latest Finish",
            "Status"
        ),
        0
    )

    private val activityTable = JTable(tableModel)

    private val addButton = JButton("Add Activity")
    private val editButton = JButton("Edit Activity")
    private val deleteButton = JButton("Delete Activity")

    private fun setupTable() {
        panel.add(JScrollPane(activityTable), BorderLayout.CENTER)
    }

    private fun setupButtons() {

        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addActivity() }
        editButton.addActionListener { editActivity() }
        deleteButton.addActionListener { deleteActivity() }
    }

    private fun createForm(
        activity: CareActivity? = null
    ): Array<Any> {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val animalIdField = JTextField(activity?.animalId ?: "")
        val nameField = JTextField(activity?.name ?: "")

        val typeBox = JComboBox(CareActivityType.values())
        if (activity != null) {
            typeBox.selectedItem = activity.type
        }

        val durationField = JTextField(
            activity?.duration?.toMinutes()?.toString() ?: ""
        )

        val earliestStartField = JTextField(
            activity?.permittedWindow?.earliestStart?.format(dateFormatter) ?: ""
        )

        val latestFinishField = JTextField(
            activity?.permittedWindow?.latestFinish?.format(dateFormatter) ?: ""
        )

        val prerequisitesField = JTextField(
            activity?.prerequisiteActivityIds?.joinToString(", ") ?: ""
        )

        val notesField = JTextField(activity?.notes ?: "")

        val statusBox = JComboBox(CareActivityStatus.values())
        if (activity != null) {
            statusBox.selectedItem = activity.status
        }

        formPanel.add(JLabel("Animal ID:"))
        formPanel.add(animalIdField)

        formPanel.add(JLabel("Activity Name:"))
        formPanel.add(nameField)

        formPanel.add(JLabel("Activity Type:"))
        formPanel.add(typeBox)

        formPanel.add(JLabel("Duration (minutes):"))
        formPanel.add(durationField)

        formPanel.add(JLabel("Earliest Start (yyyy-MM-dd HH:mm):"))
        formPanel.add(earliestStartField)

        formPanel.add(JLabel("Latest Finish (yyyy-MM-dd HH:mm):"))
        formPanel.add(latestFinishField)

        formPanel.add(JLabel("Prerequisite Activity IDs (comma-separated):"))
        formPanel.add(prerequisitesField)

        formPanel.add(JLabel("Notes:"))
        formPanel.add(notesField)

        formPanel.add(JLabel("Status:"))
        formPanel.add(statusBox)

        return arrayOf(
            formPanel,
            animalIdField,
            nameField,
            typeBox,
            durationField,
            earliestStartField,
            latestFinishField,
            prerequisitesField,
            notesField,
            statusBox
        )
    }

    private fun addActivity() {

        val form = createForm()

        val result = JOptionPane.showConfirmDialog(
            panel,
            form[0] as JPanel,
            "Add Care Activity",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        try {

            val animalId = (form[1] as JTextField).text.trim()
            val name = (form[2] as JTextField).text.trim()
            val type = form[3] as CareActivityType
            val duration = (form[4] as JTextField).text.trim().toLongOrNull()
            val earliestStart = LocalDateTime.parse(
                (form[5] as JTextField).text.trim(),
                dateFormatter
            )
            val latestFinish = LocalDateTime.parse(
                (form[6] as JTextField).text.trim(),
                dateFormatter
            )

            val prerequisites = (form[7] as JTextField).text
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()

            val notes = (form[8] as JTextField).text.trim()
            val status = form[9] as CareActivityStatus

            if (!validateActivity(animalId, name, duration)) return

            val activity = CareActivity(
                id = UUID.randomUUID().toString(),
                animalId = animalId,
                name = name,
                type = type,
                duration = Duration.ofMinutes(duration!!),
                permittedWindow = TimeWindow(
                    earliestStart,
                    latestFinish
                ),
                resourceRequirements = emptyList(),
                prerequisiteActivityIds = prerequisites,
                notes = notes,
                status = status
            )

            activitiesList.add(activity)
            refreshTable()

        } catch (e: Exception) {
            JOptionPane.showMessageDialog(
                panel,
                "Invalid input. Check the date format and ensure the latest finish is after the earliest start."
            )
        }
    }

    private fun editActivity() {

        val selectedRow = activityTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select an activity to edit."
            )
            return
        }

        val activity = activitiesList[selectedRow]
        val form = createForm(activity)

        val result = JOptionPane.showConfirmDialog(
            panel,
            form[0] as JPanel,
            "Edit Care Activity",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        try {

            val animalId = (form[1] as JTextField).text.trim()
            val name = (form[2] as JTextField).text.trim()
            val type = form[3] as CareActivityType
            val duration = (form[4] as JTextField).text.trim().toLongOrNull()
            val earliestStart = LocalDateTime.parse(
                (form[5] as JTextField).text.trim(),
                dateFormatter
            )
            val latestFinish = LocalDateTime.parse(
                (form[6] as JTextField).text.trim(),
                dateFormatter
            )

            val prerequisites = (form[7] as JTextField).text
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()

            val notes = (form[8] as JTextField).text.trim()
            val status = form[9] as CareActivityStatus

            if (!validateActivity(animalId, name, duration)) return

            activitiesList[selectedRow] = CareActivity(
                id = activity.id,
                animalId = animalId,
                name = name,
                type = type,
                duration = Duration.ofMinutes(duration!!),
                permittedWindow = TimeWindow(
                    earliestStart,
                    latestFinish
                ),
                resourceRequirements = activity.resourceRequirements,
                prerequisiteActivityIds = prerequisites,
                notes = notes,
                status = status
            )

            refreshTable()

        } catch (e: Exception) {
            JOptionPane.showMessageDialog(
                panel,
                "Invalid input. Check the date format and ensure the latest finish is after the earliest start."
            )
        }
    }

    private fun deleteActivity() {

        val selectedRow = activityTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select an activity to delete."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this activity?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            activitiesList.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun validateActivity(
        animalId: String,
        name: String,
        duration: Long?
    ): Boolean {

        if (
            animalId.isEmpty() ||
            name.isEmpty() ||
            duration == null ||
            duration <= 0
        ) {
            JOptionPane.showMessageDialog(
                panel,
                "Please enter an Animal ID, activity name and a valid positive duration."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (activity in activitiesList) {

            tableModel.addRow(
                arrayOf<Any>(
                    activity.id,
                    activity.animalId,
                    activity.name,
                    activity.type,
                    activity.duration.toMinutes(),
                    activity.permittedWindow.earliestStart.format(dateFormatter),
                    activity.permittedWindow.latestFinish.format(dateFormatter),
                    activity.status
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
