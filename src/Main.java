import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Arrays;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

import enums.SetupType;
import enums.ReservationStatus;
import models.Equipment;
import models.Venue;

public class Main {
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";
    private static final String PINK = "\u001B[38;5;211m";
    private static final String LIGHT_PINK = "\u001B[38;5;218m";
    private static final String DEEP_PINK = "\u001B[38;5;162m";
    private static final String WHITE = "\u001B[97m";
    private static final String GREEN = "\u001B[92m";
    private static final String YELLOW = "\u001B[93m";
    private static final String RED = "\u001B[91m";
    private static final String CYAN = "\u001B[96m";
    private static final String GRAY = "\u001B[90m";
    private static final String CLEAR = "\u001B[2J\u001B[H";
    private static final int WIDTH = 68;

    private static final Equipment PROJECTOR = new Equipment("EQ-01", "Projector", 4);

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            showBanner();
            PpaProcessing ppa = new PpaProcessing(new RequestValidation(),
                    new ReservationStore(java.nio.file.Paths.get("reservations.tsv")),
                    Arrays.asList(PROJECTOR));
            note("Reservation history is stored in reservations.tsv.");

            section("PINK SLIP INFORMATION");
            String slipNo = readRequired(input, "Pink slip / request number");
            String requester = readRequired(input, "Applicant name");
            String organization = readRequired(input, "Requesting office / department");
            String purpose = readRequired(input, "Name and purpose of activity");

            section("FACILITIES RESERVATION DETAILS");
            Venue venue = chooseVenue(input);
            SetupType setup = chooseSetup(input);
            int participants = readPositiveInt(input, "Number of participants");
            LocalDate date = readDate(input);
            LocalTime startTime = readTime(input);
            int duration = readPositiveInt(input, "Duration in minutes");
            Map<Equipment, Integer> equipment = readEquipment(input);
            boolean requiresRegistrar = venue == Venue.CLASSROOM;

            ReservationForm form = new ReservationForm(slipNo, requester, organization,
                    purpose, venue, setup, participants, date, startTime, duration,
                    equipment, requiresRegistrar);

            section("PPA VALIDATION");
            FinalReservationStatus block = ppa.placeTentativeBlock(form);
            block.printSummary(form);
            if (form.getStatus() != ReservationStatus.BLOCKED) return;

            section("PINK SLIP ISSUANCE");
            FinalReservationStatus slip = ppa.issuePinkSlip(form);
            slip.printSummary(form);
            if (!form.isPinkSlipIssued()) return;

            section("SIGNATURES AND APPROVALS");
            if (!approve(input, form, "Department Head", "department head")) return;
            if (!approve(input, form, "Dean/Principal", "dean")) return;
            if (!approve(input, form, "OSA", "osa")) return;
            if (requiresRegistrar && !approve(input, form, "Registrar", "registrar")) return;

            section("PHYSICAL PLANT ADMINISTRATION");
            FinalReservationStatus finalResult = ppa.finalizeReservation(form);
            finalResult.printSummary(form);

