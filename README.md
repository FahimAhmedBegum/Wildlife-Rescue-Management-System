# Wildlife-Rescue-Management-System
 A Kotlin and Scala-based wildlife rescue management application built with Java Swing. Supports animal admissions, rescue cases, facility and resource allocation, rehabilitation tracking, and automated care-plan scheduling.
# Wildlife Rescue Management System

A Kotlin and Scala-based wildlife rescue management application built using Java Swing. The system supports the management of rescued animals, rescue cases, facilities, equipment, staff, rehabilitation and care activities.

## Overview

The Wildlife Rescue Management System was developed as a group university coursework project. It provides a desktop application for managing the operational activities of a wildlife rescue organisation.

The application brings together animal admissions, facility allocation, resource management and care planning. It also incorporates a Scala-based scheduling component to generate care activity schedules while considering prerequisites and resource availability.

## Features

### Animal Management
- Register rescued animals and associate them with rescue cases.
- View and update animal records.
- Track animal conditions and rehabilitation status.
- Assign care requirements to animals.
- Validate animal information during registration and updates.

### Rescue Case Management
- Create and manage rescue cases.
- Associate animals with their corresponding rescue cases.
- Maintain rescue case information within the application.

### Facility Management
- Create and manage rescue facilities.
- Update facility information and capacity.
- Allocate animals to suitable facilities.
- Validate facility suitability and allocation constraints.

### Equipment Management
- Register and manage rescue equipment.
- Update equipment quantities and availability.
- Track equipment information.
- Support equipment allocation as part of resource management.

### Staff Management
- Maintain staff records.
- Manage staff information used by the resource and care management features.

### Resource Matching and Allocation
- Identify suitable combinations of available resources.
- Support facility and resource allocation for rescued animals.
- Apply allocation constraints when matching resources.

### Care Requirements and Scheduling
- Create and manage care requirements and activities.
- Associate care activities with animals.
- Define activity durations, scheduling windows and prerequisites.
- Generate care plans using the Scala scheduling component.
- Consider activity dependencies and shared resource conflicts when scheduling.
- Display generated care schedules within the application.

### Data Persistence
- Save application data between sessions.
- Restore previously saved records when the application is reopened.

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Main application logic and GUI |
| Scala 2.13 | Resource matching and care plan scheduling |
| Java Swing | Desktop graphical user interface |
| JVM | Runtime environment |
| Git | Version control |
| Azure DevOps | Group collaboration and source control |
| GitHub | Personal project repository |

## Project Structure

The application is organised into separate modules and components to help separate the user interface, application logic and scheduling functionality.

```text
Wildlife-Rescue-Management-System/
│
├── Kotlin/
│   ├── GUI/
│   ├── Managers/
│   ├── Models/
│   └── Persistence/
│
├── Scala/
│   └── Resource Matching and Care Plan Scheduling
│
└── README.md
```

*Note: The directory structure above is a high-level illustration. Refer to the actual project files for the complete package and module structure.*

## Getting Started

### Prerequisites

- Java Development Kit (JDK)
- IntelliJ IDEA
- Kotlin support
- Scala 2.13 support
- SBT or the project's configured build system

### Running the Application

1. Clone the repository:

   ```bash
   git clone https://github.com/FahimAhmedBegum/Wildlife-Rescue-Management-System.git
   ```

2. Open the project in IntelliJ IDEA.

3. Allow IntelliJ to import and configure the project dependencies.

4. Ensure the required JDK and Scala 2.13 configuration are available.

5. Locate the application's Kotlin entry point containing `fun main()`.

6. Run the application.

*The exact run configuration depends on the project's current module and build configuration.*

## Development

The application was developed collaboratively using Git and Azure DevOps for version control and team coordination.

The system uses a shared application data structure to allow different GUI panels and management components to work with the same application records.

The Scala scheduling functionality is integrated into the Kotlin application through a bridge that allows the GUI to invoke the scheduling component and display its results.

## Project Information

**Project:** Wildlife Rescue Management System  
**Language:** Kotlin and Scala  
**Interface:** Java Swing  

## Contributors

Developed collaboratively as part of a group university coursework project.

## Licence

This project was developed for educational purposes as part of university coursework.
