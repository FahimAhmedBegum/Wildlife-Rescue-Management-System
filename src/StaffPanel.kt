
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class StaffPanel {

    private val panel = JPanel()
    private val staffList = mutableListOf<Staff>()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Staff ID",
            "Name",
            "Role",
            "Skills",
            "Qualifications",
            "Availability",
            "Assigned Activities"
        ), 0
    )

    private val staffTable = JTable(tableModel)

    private val addButton = JButton("Add Staff")
    private val editButton = JButton("Edit Staff")
    private val deleteButton = JButton("Delete Staff")

    private val roleOptions = arrayOf(
        "Veterinarian",
        "Animal Caretaker",
        "Rescue Coordinator"
    )

    private val availabilityOptions = arrayOf(
        "Available",
        "Unavailable"
    )

    private fun setupTable() {
        panel.layout = BorderLayout()
        val scrollPane = JScrollPane(staffTable)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun setupButtons() {
        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addStaff() }
        editButton.addActionListener { editStaff() }
        deleteButton.addActionListener { deleteStaff() }
    }

    private fun addStaff() {
        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val staffIdField = JTextField()
        val nameField = JTextField()
        val roleField = JComboBox(roleOptions)
        val skillsField = JTextField()
        val qualificationsField = JTextField()
        val availabilityField = JComboBox(availabilityOptions)

        formPanel.add(JLabel("Staff ID:"))
        formPanel.add(staffIdField)

        formPanel.add(JLabel("Name:"))
        formPanel.add(nameField)

        formPanel.add(JLabel("Role:"))
        formPanel.add(roleField)

        formPanel.add(JLabel("Skills (comma separated):"))
        formPanel.add(skillsField)

        formPanel.add(JLabel("Qualifications (comma separated):"))
        formPanel.add(qualificationsField)

        formPanel.add(JLabel("Availability:"))
        formPanel.add(availabilityField)

        val result = JOptionPane.showConfirmDialog(
            panel, formPanel, "Add New Staff",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val staffId = staffIdField.text.trim()
        val name = nameField.text.trim()
        val role = roleField.selectedItem.toString()
        val skills = skillsField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val qualifications = qualificationsField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val isAvailable = availabilityField.selectedItem == "Available"

        if (!validateStaff(staffId, name)) return

        val staff = Staff(
            staffId,
            name,
            role,
            skills,
            qualifications,
            isAvailable
        )

        staffList.add(staff)
        refreshTable()
    }

    private fun editStaff() {
        val selectedRow = staffTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(panel, "Please select a staff member to edit.")
            return
        }

        val staff = staffList[selectedRow]

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val staffIdField = JTextField(staff.staffId)
        val nameField = JTextField(staff.name)
        val roleField = JComboBox(roleOptions)
        roleField.selectedItem = staff.role

        val skillsField = JTextField(staff.skills.joinToString(", "))
        val qualificationsField = JTextField(staff.qualifications.joinToString(", "))

        val availabilityField = JComboBox(availabilityOptions)
        availabilityField.selectedItem =
            if (staff.isAvailable) "Available" else "Unavailable"

        formPanel.add(JLabel("Staff ID:"))
        formPanel.add(staffIdField)

        formPanel.add(JLabel("Name:"))
        formPanel.add(nameField)

        formPanel.add(JLabel("Role:"))
        formPanel.add(roleField)

        formPanel.add(JLabel("Skills (comma separated):"))
        formPanel.add(skillsField)

        formPanel.add(JLabel("Qualifications (comma separated):"))
        formPanel.add(qualificationsField)

        formPanel.add(JLabel("Availability:"))
        formPanel.add(availabilityField)

        val result = JOptionPane.showConfirmDialog(
            panel, formPanel, "Edit Staff",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val staffId = staffIdField.text.trim()
        val name = nameField.text.trim()
        val role = roleField.selectedItem.toString()
        val skills = skillsField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val qualifications = qualificationsField.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val isAvailable = availabilityField.selectedItem == "Available"

        if (!validateStaff(staffId, name, selectedRow)) return

        staffList[selectedRow] = Staff(
            staffId,
            name,
            role,
            skills,
            qualifications,
            isAvailable,
            staff.assignedActivities
        )

        refreshTable()
    }

    private fun deleteStaff() {
        val selectedRow = staffTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(panel, "Please select a staff member to delete.")
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this staff member?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            staffList.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun validateStaff(
        staffId: String,
        name: String,
        currentRow: Int = -1
    ): Boolean {

        if (staffId.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(
                panel, "Please complete all mandatory fields."
            )
            return false
        }

        val duplicateId = staffList.withIndex().any { (index, staff) ->
            index != currentRow &&
                    staff.staffId.equals(staffId, ignoreCase = true)
        }

        if (duplicateId) {
            JOptionPane.showMessageDialog(
                panel, "This Staff ID already exists."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {
        tableModel.setRowCount(0)

        for (staff in staffList) {
            tableModel.addRow(
                arrayOf<Any>(
                    staff.staffId,
                    staff.name,
                    staff.role,
                    staff.skills.joinToString(", "),
                    staff.qualifications.joinToString(", "),
                    if (staff.isAvailable) "Available" else "Unavailable",
                    staff.assignedActivities.joinToString(", ")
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
