
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*
import java.util.UUID

class FacilityPanel(
    private val appData: AppData,
    private val allocationManager: FacilityAllocationManager
) {

    private val panel = JPanel()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Facility ID",
            "Name",
            "Location",
            "Capacity",
            "Suitable Species",
            "Available Facilities"
        ),
        0
    )

    private val facilityTable = JTable(tableModel)

    private val addButton = JButton("Add Facility")
    private val editButton = JButton("Edit Facility")
    private val deleteButton = JButton("Delete Facility")

    private fun setupTable() {
        panel.layout = BorderLayout()

        val scrollPane = JScrollPane(facilityTable)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun setupButtons() {
        val buttonPanel = JPanel()

        buttonPanel.add(addButton)
        buttonPanel.add(editButton)
        buttonPanel.add(deleteButton)

        panel.add(buttonPanel, BorderLayout.SOUTH)

        addButton.addActionListener { addFacility() }
        editButton.addActionListener { editFacility() }
        deleteButton.addActionListener { deleteFacility() }
    }

    private fun addFacility() {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val nameField = JTextField()
        val locationField = JTextField()
        val capacityField = JTextField()
        val speciesField = JTextField()
        val facilitiesField = JTextField()

        formPanel.add(JLabel("Facility Name:"))
        formPanel.add(nameField)

        formPanel.add(JLabel("Location:"))
        formPanel.add(locationField)

        formPanel.add(JLabel("Capacity:"))
        formPanel.add(capacityField)

        formPanel.add(JLabel("Suitable Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Available Facilities:"))
        formPanel.add(facilitiesField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Add New Facility",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val name = nameField.text.trim()
        val location = locationField.text.trim()
        val capacity = capacityField.text.trim().toIntOrNull()
        val species = speciesField.text.split(",").map { it.trim() }
        val availableFacilities = facilitiesField.text.split(",").map { it.trim() }

        if (!validateFacility(
                name, location, capacity,
                species, availableFacilities
            )) return

        val facility = Facility(
            UUID.randomUUID().toString(),
            name,
            location,
            capacity!!,
            species,
            availableFacilities
        )

        appData.facilities.add(facility)
        refreshTable()
    }

    private fun editFacility() {

        val selectedRow = facilityTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel, "Please select a facility to edit."
            )
            return
        }

        val facility = appData.facilities[selectedRow]

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        val nameField = JTextField(facility.name)
        val locationField = JTextField(facility.location)
        val capacityField = JTextField(facility.capacity.toString())
        val speciesField = JTextField(
            facility.suitableSpecies.joinToString(", ")
        )
        val allocatedCount = allocationManager.getAllocatedCount(
            facility.facilityId
        )
        if (allocatedCount > 0) {
            speciesField.isEditable = false
        }
        val facilitiesField = JTextField(
            facility.availableFacilities.joinToString(", ")
        )



        formPanel.add(JLabel("Facility Name:"))
        formPanel.add(nameField)

        formPanel.add(JLabel("Location:"))
        formPanel.add(locationField)

        formPanel.add(JLabel("Capacity:"))
        formPanel.add(capacityField)

        formPanel.add(JLabel("Suitable Species:"))
        formPanel.add(speciesField)

        formPanel.add(JLabel("Available Facilities:"))
        formPanel.add(facilitiesField)

        val result = JOptionPane.showConfirmDialog(
            panel,
            formPanel,
            "Edit Facility",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        if (result != JOptionPane.OK_OPTION) return

        val name = nameField.text.trim()
        val location = locationField.text.trim()
        val capacity = capacityField.text.trim().toIntOrNull()
        val species = speciesField.text.split(",").map { it.trim() }
        val availableFacilities = facilitiesField.text.split(",").map { it.trim() }

        if (!validateFacility(
                name, location, capacity,
                species, availableFacilities
            )) return

        if (capacity!! < allocatedCount) {
            JOptionPane.showMessageDialog(
                panel,
                "Capacity cannot be reduced below the number of animals currently allocated ($allocatedCount)."
            )
            return
        }

        appData.facilities[selectedRow] = Facility(
            facility.facilityId,
            name,
            location,
            capacity!!,
            species,
            availableFacilities
        )

        refreshTable()
    }

    private fun deleteFacility() {

        val selectedRow = facilityTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select a facility to delete."
            )
            return
        }

        val facility = appData.facilities[selectedRow]

        // Check whether facility has allocated animals
        if (allocationManager.isFacilityAllocated(facility.facilityId)) {
            JOptionPane.showMessageDialog(
                panel,
                "This facility cannot be deleted because animals are currently allocated to it. Remove their allocations first."
            )
            return
        }

        val confirmation = JOptionPane.showConfirmDialog(
            panel,
            "Are you sure you want to delete this facility?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        )

        if (confirmation == JOptionPane.YES_OPTION) {
            appData.facilities.removeAt(selectedRow)
            refreshTable()
        }
    }

    private fun validateFacility(
        name: String,
        location: String,
        capacity: Int?,
        species: List<String>,
        availableFacilities: List<String>
    ): Boolean {

        if (
            name.isEmpty() ||
            location.isEmpty() ||
            capacity == null ||
            capacity <= 0 ||
            species.isEmpty() ||
            species.any { it.isEmpty() } ||
            availableFacilities.isEmpty() ||
            availableFacilities.any { it.isEmpty() }
        ) {
            JOptionPane.showMessageDialog(
                panel,
                "Please complete all fields and enter a valid capacity."
            )
            return false
        }

        return true
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        for (facility in appData.facilities) {
            tableModel.addRow(
                arrayOf<Any>(
                    facility.facilityId,
                    facility.name,
                    facility.location,
                    facility.capacity,
                    facility.suitableSpecies.joinToString(", "),
                    facility.availableFacilities.joinToString(", ")
                )
            )
        }
    }

    init {
        setupTable()
        setupButtons()
        refreshTable()
    }

    fun getFacilities(): List<Facility> {
        return appData.facilities.toList()
    }

    fun getPanel(): JPanel {
        return panel
    }
}
