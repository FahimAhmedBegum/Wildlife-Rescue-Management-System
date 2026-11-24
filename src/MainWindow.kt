import javax.swing.*
import java.awt.*
import java.io.File

class MainWindow {

    private val frame = JFrame("Wildlife Rescue Management System")

    private val navigationPanel = JPanel()
    private val contentPanel = JPanel()

    private val persistenceManager = PersistenceManager()
    private val appData = persistenceManager.loadData()

    // Shared managers
    private val rescueCasePanel = RescueCasePanel(appData)
    private val admissionManager = AnimalAdmissionManager(appData)
    private val facilityAllocationManager = FacilityAllocationManager(appData)
    private val careRequirementPanel = CareRequirementPanel(appData, admissionManager)

    // Application panels
    private val animalPanel = AnimalPanel(
        admissionManager,
        rescueCasePanel,
        facilityAllocationManager,
        careRequirementPanel
    )

    private val facilityPanel = FacilityPanel(appData, facilityAllocationManager)

    private val animalFacilityAllocationPanel = AnimalFacilityAllocationPanel(
        admissionManager,
        facilityPanel,
        facilityAllocationManager
    )

    private val equipmentPanel = EquipmentPanel(appData)
    private val staffPanel = StaffPanel(appData)
    private val resourceAllocationPanel = ResourceAllocationPanel(appData)
    private val carePlanPanel = CarePlanPanel(appData)
    private val careActivityPanel = CareActivityPanel(appData)
    private val resourceRequirementPanel = ResourceRequirementPanel(appData)

    // Task E: Scala Resource Matching Panel
    private val resourceMatchingPanel = ResourceMatchingPanel(
        admissionManager,
        facilityAllocationManager,
        facilityPanel,
        equipmentPanel,
        staffPanel,
        careRequirementPanel,
        resourceAllocationPanel
    )

    // Navigation buttons
    private val rescueCasesButton = JButton("Rescue Cases")
    private val animalsButton = JButton("Animals")
    private val facilitiesButton = JButton("Facilities")
    private val equipmentButton = JButton("Equipment")
    private val staffButton = JButton("Staff")
    private val allocationsButton = JButton("Resource Allocations")
    private val animalFacilityAllocationButton = JButton("Animal Facility Allocation")
    private val carePlanButton = JButton("Care Plans")
    private val careActivityButton = JButton("Care Activities")
    private val resourceRequirementButton = JButton("Resource Requirements")
    private val careRequirementButton = JButton("Care Requirements")
    private val resourceMatchingButton = JButton("Resource Matching")
    private val saveDataButton = JButton("Save Data")
    private val loadDataButton = JButton("Load Data")

    private fun setupLayout() {
        navigationPanel.layout = GridLayout(0, 1, 5, 5)

        navigationPanel.add(rescueCasesButton)
        navigationPanel.add(animalsButton)
        navigationPanel.add(facilitiesButton)
        navigationPanel.add(equipmentButton)
        navigationPanel.add(staffButton)
        navigationPanel.add(allocationsButton)
        navigationPanel.add(animalFacilityAllocationButton)
        navigationPanel.add(carePlanButton)
        navigationPanel.add(careActivityButton)
        navigationPanel.add(resourceRequirementButton)
        navigationPanel.add(careRequirementButton)
        navigationPanel.add(resourceMatchingButton)
        navigationPanel.add(saveDataButton)
        navigationPanel.add(loadDataButton)

        contentPanel.layout = BorderLayout()
        contentPanel.add(
            JLabel("Welcome to Wildlife Rescue Management System", SwingConstants.CENTER),
            BorderLayout.CENTER
        )

        frame.layout = BorderLayout()
        frame.add(navigationPanel, BorderLayout.WEST)
        frame.add(contentPanel, BorderLayout.CENTER)
    }

    private fun showPanel(panel: JPanel) {
        contentPanel.removeAll()
        contentPanel.add(panel, BorderLayout.CENTER)
        contentPanel.revalidate()
        contentPanel.repaint()
    }

    private fun saveAllData() {
        val saved = persistenceManager.saveData(appData)
        if (saved) {
            JOptionPane.showMessageDialog(frame, "Data saved successfully.")
        } else {
            JOptionPane.showMessageDialog(frame, "Failed to save data.")
        }
    }

    private fun loadAllData() {
        val file = File("wildlife_data.dat")
        if (!file.exists()) {
            rescueCasePanel.refreshTable()
            facilityPanel.refreshTable()
            equipmentPanel.refreshTable()
            staffPanel.refreshTable()
            resourceAllocationPanel.refreshTable()

            JOptionPane.showMessageDialog(frame, "Data loaded successfully.")
            JOptionPane.showMessageDialog(frame, "No saved data file found.")
            return
        }

        val loadedData = persistenceManager.loadData()

        appData.animals.clear()
        appData.animals.addAll(loadedData.animals)

        appData.rescueCases.clear()
        appData.rescueCases.addAll(loadedData.rescueCases)

        appData.facilities.clear()
        appData.facilities.addAll(loadedData.facilities)

        appData.equipment.clear()
        appData.equipment.addAll(loadedData.equipment)

        appData.staff.clear()
        appData.staff.addAll(loadedData.staff)

        appData.careRequirements.clear()
        appData.careRequirements.addAll(loadedData.careRequirements)

        appData.careActivities.clear()
        appData.careActivities.addAll(loadedData.careActivities)

        appData.carePlans.clear()
        appData.carePlans.addAll(loadedData.carePlans)

        appData.resourceRequirements.clear()
        appData.resourceRequirements.addAll(loadedData.resourceRequirements)

        appData.resourceAllocations.clear()
        appData.resourceAllocations.addAll(loadedData.resourceAllocations)

        appData.animalFacilityAllocations.clear()
        appData.animalFacilityAllocations.putAll(loadedData.animalFacilityAllocations)

        JOptionPane.showMessageDialog(frame, "Data loaded successfully.")
    }

    private fun setupNavigation() {
        rescueCasesButton.addActionListener { showPanel(rescueCasePanel.getPanel()) }
        animalsButton.addActionListener { showPanel(animalPanel.getPanel()) }
        facilitiesButton.addActionListener { showPanel(facilityPanel.getPanel()) }
        equipmentButton.addActionListener { showPanel(equipmentPanel.getPanel()) }
        staffButton.addActionListener { showPanel(staffPanel.getPanel()) }
        allocationsButton.addActionListener { showPanel(resourceAllocationPanel.getPanel()) }
        animalFacilityAllocationButton.addActionListener { showPanel(animalFacilityAllocationPanel.getPanel()) }
        carePlanButton.addActionListener { showPanel(carePlanPanel.getPanel()) }
        careActivityButton.addActionListener { showPanel(careActivityPanel.getPanel()) }
        resourceRequirementButton.addActionListener { showPanel(resourceRequirementPanel.getPanel()) }
        careRequirementButton.addActionListener { showPanel(careRequirementPanel.getPanel()) }
        resourceMatchingButton.addActionListener { showPanel(resourceMatchingPanel.getPanel()) }
        saveDataButton.addActionListener { saveAllData() }
        loadDataButton.addActionListener { loadAllData() }
    }

    init {
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(1000, 650)
        frame.setLocationRelativeTo(null)

        setupLayout()
        setupNavigation()

        frame.isVisible = true
    }
}

fun main() {
    SwingUtilities.invokeLater {
        MainWindow()
    }
}