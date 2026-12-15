import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Scanner;

import enums.ReservationStatus;
import enums.SetupType;
import models.Equipment;
import models.Venue;

// Saves reservations in a text file, with one tab-separated reservation per line.
public class ReservationStore {
    private String fileName;
    private Equipment projector;

    // Use the default reservation file when no filename is provided.
    public ReservationStore() {
        this("reservations.tsv", null);
    }

    public ReservationStore(String fileName) {
        this(fileName, null);
    }

    public ReservationStore(String fileName, Equipment projector) {
        this.fileName = fileName;
        this.projector = projector;
    }

    // PpaProcessing supplies the live equipment object so loaded quantities update the same stock.
    public void setProjector(Equipment projector) {
        this.projector = projector;
    }

    // Add a new row when a booking is confirmed, cancelled, or overridden.
    public void save(ReservationForm form) {
        String projectors = "";
        if (projector != null && form.getEquipment().containsKey(projector)) {
            projectors = projector.getEquipmentId() + ":" + form.getEquipment().get(projector);
        }

        String reason = form.getOverrideReason();
        if (reason == null) reason = "";

        try {
            // The true argument makes FileWriter add this row to the end of the file.
            PrintWriter writer = new PrintWriter(new FileWriter(fileName, true));
            writer.println(clean(form.getPinkSlipNo()) + "\t"
                    + clean(form.getRequesterName()) + "\t"
                    + clean(form.getOrganizationOrOffice()) + "\t"
                    + clean(form.getActivityPurpose()) + "\t"
                    + form.getVenue() + "\t"
                    + form.getSetupType() + "\t"
                    + form.getParticipants() + "\t"
                    + form.getDate() + "\t"
                    + form.getStartTime() + "\t"
                    + form.getDurationMinutes() + "\t"
                    + form.getStatus() + "\t"
                    + clean(reason) + "\t"
                    + projectors);
            writer.close();
        } catch (Exception e) {
            // Report the storage problem instead of silently claiming data was saved.
            throw new RuntimeException("Could not save to " + fileName, e);
        }
    }

    // Load the latest saved row for each pink-slip number.
    public ArrayList<ReservationForm> load() {
        ArrayList<ReservationForm> list = new ArrayList<ReservationForm>();
        File file = new File(fileName);
        if (!file.exists()) return list;

        try {
            Scanner reader = new Scanner(new FileReader(file));
            while (reader.hasNextLine()) {
                String[] values = reader.nextLine().split("\t", -1);
                if (values.length != 13) {
                    System.out.println("Warning: skipped an unreadable line in " + fileName);
                    continue;
                }

                // Earlier corrected copies saved Base64-encoded columns; decode those rows too.
                if (!isVenueName(values[4])) {
                    for (int i = 0; i < values.length; i++) {
                        values[i] = new String(Base64.getDecoder().decode(values[i]), "UTF-8");
                    }
                }

                ReservationForm form = createForm(values);
                int oldIndex = findIndex(list, form.getPinkSlipNo());
                if (oldIndex == -1) list.add(form);
                else list.set(oldIndex, form);
            }
            reader.close();
        } catch (Exception e) {
            // Fail closed so unreadable history cannot allow a duplicate booking.
            throw new RuntimeException("Could not read " + fileName + ": " + e.getMessage(), e);
        }
        return list;
    }

    public boolean hasReservation(String pinkSlipNo) {
        return findIndex(load(), pinkSlipNo) != -1;
    }

    private ReservationForm createForm(String[] values) {
        HashMap<Equipment, Integer> equipment = new HashMap<Equipment, Integer>();
        if (!values[12].isEmpty() && projector != null) {
            String[] parts = values[12].split(":");
            equipment.put(projector, Integer.parseInt(parts[1]));
        }

        Venue venue = Venue.valueOf(values[4]);
        ReservationForm form = new ReservationForm(values[0], values[1], values[2], values[3],
                venue, SetupType.valueOf(values[5]), Integer.parseInt(values[6]),
                LocalDate.parse(values[7]), LocalTime.parse(values[8]),
                Integer.parseInt(values[9]), equipment, venue == Venue.CLASSROOM);

        // Restore the saved lifecycle status so old bookings still block their time slot.
        ReservationStatus status = ReservationStatus.valueOf(values[10]);
        if (status == ReservationStatus.BOOKED) {
            form.markBooked();
        
            if (!form.getEquipment().isEmpty()) {
                form.markEquipmentReserved();
            }
        }
        else if (status == ReservationStatus.CANCELLED) form.markCancelled();
        else if (status == ReservationStatus.OVERRIDDEN) form.markOverridden(values[11]);
        else if (status == ReservationStatus.DECLINED) form.getApproval().rejectApproval("department head");
        return form;
    }

    private int findIndex(ArrayList<ReservationForm> list, String pinkSlipNo) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getPinkSlipNo().equals(pinkSlipNo)) return i;
        }
        return -1;
    }

    private boolean isVenueName(String value) {
        for (Venue venue : Venue.values()) {
            if (venue.name().equals(value)) return true;
        }
        return false;
    }

    // Tabs and line breaks would split a saved row, so replace them with spaces.
    private String clean(String value) {
        if (value == null) return "";
        return value.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}