            if (form.getStatus() == ReservationStatus.BOOKED
                    && ThreadLocalRandom.current().nextInt(100) < 30) {
                simulateOverride(ppa, form);
            }
            printFooter();
        } catch (RuntimeException ex) {
            error("Could not complete the reservation: " + ex.getMessage());
        }
    }

    private static void showBanner() {
        System.out.print(CLEAR);
        String line = "=".repeat(WIDTH);
        System.out.println(PINK + BOLD + line + RESET);
        centered("ATENEO DE NAGA UNIVE5RSITY", BOLD + WHITE);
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

    private static void section(String title) {
        System.out.println();
        System.out.println(DEEP_PINK + BOLD + "+" + "-".repeat(WIDTH - 2) + "+" + RESET);
        System.out.println(DEEP_PINK + BOLD + "| " + title + RESET);
        System.out.println(DEEP_PINK + "+" + "-".repeat(WIDTH - 2) + "+" + RESET);
    }

    private static void prompt(String label) {
        System.out.print(LIGHT_PINK + BOLD + "  " + label + ": " + RESET);
    }

    private static void note(String message) {
        System.out.println(CYAN + "  [INFO] " + RESET + message);
    }

    private static void success(String message) {
        System.out.println(GREEN + "  [APPROVED] " + RESET + message);
    }

    private static void warning(String message) {
        System.out.println(YELLOW + "  [NOTICE] " + RESET + message);
    }

    private static void error(String message) {
        System.out.println(RED + "  [ERROR] " + RESET + message);
    }

    private static Venue chooseVenue(Scanner input) {
        Venue[] venues = Venue.values();
        System.out.println(WHITE + "  FACILITIES REQUESTED" + RESET);
        for (int i = 0; i < venues.length; i++) {
            System.out.printf(LIGHT_PINK + "    [%d] " + RESET + "%-28s %sCapacity: %d%s%n",
                    i + 1, venues[i], GRAY, venues[i].getBaseCapacity(), RESET);
        }
        while (true) {
            int choice = readPositiveInt(input, "Select facility number");
            if (choice <= venues.length) return venues[choice - 1];
            warning("Choose a number from the displayed facility list.");
        }
    }

    private static SetupType chooseSetup(Scanner input) {
        while (true) {
            System.out.println("  Setup options: " + LIGHT_PINK + "[1]" + RESET + " Chairs only   "
                    + LIGHT_PINK + "[2]" + RESET + " With tables");
            int choice = readPositiveInt(input, "Select room setup");
            if (choice == 1) return SetupType.CHAIRS_ONLY;
            if (choice == 2) return SetupType.WITH_TABLES;
            warning("Enter 1 or 2.");
        }
    }

    private static LocalDate readDate(Scanner input) {
        while (true) {
            prompt("Date/s needed (YYYY-MM-DD)");
            try {
                return LocalDate.parse(input.nextLine().trim());
            } catch (DateTimeParseException ex) {
                warning("Enter a valid date, for example 2026-12-15.");
            }
        }
    }

    private static LocalTime readTime(Scanner input) {
        while (true) {
            prompt("Start time (HH:MM, 24-hour)");
            try {
                return LocalTime.parse(input.nextLine().trim());
            } catch (DateTimeParseException ex) {
                warning("Enter a valid time, for example 09:30.");
            }
        }
    }

    private static Map<Equipment, Integer> readEquipment(Scanner input) {
        Map<Equipment, Integer> requested = new HashMap<>();
        if (readYesNo(input, "Request a projector? (y/n)")) {
            int quantity = readPositiveInt(input,
                    "Projector quantity (available: " + PROJECTOR.getAvailableQuantity() + ")");
            requested.put(PROJECTOR, quantity);
        }
        return requested;
    }

    private static void simulateOverride(PpaProcessing ppa, ReservationForm original) {
        warning("UNEXPECTED EVENT: a priority reservation has taken this venue slot.");
        String slipNo = "SYS-OVR-" + original.getPinkSlipNo();
        boolean needsRegistrar = original.getVenue() == Venue.CLASSROOM;
        ReservationForm replacement = new ReservationForm(slipNo, "Campus Administration",
                "Priority Events Office", "Emergency campus event", original.getVenue(),
                original.getSetupType(), original.getParticipants(), original.getDate(),
                original.getStartTime(), original.getDurationMinutes(), new HashMap<>(), needsRegistrar);
        FinalReservationStatus slip = ppa.issueOverridePinkSlip(replacement, original);
        slip.printSummary(replacement);
        if (!replacement.isPinkSlipIssued()) return;

        replacement.getApproval().approveDepartmentHead();
        replacement.getApproval().approveDean();
        replacement.getApproval().approveOSA();
        if (needsRegistrar) replacement.getApproval().approveRegistrar();

        String[] reasons = {"Emergency campus event", "Official institutional activity",
                "Urgent facilities requirement"};
        String reason = reasons[ThreadLocalRandom.current().nextInt(reasons.length)];
        ppa.overrideReservation(original, replacement, reason).printSummary(replacement);
        warning("Displaced reservation status: " + original.getStatus());
        warning("Override reason: " + original.getOverrideReason());
    }

    private static boolean approve(Scanner input, ReservationForm form, String label, String office) {
        if (readYesNo(input, label + " approval? (y/n)")) {
            switch (office) {
                case "department head": form.getApproval().approveDepartmentHead(); break;
                case "dean": form.getApproval().approveDean(); break;
                case "osa": form.getApproval().approveOSA(); break;
                case "registrar": form.getApproval().approveRegistrar(); break;
                default: throw new IllegalArgumentException("Unknown approval office.");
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

    private static int readPositiveInt(Scanner input, String label) {
        while (true) {
            prompt(label);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value > 0) return value;
            } catch (NumberFormatException ignored) {
            }
            warning("Enter a whole number greater than zero.");
        }
    }

    private static boolean readYesNo(Scanner input, String label) {
        while (true) {
            prompt(label);
            String answer = input.nextLine().trim().toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) return true;
            if (answer.equals("n") || answer.equals("no")) return false;
            warning("Enter y or n.");
        }
    }

    private static void printFooter() {
        System.out.println();
        System.out.println(PINK + BOLD + "=".repeat(WIDTH) + RESET);
        centered("END OF PPA RESERVATION PROCESS", BOLD + LIGHT_PINK);
        centered("Please keep your pink slip / request number for reference.", DIM + WHITE);
        System.out.println(PINK + BOLD + "=".repeat(WIDTH) + RESET);
    }
}
