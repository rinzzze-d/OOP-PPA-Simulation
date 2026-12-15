import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import enums.SetupType;
import enums.ReservationStatus;
import models.Equipment;
import models.Venue;

public class Main {
    // ANSI codes add color to the same console text shown in the simple version.
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";
    private static final String PINK = "\u001B[38;5;211m";
    private static final String LIGHT_PINK = "\u001B[38;5;218m";
    private static final String WHITE = "\u001B[97m";
    private static final String YELLOW = "\u001B[93m";
    private static final String RED = "\u001B[91m";
    private static final String CYAN = "\u001B[96m";
    private static final String GRAY = "\u001B[90m";
    private static final String CLEAR = "\u001B[2J\u001B[H";
    private static final int WIDTH = 68;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        showBanner();
        try {
            runReservation(input);
        } catch (Exception e) {
            showError("Could not complete the reservation: " + e.getMessage());
        }
        input.close();
    }

    // Display the same introductory banner used by the earlier Main version.
    private static void showBanner() {
        System.out.print(CLEAR);
        String line = "=".repeat(WIDTH);
        System.out.println(PINK + BOLD + line + RESET);
        centered("ATENEO DE NAGA UNIVERSITY", BOLD + WHITE);
        centered("PHYSICAL PLANT ADMINISTRATION", BOLD + LIGHT_PINK);
        centered("FACILITIES RESERVATION FORM", BOLD + PINK);
        centered("D I G I T A L   P I N K   S L I P", DIM + WHITE);
        System.out.println(PINK + BOLD + line + RESET);
        System.out.println(GRAY + " Complete the fields below. Your entries simulate the paper PPA form." + RESET);
    }

    private static void centered(String text, String style) {
        int left = Math.max(0, (WIDTH - text.length()) / 2);
        System.out.println(" ".repeat(left) + style + text + RESET);
    }

    private static void runReservation(Scanner input) {
        RequestValidation validator = new RequestValidation();
        Equipment projector = new Equipment("EQ-01", "Projector", 4);
        ReservationStore store = new ReservationStore("reservations.tsv", projector);
        // PpaProcessing reloads saved reservations and projector stock at startup.
        PpaProcessing ppa = new PpaProcessing(validator, store, projector);
        showInfo("Reservation history is stored in reservations.tsv.");

        String slipNo = readRequired(input, "Pink slip / request number: ");
        String requester = readRequired(input, "Requester name: ");
        String organization = readRequired(input, "Organization or office: ");
        String purpose = readRequired(input, "Activity purpose: ");

        Venue venue = chooseVenue(input);
        SetupType setup = chooseSetup(input);
        int participants = readPositiveInt(input, "Number of participants: ");
        LocalDate date = readDate(input);
        LocalTime startTime = readTime(input);
        int duration = readPositiveInt(input, "Duration in minutes: ");

        Map<Equipment, Integer> equipment = new HashMap<>();
        if (readYesNo(input, "Request a projector? (y/n): ")) {
            int quantity = readPositiveInt(input,
                    "Projector quantity (available: " + projector.getAvailableQuantity() + "): ");
            equipment.put(projector, quantity);
        }

        ReservationForm form = new ReservationForm(slipNo, requester, organization, purpose,
                venue, setup, participants, date, startTime, duration, equipment,
                venue == Venue.CLASSROOM);

        FinalReservationStatus block = ppa.placeTentativeBlock(form);
        block.printSummary(form);
        if (form.getStatus() != ReservationStatus.BLOCKED) return;

        FinalReservationStatus slip = ppa.issuePinkSlip(form);
        slip.printSummary(form);
        if (!form.isPinkSlipIssued()) return;

        // Stop as soon as one office declines.
        if (!approve(input, form, "Department Head", "department head")) return;
        if (!approve(input, form, "Dean/Principal", "dean")) return;
        if (!approve(input, form, "OSA", "osa")) return;
        if (venue == Venue.CLASSROOM
                && !approve(input, form, "Registrar", "registrar")) return;

        FinalReservationStatus finalResult = ppa.finalizeReservation(form);
        finalResult.printSummary(form);

        // There is a 30% chance that a priority event takes the slot.
        if (form.getStatus() == ReservationStatus.BOOKED && Math.random() < 0.30) {
            simulateOverride(ppa, form);
        }
    }

    private static Venue chooseVenue(Scanner input) {
        Venue[] venues = Venue.values();
        System.out.println(WHITE + BOLD + "Available venues:" + RESET);
        for (int i = 0; i < venues.length; i++) {
            System.out.println(LIGHT_PINK + (i + 1) + ". " + RESET + venues[i]
                    + " (capacity " + venues[i].getBaseCapacity() + ")");
        }
        while (true) {
            int choice = readPositiveInt(input, "Choose a venue number: ");
            if (choice <= venues.length) return venues[choice - 1];
            showWarning("Choose a number from the list.");
        }
    }

    private static SetupType chooseSetup(Scanner input) {
        while (true) {
            System.out.println("Setup: " + LIGHT_PINK + "1" + RESET + ". Chairs only  "
                    + LIGHT_PINK + "2" + RESET + ". With tables");
            int choice = readPositiveInt(input, "Choose a setup: ");
            if (choice == 1) return SetupType.CHAIRS_ONLY;
            if (choice == 2) return SetupType.WITH_TABLES;
            showWarning("Enter 1 or 2.");
        }
    }

    private static LocalDate readDate(Scanner input) {
        while (true) {
            showPrompt("Reservation date (YYYY-MM-DD): ");
            try {
                return LocalDate.parse(input.nextLine().trim());
            } catch (DateTimeParseException e) {
                showWarning("Enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    private static LocalTime readTime(Scanner input) {
        while (true) {
            showPrompt("Start time (HH:MM, 24-hour): ");
            try {
                return LocalTime.parse(input.nextLine().trim());
            } catch (DateTimeParseException e) {
                showWarning("Enter a valid time such as 09:30.");
            }
            success(label + " approval recorded.");
            return true;
        }
        form.getApproval().rejectApproval(office);
        error("Request declined at " + label + " approval.");
        return false;
    }

    private static String readRequired(Scanner input, String label) {
        while (true) {
            prompt(label);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            warning("This field is required.");
        }
    }

    private static boolean approve(Scanner input, ReservationForm form, String label, String office) {
        if (readYesNo(input, label + " approval? (y/n): ")) {
            if (office.equals("department head")) form.getApproval().approveDepartmentHead();
            else if (office.equals("dean")) form.getApproval().approveDean();
            else if (office.equals("osa")) form.getApproval().approveOSA();
            else form.getApproval().approveRegistrar();
            return true;
        }
        form.getApproval().rejectApproval(office);
        showError("Request declined at " + label + " approval.");
        return false;
    }

    private static void simulateOverride(PpaProcessing ppa, ReservationForm original) {
        showWarning("\n*** UNEXPECTED EVENT: a priority reservation has taken this venue slot. ***");
        ReservationForm replacement = new ReservationForm("SYS-OVR-" + original.getPinkSlipNo(),
                "Campus Administration", "Priority Events Office", "Emergency campus event",
                original.getVenue(), original.getSetupType(), original.getParticipants(),
                original.getDate(), original.getStartTime(), original.getDurationMinutes(),
                new HashMap<Equipment, Integer>(), original.getVenue() == Venue.CLASSROOM);

        FinalReservationStatus slip = ppa.issueOverridePinkSlip(replacement, original);
        slip.printSummary(replacement);
        if (!replacement.isPinkSlipIssued()) return;

        // The priority request is treated as already approved by the offices.
        replacement.getApproval().approveDepartmentHead();
        replacement.getApproval().approveDean();
        replacement.getApproval().approveOSA();
        if (original.getVenue() == Venue.CLASSROOM) replacement.getApproval().approveRegistrar();

        String[] reasons = {"Emergency campus event", "Official institutional activity",
                "Urgent facilities requirement"};
        String reason = reasons[(int) (Math.random() * reasons.length)];
        ppa.overrideReservation(original, replacement, reason).printSummary(replacement);
        showWarning("Displaced reservation status: " + original.getStatus());
        showWarning("Override reason: " + original.getOverrideReason());
    }

    private static String readRequired(Scanner input, String message) {
        while (true) {
            showPrompt(message);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            showWarning("This field is required.");
        }
    }

    private static int readPositiveInt(Scanner input, String message) {
        while (true) {
            showPrompt(message);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value > 0) return value;
            } catch (NumberFormatException e) {
                // The warning below is shown for both non-numeric and non-positive input.
            }
            showWarning("Enter a whole number greater than zero.");
        }
    }

    private static boolean readYesNo(Scanner input, String message) {
        while (true) {
            showPrompt(message);
            String answer = input.nextLine().trim().toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) return true;
            if (answer.equals("n") || answer.equals("no")) return false;
            showWarning("Enter y or n.");
        }
    }

    private static void showPrompt(String message) {
        System.out.print(LIGHT_PINK + BOLD + message + RESET);
    }

    private static void showInfo(String message) {
        System.out.println(CYAN + message + RESET);
    }

    private static void showWarning(String message) {
        System.out.println(YELLOW + message + RESET);
    }

    private static void showError(String message) {
        System.out.println(RED + message + RESET);
    }
}
