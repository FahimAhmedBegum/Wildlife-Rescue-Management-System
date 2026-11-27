
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class ResourceAllocationPanel(private val appData: AppData) {

    private val panel = JPanel()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Facility ID",
            "Staff IDs",
            "Equipment IDs"
        ),
        0
    )

    private val allocationTable = JTable(tableModel)

    private val addButton = JButton("Add Allocation")
    private val editButton = JButton("Edit Allocation")
    private val deleteButton = JButton("Delete Allocation")

    private fun setupTable() {
        panel.layout = BorderLayout()

        val scrollPane = JScrollPane(allocationTable)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun setupButtons() {
        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addAllocation() }
        editButton.addActionListener { editAllocation() }
        deleteButton.addActionListener { deleteAllocation() }
    }

    private fun addAllocation() {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val facilityField = JTextField()
        val staffField = JTextField()
        val equipmentField = JTextField()

        formPanel.add(JLabel("Facility ID:"))
        formPanel.add(facilityField)

        formPanel.add(JLabel("Staff IDs:"))
        formPanel.add(staffField)

        formPanel.add(JLabel("Equipment IDs:"))
        formPanel.add(equipmentField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Add New Allocation",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val facilityText = facilityField.text.trim()
        val facilityId = if (facilityText.isEmpty()) null else facilityText

        val staffIds = staffField.text.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        val equipmentIds = equipmentField.text.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        if (!validateAllocation(facilityId, staffIds, equipmentIds)) return

        val allocation = ResourceAllocation(
            staffIds,
            equipmentIds,
            facilityId
        )

        appData.resourceAllocations.add(allocation)
        refreshTable()
    }

    private fun editAllocation() {

        val selectedRow = allocationTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select an allocation to edit."
            )
            return
        }

        val allocation = appData.resourceAllocations[selectedRow]

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val facilityField = JTextField(allocation.facilityId ?: "")
        val staffField = JTextField(allocation.staffIds.joinToString(", "))
        val equipmentField = JTextField(allocation.equipmentIds.joinToString(", "))

        formPanel.add(JLabel("Facility ID:"))
        formPanel.add(facilityField)

        formPanel.add(JLabel("Staff IDs:"))
        formPanel.add(staffField)

        formPanel.add(JLabel("Equipment IDs:"))
        formPanel.add(equipmentField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Edit Allocation",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val facilityText = facilityField.text.trim()
        val facilityId = if (facilityText.isEmpty()) null else facilityText

        val staffIds = staffField.text.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        val equipmentIds = equipmentField.text.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        if (!validateAllocation(facilityId, staffIds, equipmentIds)) return

        appData.resourceAllocations[selectedRow] = ResourceAllocation(
            staffIds,
            equipmentIds,
            facilityId
        )

        refreshTable()
    }

    private fun deleteAllocation() {

        val selectedRow = allocationTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select an allocation to delete."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this allocation?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            appData.resourceAllocations.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun validateAllocation(
        facilityId: String?,
        staffIds: Set<String>,
        equipmentIds: Set<String>
    ): Boolean {

        if (
            facilityId == null &&
            staffIds.isEmpty() &&
            equipmentIds.isEmpty()
        ) {
            JOptionPane.showMessageDialog(
                panel,
                "Please enter at least a Facility ID, Staff ID, or Equipment ID."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (allocation in appData.resourceAllocations) {
            tableModel.addRow(
                arrayOf<Any>(
                    allocation.facilityId ?: "None",
                    allocation.staffIds.joinToString(", "),
                    allocation.equipmentIds.joinToString(", ")
                )
            )
        }
    }

    init {
        setupTable()
        setupButtons()
        refreshTable()
    }

    fun addMatchedAllocation(allocation: ResourceAllocation) {
        appData.resourceAllocations.add(allocation)
        refreshTable()
    }

    fun getPanel(): JPanel {
        refreshTable()
        return panel
    }
}
