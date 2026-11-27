
import javax.swing.*
import javax.swing.table.DefaultTableModel
import java.awt.*

class AnimalFacilityAllocationPanel(
    private val admissionManager: AnimalAdmissionManager,
    private val facilityPanel: FacilityPanel,
    private val allocationManager: FacilityAllocationManager
) {

    private val panel = JPanel(BorderLayout())

    private val animalComboBox = JComboBox<String>()
    private val facilityComboBox = JComboBox<String>()

    private val tableModel = DefaultTableModel(
        arrayOf(
            "Animal ID",
            "Species",
            "Facility ID",
            "Facility Name"
        ),
        0
    )

    private val allocationTable = JTable(tableModel)

    private val assignButton = JButton("Assign Animal")
    private val removeButton = JButton("Remove Allocation")

    private fun setupLayout() {

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))

        formPanel.add(JLabel("Select Animal:"))
        formPanel.add(animalComboBox)

        formPanel.add(JLabel("Select Facility:"))
        formPanel.add(facilityComboBox)

        formPanel.add(assignButton)
        formPanel.add(removeButton)

        panel.add(formPanel, BorderLayout.NORTH)
        panel.add(JScrollPane(allocationTable), BorderLayout.CENTER)
    }

    private fun refreshChoices() {

        animalComboBox.removeAllItems()
        facilityComboBox.removeAllItems()

        for (animal in admissionManager.getAnimals()) {
            animalComboBox.addItem(
                "${animal.animalId} - ${animal.species}"
            )
        }

        for (facility in facilityPanel.getFacilities()) {
            facilityComboBox.addItem(
                "${facility.facilityId} - ${facility.name}"
            )
        }
    }

    private fun assignAnimal() {

        val selectedAnimal = animalComboBox.selectedItem as? String
        val selectedFacility = facilityComboBox.selectedItem as? String

        if (selectedAnimal == null || selectedFacility == null) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select an animal and a facility."
            )
            return
        }

        val animalId = selectedAnimal.substringBefore(" - ")
        val facilityId = selectedFacility.substringBefore(" - ")

        val successful = allocationManager.assignAnimal(
            animalId,
            facilityId,
            admissionManager.getAnimals(),
            facilityPanel.getFacilities()
        )

        if (successful) {

            JOptionPane.showMessageDialog(
                panel,
                "Animal successfully assigned to facility."
            )

            refreshTable()

        } else {

            JOptionPane.showMessageDialog(
                panel,
                "Allocation failed. Check species suitability, facility capacity or existing allocation."
            )
        }
    }

    private fun removeAllocation() {

        val selectedRow = allocationTable.selectedRow

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                panel,
                "Please select an allocation to remove."
            )
            return
        }

        val animalId = tableModel.getValueAt(
            selectedRow, 0
        ).toString()

        val removed = allocationManager.removeAllocation(animalId)

        if (removed) {
            refreshTable()

            JOptionPane.showMessageDialog(
                panel,
                "Allocation successfully removed."
            )
        }
    }

    private fun refreshTable() {

        tableModel.setRowCount(0)

        val animals = admissionManager.getAnimals()
        val facilities = facilityPanel.getFacilities()
        val allocations = allocationManager.getAllocations()

        for ((animalId, facilityId) in allocations) {

            val animal = animals.find {
                it.animalId == animalId
            }

            val facility = facilities.find {
                it.facilityId == facilityId
            }

            if (animal != null && facility != null) {

                tableModel.addRow(
                    arrayOf(
                        animal.animalId,
                        animal.species,
                        facility.facilityId,
                        facility.name
                    )
                )
            }
        }
    }

    init {

        setupLayout()

        assignButton.addActionListener {
            assignAnimal()
        }

        removeButton.addActionListener {
            removeAllocation()
        }

        refreshChoices()
        refreshTable()
    }

    fun getPanel(): JPanel {

        refreshChoices()
        refreshTable()

        return panel
    }
}
