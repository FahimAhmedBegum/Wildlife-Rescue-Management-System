
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*
import java.util.UUID

class EquipmentPanel {

    private val panel = JPanel()

    private val equipmentList = mutableListOf<Equipment>()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Equipment ID",
            "Equipment Type",
            "Quantity",
            "Location",
            "Availability"
        ),
        0
    )

    private val equipmentTable = JTable(tableModel)

    private val addButton = JButton("Add Equipment")
    private val editButton = JButton("Edit Equipment")
    private val deleteButton = JButton("Delete Equipment")

    private fun setupTable() {
        panel.layout = BorderLayout()

        val scrollPane = JScrollPane(equipmentTable)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun setupButtons() {
        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addEquipment() }
        editButton.addActionListener { editEquipment() }
        deleteButton.addActionListener { deleteEquipment() }
    }

    private fun addEquipment() {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val typeField = JTextField()
        val quantityField = JTextField()
        val locationField = JTextField()

        val availabilityBox = JComboBox(
            arrayOf("Available", "Unavailable")
        )

        formPanel.add(JLabel("Equipment Type:"))
        formPanel.add(typeField)

        formPanel.add(JLabel("Quantity:"))
        formPanel.add(quantityField)

        formPanel.add(JLabel("Location:"))
        formPanel.add(locationField)

        formPanel.add(JLabel("Availability:"))
        formPanel.add(availabilityBox)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Add New Equipment",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val type = typeField.text.trim()
        val quantity = quantityField.text.trim().toIntOrNull()
        val location = locationField.text.trim()
        val availability = availabilityBox.selectedItem == "Available"

        if (!validateEquipment(type, quantity, location)) return

        val equipment = Equipment(
            UUID.randomUUID().toString(),
            type,
            quantity!!,
            location,
            availability
        )

        equipmentList.add(equipment)
        refreshTable()
    }

    private fun editEquipment() {

        val selectedRow = equipmentTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select equipment to edit."
            )
            return
        }

        val equipment = equipmentList[selectedRow]

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val typeField = JTextField(equipment.equipmentType)
        val quantityField = JTextField(equipment.quantity.toString())
        val locationField = JTextField(equipment.location)

        val availabilityBox = JComboBox(
            arrayOf("Available", "Unavailable")
        )

        availabilityBox.selectedItem =
            if (equipment.availability) "Available" else "Unavailable"

        formPanel.add(JLabel("Equipment Type:"))
        formPanel.add(typeField)

        formPanel.add(JLabel("Quantity:"))
        formPanel.add(quantityField)

        formPanel.add(JLabel("Location:"))
        formPanel.add(locationField)

        formPanel.add(JLabel("Availability:"))
        formPanel.add(availabilityBox)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Edit Equipment",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val type = typeField.text.trim()
        val quantity = quantityField.text.trim().toIntOrNull()
        val location = locationField.text.trim()
        val availability = availabilityBox.selectedItem == "Available"

        if (!validateEquipment(type, quantity, location)) return

        equipmentList[selectedRow] = Equipment(
            equipment.equipmentId,
            type,
            quantity!!,
            location,
            availability
        )

        refreshTable()
    }

    private fun deleteEquipment() {

        val selectedRow = equipmentTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select equipment to delete."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this equipment?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            equipmentList.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun validateEquipment(
        type: String,
        quantity: Int?,
        location: String
    ): Boolean {

        if (
            type.isEmpty() ||
            quantity == null ||
            quantity < 0 ||
            location.isEmpty()
        ) {
            JOptionPane.showMessageDialog(
                panel,
                "Please complete all fields and enter a valid quantity."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (equipment in equipmentList) {
            tableModel.addRow(
                arrayOf<Any>(
                    equipment.equipmentId,
                    equipment.equipmentType,
                    equipment.quantity,
                    equipment.location,
                    if (equipment.availability) "Available" else "Unavailable"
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
