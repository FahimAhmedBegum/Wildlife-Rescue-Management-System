
import javax.swing.*
import java.awt.*

class MainWindow {

    private val frame = JFrame("Wildlife Rescue Management System")

    private val navigationPanel = JPanel()
    private val contentPanel = JPanel()

    // Shared Data
    private val appData = AppData()
    // Shared managers
    private val admissionManager = AnimalAdmissionManager(appData)
    private val facilityAllocationManager = FacilityAllocationManager(appData)
    // Application panels
    private val careRequirementPanel = CareRequirementPanel(appData, admissionManager)
    private val rescueCasePanel = RescueCasePanel(appData)
    private val animalPanel = AnimalPanel(
        admissionManager,
        rescueCasePanel,
        facilityAllocationManager,
        careRequirementPanel
    )
    private val facilityPanel = FacilityPanel(
        appData,
        facilityAllocationManager
    )
    private val animalFacilityAllocationPanel =
        AnimalFacilityAllocationPanel(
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

    // Navigation buttons
    private val rescueCasesButton = JButton("Rescue Cases")
    private val animalsButton = JButton("Animals")
    private val facilitiesButton = JButton("Facilities")
    private val equipmentButton = JButton("Equipment")
    private val staffButton = JButton("Staff")
    private val allocationsButton = JButton("Resource Allocations")
    private val animalFacilityAllocationButton =
        JButton("Animal Facility Allocation")
    private val carePlanButton = JButton("Care Plans")
    private val careActivityButton = JButton("Care Activities")
    private val resourceRequirementButton =
        JButton("Resource Requirements")
    private val careRequirementButton =
        JButton("Care Requirements")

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

        contentPanel.layout = BorderLayout()

        contentPanel.add(
            JLabel(
                "Welcome to Wildlife Rescue Management System",
                SwingConstants.CENTER
            ),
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

        rescueCasesButton.addActionListener {
            showPanel(rescueCasePanel.getPanel())
        }

        animalsButton.addActionListener {
            showPanel(animalPanel.getPanel())
        }

        facilitiesButton.addActionListener {
            showPanel(facilityPanel.getPanel())
        }

        equipmentButton.addActionListener {
            showPanel(equipmentPanel.getPanel())
        }

        staffButton.addActionListener {
            showPanel(staffPanel.getPanel())
        }

        allocationsButton.addActionListener {
            showPanel(resourceAllocationPanel.getPanel())
        }

        animalFacilityAllocationButton.addActionListener {
            showPanel(animalFacilityAllocationPanel.getPanel())
        }

        carePlanButton.addActionListener {
            showPanel(carePlanPanel.getPanel())
        }

        careActivityButton.addActionListener {
            showPanel(careActivityPanel.getPanel())
        }

        resourceRequirementButton.addActionListener {
            showPanel(resourceRequirementPanel.getPanel())
        }

        careRequirementButton.addActionListener {
            showPanel(careRequirementPanel.getPanel())
        }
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
