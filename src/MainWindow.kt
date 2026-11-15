import javax.swing.*
import java.awt.*

class MainWindow {

    private val frame = JFrame("Wildlife Rescue Management System")

    private val navigationPanel = JPanel()
    private val contentPanel = JPanel()

    private val rescueCasesButton = JButton("Rescue Cases")
    private val animalsButton = JButton("Animals")
    private val facilitiesButton = JButton("Facilities")
    private val equipmentButton = JButton("Equipment")
    private val staffButton = JButton("Staff")
    private val allocationsButton = JButton("Resource Allocations")
    private val carePlanButton = JButton("Care Plans")
    private val careActivityButton = JButton("Care Activities")
    private val resourceRequirementButton = JButton("Resource Requirements")
    private val careRequirementButton = JButton("Care Requirements")



    private fun setupLayout() {

        navigationPanel.layout = GridLayout(0, 1, 5, 5)
        navigationPanel.add(rescueCasesButton)
        navigationPanel.add(animalsButton)
        navigationPanel.add(facilitiesButton)
        navigationPanel.add(equipmentButton)
        navigationPanel.add(staffButton)
        navigationPanel.add(allocationsButton)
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
    private fun showPage(pageName: String) {

        contentPanel.removeAll()

        contentPanel.add(
            JLabel(pageName, SwingConstants.CENTER),
            BorderLayout.CENTER
        )

        contentPanel.revalidate()
        contentPanel.repaint()
    }

    private fun setupNavigation() {
        rescueCasesButton.addActionListener {
            showPage("Rescue Cases")
        }

        animalsButton.addActionListener {
            contentPanel.removeAll()
            val animalPanel = AnimalPanel()
            contentPanel.add(
                animalPanel.getPanel(),
                BorderLayout.CENTER
            )
            contentPanel.revalidate()
            contentPanel.repaint()
        }

        careRequirementButton.addActionListener {
            contentPanel.removeAll()
            val CareRequirementPanel = CareRequirementPanel()
            contentPanel.add(
                CareRequirementPanel.getPanel(),
                BorderLayout.CENTER
            )
            contentPanel.revalidate()
            contentPanel.repaint()
        }

        facilitiesButton.addActionListener {
            contentPanel.removeAll()
            val facilityPanel = FacilityPanel()
            contentPanel.add(
                facilityPanel.getPanel(),
                BorderLayout.CENTER
            )
            contentPanel.revalidate()
            contentPanel.repaint()

        }

        equipmentButton.addActionListener {
            contentPanel.removeAll()
            val equipmentPanel = EquipmentPanel()
            contentPanel.add(
                equipmentPanel.getPanel(),
                BorderLayout.CENTER
            )
            contentPanel.revalidate()
            contentPanel.repaint()
        }

        allocationsButton.addActionListener {
            showPage("Resource Allocations")
        }
        staffButton.addActionListener {
            contentPanel.removeAll()
            val StaffPanel = StaffPanel()
            contentPanel.add(
                StaffPanel.getPanel(),
                BorderLayout.CENTER
            )
            contentPanel.revalidate()
            contentPanel.repaint()
        }

        careActivityButton.addActionListener {
            showPage("Care Activities")
        }

        carePlanButton.addActionListener {
            showPage("Care Plans")
        }

        resourceRequirementButton.addActionListener {
            showPage("Resource Requirements")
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
