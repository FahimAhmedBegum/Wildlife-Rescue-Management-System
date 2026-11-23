import javax.swing.*
import java.awt.*

class MainWindow {

    private val frame = JFrame("Wildlife Rescue Management System")

    private val navigationPanel = JPanel()
    private val contentPanel = JPanel()

    // Shared managers
    private val rescueCasePanel = RescueCasePanel()
    private val admissionManager = AnimalAdmissionManager()
    private val facilityAllocationManager = FacilityAllocationManager()
    private val careRequirementPanel = CareRequirementPanel(admissionManager)

    // Application panels
    private val animalPanel = AnimalPanel(
        admissionManager,
        rescueCasePanel,
        facilityAllocationManager,
        careRequirementPanel
    )

    private val facilityPanel = FacilityPanel(facilityAllocationManager)

    private val animalFacilityAllocationPanel = AnimalFacilityAllocationPanel(
        admissionManager,
        facilityPanel,
        facilityAllocationManager
    )

    private val equipmentPanel = EquipmentPanel()
    private val staffPanel = StaffPanel()
    private val resourceAllocationPanel = ResourceAllocationPanel()
    private val carePlanPanel = CarePlanPanel()
    private val careActivityPanel = CareActivityPanel()
    private val resourceRequirementPanel = ResourceRequirementPanel()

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