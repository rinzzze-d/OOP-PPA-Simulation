import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import enums.SetupType;
import models.Equipment;
import models.Venue;

public class Main {
    static Scanner scanner = new Scanner(System.in);
    static RequestValidation validator = new RequestValidation();
    static PpaProcessing ppa = new PpaProcessing(validator);
    static List<ReservationForm> clientPinkSlips = new ArrayList<>();

    // Sample equipment options on the pink slip
    static Equipment chairs = new Equipment("E01", "Chair", 200);
    static Equipment tables = new Equipment("E02", "Table", 30);

    public static void main(String[] args) {
        int choice = -1;

        while (choice != 0) {
            System.out.println("\n=== CLIENT PINK SLIP RESERVATION ===");
            System.out.println("1. Make a reservation (Fill out Pink Slip)");
            System.out.println("2. View my Pink Slip status");
            System.out.println("0. Exit");

            choice = readInt("Enter choice: ");

            if (choice == 1) {
                makePinkSlipReservation();
            } else if (choice == 2) {
                viewMyPinkSlips();
            } else if (choice == 0) {
                System.out.println("Exiting client view.");
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Client can ONLY reserve by filling out a Pink Slip
    static void makePinkSlipReservation() {
        System.out.println("\n--- FILL OUT PINK SLIP FORM ---");
        String slipNo = String.valueOf(clientPinkSlips.size() + 1);
        String requesterName = readText("Your name: ");
        String organizationOrOffice = readText("Organization / Office / Department: ");
        String activityPurpose = readText("Activity and purpose: ");

        Venue venue = pickVenue();
        SetupType setupType = pickSetupType();
        int participants = readInt("Number of participants: ");
        LocalDate date = readDate();
        LocalTime startTime = readStartTime();
        int durationMinutes = readInt("Duration in minutes: ");

        Map<Equipment, Integer> equipmentNeeded = new HashMap<>();
        int chairCount = readInt("Chairs needed (0 if none): ");
        if (chairCount > 0) {
            equipmentNeeded.put(chairs, chairCount);
        }

        int tableCount = readInt("Tables needed (0 if none): ");
        if (tableCount > 0) {
            equipmentNeeded.put(tables, tableCount);
        }

        boolean needsRegistrar = (venue == Venue.CLASSROOM);

        ReservationForm pinkSlip = new ReservationForm(
                slipNo,
                requesterName,
                organizationOrOffice,
                activityPurpose,
                venue,
                setupType,
                participants,
                date,
                startTime,
                durationMinutes,
                equipmentNeeded,
                needsRegistrar
        );

        // Submit through the Pink Slip flow only
        FinalReservationStatus statusResult = ppa.issuePinkSlip(pinkSlip);
        statusResult.printSummary(pinkSlip);

        if (pinkSlip.isPinkSlipIssued()) {
            clientPinkSlips.add(pinkSlip);
            System.out.println("Pink Slip submitted! Keep your slip number: " + slipNo);
        }
    }

    static void viewMyPinkSlips() {
        System.out.println("\n--- MY SUBMITTED PINK SLIPS ---");
        if (clientPinkSlips.isEmpty()) {
            System.out.println("No pink slips submitted yet.");
            return;
        }

        for (ReservationForm slip : clientPinkSlips) {
            System.out.println(
                    slip.getPinkSlipNo()
                    + " | Activity: " + slip.getActivityPurpose()
                    + " | Venue: " + slip.getVenue()
                    + " | Status: " + slip.getStatus()
            );
        }
    }

    static Venue pickVenue() {
        Venue[] venues = Venue.values();
        System.out.println("Choose Venue:");
        for (int i = 0; i < venues.length; i++) {
            System.out.println((i + 1) + ". " + venues[i]);
        }
        while (true) {
            int num = readInt("Venue number: ");
            if (num >= 1 && num <= venues.length) {
                return venues[num - 1];
            }
            System.out.println("Enter a number from 1 to " + venues.length + ".");
        }
    }

    static SetupType pickSetupType() {
        SetupType[] setups = SetupType.values();
        System.out.println("Choose Setup Type:");
        for (int i = 0; i < setups.length; i++) {
            System.out.println((i + 1) + ". " + setups[i]);
        }
        while (true) {
            int num = readInt("Setup number: ");
            if (num >= 1 && num <= setups.length) {
                return setups[num - 1];
            }
            System.out.println("Enter a number from 1 to " + setups.length + ".");
        }
    }

    static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    static int readInt(String prompt) {
        while (true) {
            String input = readText(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    static LocalDate readDate() {
        while (true) {
            String input = readText("Date (YYYY-MM-DD, e.g. 2026-12-15): ");
            try {
                return LocalDate.parse(input);
            } catch (Exception e) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    static LocalTime readStartTime() {
        while (true) {
            String input = readText("Start time (HH:MM, 24-hour, e.g. 09:00): ");
            try {
                return LocalTime.parse(input);
            } catch (Exception e) {
                System.out.println("Invalid time. Use HH:MM.");
            }
        }
    }
}