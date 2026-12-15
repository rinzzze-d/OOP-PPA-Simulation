# OBJECT-ORIENTED PROGRAMMING (CSMC211) FINAL PROJECT

## Simulation of the Venue and Equipment Reservation from the Physical Plant Administration by Implementing Object-Oriented Programming

A Java console-based simulation of the Ateneo de Naga University Physical Plant Administration (PPA) Facilities Reservation process. The program uses ANSI escape codes to style the terminal output like a digital version of the paper **Facilities Reservation Form (pink slip)**.

> **Academic project:** This application is a project simulation, not an official PPA reservation system. Venue capacities, setup adjustments, equipment inventory, and workflow rules are sample assumptions and should be verified with PPA before any real-world use.

## Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Reservation Workflow](#reservation-workflow)
- [System Diagrams](#system-diagrams)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [Main Classes and Packages](#main-classes-and-packages)
- [Requirements](#requirements)
- [Compile and Run](#compile-and-run)
- [Data Storage and Resetting Test Records](#data-storage-and-resetting-test-records)
- [Simulation Rules and Assumptions](#simulation-rules-and-assumptions)
- [Limitations](#limitations)

## Project Overview

The PPA Facilities Reservation Simulation models the steps involved in requesting a campus facility. A requester enters the pink slip number, applicant and office details, activity purpose, facility, room setup, participant count, date, time, duration, and equipment request.

The system validates the request, places a tentative block, issues a pink slip, collects the required approvals, and sends an approved request to PPA for final processing. Confirmed bookings and subsequent changes, such as cancellations and priority overrides, are saved locally so that the simulation can retrieve reservation records and check availability across program executions.

The terminal interface uses a pink and magenta ANSI color palette to resemble the institution's paper reservation form. Supported terminals display colored headings, prompts, notices, and approval or error messages.

## Features

- ANSI-styled terminal interface inspired by the PPA paper pink slip.
- Required-field and positive-number input checks.
- Venue selection and room setup selection (chairs only or with tables).
- Participant-capacity validation based on the selected venue and setup.
- Date, start-time, and duration validation.
- Venue schedule conflict checking, including saved active bookings.
- Projector request and available-quantity checking.
- Tentative reservation blocking and pink slip issuance.
- Sequential approval simulation for:
  1. Department Head
  2. Dean/Principal
  3. Office of Student Affairs (OSA)
  4. Registrar, when the selected venue is a classroom
- Final PPA processing and booking.
- Local reservation history stored in `reservations.tsv`.
- Reservation cancellation, including the release of allocated equipment.
- Simulation of a random higher-priority reservation override after a successful booking.
- Updated reservation statuses and processing remarks recorded in the reservation history.

## Reservation Workflow

1. **Enter pink slip information** – Provide the request number, applicant name, requesting office or department, and activity purpose.
2. **Enter facility details** – Select a venue and setup, then provide the participant count, date, start time, and duration.
3. **Request equipment** – Indicate whether a projector is needed and enter the quantity.
4. **PPA validation** – The system checks the date and time, venue capacity, schedule conflicts, and equipment availability.
5. **Tentative block and pink slip** – If validation succeeds, the system places a tentative block and issues the simulated pink slip.
6. **Approval process** – The requester proceeds through Department Head, Dean/Principal, and OSA approval. Classroom requests also require Registrar clearance.
7. **PPA processing** – If the required approvals are granted and equipment remains available, the reservation is finalized as `BOOKED` and saved.
8. **Priority override event** – There is a 30% random chance after a successful booking that the simulation creates an already-authorized priority request for the same venue and time. If the override succeeds, the original booking becomes `OVERRIDDEN`, while the replacement reservation becomes `BOOKED`. The override reason is recorded in the reservation history.

A rejection at an approval stage ends the current request without completing the booking.

## System Diagrams

The following diagrams illustrate the system's structure and the sequence of operations performed during the reservation process.

### UML Class Diagram

The UML class diagram presents the system's classes, attributes, methods, enumerations, and relationships. It illustrates how the components interact to perform the reservation operations.

![UML Class Diagram](docs/PPA_UML.png)

*Figure 1. UML Class Diagram of the PPA Facilities Reservation Simulation.*

### Reservation Workflow Flowchart

The reservation workflow flowchart illustrates the sequence of activities, from entering reservation information and validating the request to approval, final PPA processing, and booking. It also presents alternative paths, such as rejected requests and the simulated priority override.

![Reservation Workflow Flowchart](docs/PPA_VENUE_RESERVATION-final.drawio(2).png)

*Figure 2. Reservation Workflow Flowchart of the PPA Facilities Reservation Simulation.*


## Technologies

- **Java** – application logic and object-oriented implementation.
- **ANSI escape codes** – terminal colors and styling.
- **Java standard library** – console input, date/time handling, collections, and file storage.
- **Git / GitHub** – version control and project repository management.

No external Java libraries are required by the current source code.

## Project Structure

```text
OOP-PPA-Simulation/
├── README.md
├── reservations.tsv
├── docs/
│   ├── PPA_UML_Class_Diagram.png
│   └── PPA_Reservation_Flowchart.png
└── src/
    ├── Main.java
    ├── FinalReservationStatus.java
    ├── PpaProcessing.java
    ├── RequestValidation.java
    ├── ReservationForm.java
    ├── ReservationStore.java
    ├── SignApproval.java
    ├── enums/
    │   ├── ApprovalStatus.java
    │   ├── ReservationStatus.java
    │   └── SetupType.java
    └── models/
        ├── Equipment.java
        └── Venue.java
```

*The `reservations.tsv` file is generated or updated when reservation records are saved.*

## Main Classes and Packages

| Class / Package | Responsibility |
|---|---|
| `Main` | Displays the ANSI terminal interface, collects input, and coordinates the reservation workflow. |
| `ReservationForm` | Holds the request details and reservation state. |
| `RequestValidation` | Validates dates, times, capacity, venue availability, and equipment availability. |
| `PpaProcessing` | Coordinates tentative blocks, pink slip issuance, final booking, cancellation, and priority overrides. |
| `SignApproval` | Tracks the required approval sequence and approval decisions. |
| `ReservationStore` | Saves and loads reservation history from `reservations.tsv`. |
| `FinalReservationStatus` | Displays the current pink slip number, status, and processing remarks. |
| `enums` | Defines approval states, reservation states, and setup types. |
| `models.Equipment` | Tracks equipment quantities and reservations. |
| `models.Venue` | Defines available venues and their sample base capacities. |

## Requirements

- Java Development Kit (JDK) 11 or later.
- A terminal or IDE capable of compiling and running Java programs, such as Windows Terminal, PowerShell, Command Prompt, VS Code, or IntelliJ IDEA.
- ANSI color support is recommended for the intended appearance. If the terminal does not support ANSI escape codes, the program may display the escape sequences as text.

Check your Java installation with:

```bash
java -version
javac -version
```

## Compile and Run

Run the following commands from the **project root directory** (the directory containing `README.md`).

### Windows PowerShell

```powershell
javac -Xlint:all -d out (Get-ChildItem -Recurse -Filter *.java .\src | ForEach-Object FullName)
java -cp out Main
```

### Windows Command Prompt

```cmd
if not exist out mkdir out
for /r src %f in (*.java) do @echo %f >> sources.txt
javac -Xlint:all -d out @sources.txt
java -cp out Main
```

If you put those commands in a `.bat` file, change `%f` to `%%f`.

### macOS / Linux / Git Bash

```bash
mkdir -p out
javac -Xlint:all -d out $(find src -name '*.java')
java -cp out Main
```

The compiled `.class` files are placed in the `out/` directory. The source files remain in `src/`.

## Data Storage and Resetting Test Records

The program stores reservation history in a plain-text file named **`reservations.tsv`** in the program's current working directory (normally the project root when run using the commands above).

- Confirmed bookings are saved.
- Cancellation and override updates are appended as later snapshots.
- On startup, the latest saved state for each pink slip number is loaded for conflict checking.
- Active saved bookings are considered when checking venue availability.
- Saved projector allocations are used when calculating remaining projector inventory.
- Cancelled and overridden reservations are retained in the reservation history but are no longer treated as active bookings.

### Reset All Local Simulation History

1. Stop the running program.
2. Make sure you are in the project root directory.
3. Delete `reservations.tsv`.
4. Run the program again. A new file will be created when a reservation is saved.

**PowerShell:**

```powershell
Remove-Item .\reservations.tsv
```

**Command Prompt:**

```cmd
del reservations.tsv
```

**macOS / Linux / Git Bash:**

```bash
rm reservations.tsv
```

**Warning:** Deleting this file removes the locally stored reservation history used by the simulation. Keep a backup if you need those records. Resetting the file allows previously used pink slip numbers to be entered again because the old records will no longer be available for duplicate-number checks.

## Simulation Rules and Assumptions

- The venue list and base capacities are defined in `models/Venue.java`.
- The current sample venues are Alingal Multipurpose Hall, Alingal Function Hall, Covered Court, Xavier Hall, Gymnasium, Arrupe Convention Hall, and Classroom.
- The `WITH_TABLES` setup uses 65% of the venue's base capacity, rounded down. `CHAIRS_ONLY` uses the full base capacity.
- The current `Main` setup creates a projector inventory with four units.
- A classroom reservation requires Registrar clearance in addition to the other approval stages.
- Dates in the past, start times in the past, non-positive durations, and reservations extending into the next day are rejected by validation.
- The system checks for overlapping active reservations for the same venue and date. Consecutive schedules are allowed.
- A cancelled reservation releases its allocated equipment.
- The random priority override has a 30% chance of being triggered after a successful booking. It is intentionally part of the current simulation behavior and is not controlled by a user prompt.
- The replacement request in a priority override is simulated as already authorized.

These values and rules are implementation assumptions for the simulation; they are not confirmation of official institutional policy.

## Limitations

- This is a console simulation, not a deployed reservation service or a connection to an official PPA database.
- Reservation data is stored locally in one text file; it is not synchronized between computers or users.
- The current program models one shared projector inventory and does not provide a general equipment catalog or inventory administration menu.
- The priority override is generated randomly and automatically. A real process would require documented authorization, user notification, and an auditable decision record.
- Venue capacities and the table-layout percentage are sample values that must be confirmed with PPA.
- The program does not provide a graphical user interface, user accounts, or role-based authentication.
- The system is intended for academic demonstration and does not replace the actual reservation procedures of the university.

---

**Course project:** CSMC211 – Object-Oriented Programming  
**System:** PPA Facilities Reservation Simulation  
**Members:**  
- Princess Lourdes T. Diokno
- Yzan France S. Ramos
- Sophia Renaud R. Sacriz
- Arwynna Princess C. Salvino
