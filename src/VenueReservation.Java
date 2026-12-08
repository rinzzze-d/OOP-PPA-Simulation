import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Implementing enum for the fixed list of values

enum BookingStatus {
    BLOCKED,
    PENDING,
    APPROVED,
    REJECTED,
    CANCELLED,
    TRANSFERRED
}

enum SetupType {
    CHAIRS_ONLY,
    WITH_TABLES,
}

class Venue {
    private String name;
    private int baseCapacity;
    private boolean needsRegistrarCheck;
    private boolean needsOsaApproval;

    public Venue(String name, int baseCapacity, boolean needsRegistrarCheck, boolean needsOsaApproval) {
        this.name = name;
        this.baseCapacity = baseCapacity;
        this.needsRegistrarCheck = needsRegistrarCheck;
        this.needsOsaApproval = needsOsaApproval;
    }

    public String getName() {
        return name;
    }

    public boolean needsRegistrarCheck() {
        return needsRegistrarCheck;
    }

    public boolean needsOsaApproval() {
        return needsOsaApproval;
    }

    public int getEffectiveCapacity(SetupType setupType) {
        if (setupType == SetupType.CHAIRS_ONLY) {
            return baseCapacity;
        } else if (setupType == SetupType.WITH_TABLES) {
            return baseCapacity - 20; // Assuming tables reduce capacity by 20
        } else {
            throw new IllegalArgumentException("Unknown setup type: " + setupType);
        }
    }
}

class Reservation {
    private String formNumber;
    private String requesterOrg;
    private String activityName;
    private Venue venue;
    private SetupType setupType;
    private int participants;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private BookingStatus status;
    private boolean deptHeadApproved;
    private boolean osaApproved;
    private boolean registrarApproved;
    private boolean pinkSlipReady;

    public Reservation(String formNumber, String requesterOrg, String activityName, Venue venue,
                       SetupType setupType, int participants, LocalDateTime startTime, LocalDateTime endTime, boolean pinkSlipReady) {
        this.formNumber = formNumber;
        this.requesterOrg = requesterOrg;
        this.activityName = activityName;
        this.venue = venue;
        this.setupType = setupType;
        this.participants = participants;
        this.startTime = startTime;
        this.endTime = endTime;
        this.pinkLSlipReady = pinkSlipReady;
        this.status = BookingStatus.PENDING;
    }

    public String getFormNumber() {
        return formNumber;
    }

    public Venue getVenue() {
        return venue;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void approveDeptHead() {
        this.deptHeadApproved = true;
        updateStatus();
    }

    public void approveOsa() {
        this.osaApproved = true;
        updateStatus();
    }

    public void approveRegistrar() {
        this.registrarApproved = true;
        updateStatus();
    }

    public boolean overLapsWith(Reservation other) {
        if (this.status == BookingStatus.CANCELLED || other.status == BookingStatus.CANCELLED || this.status == BookingStatus.TRANSFERRED || other.status == BookingStatus.TRANSFERRED) {
            return false;
        }

        if (!this.venue.getName().equalsIgnoreCase((other.venue.getName()))) {
            return false;
        }
S
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(other.startTime);

    }

    public void approvedBooking() {
        int maxCapacity = venue.getEffectiveCapacity(setupType);
        boolean capacityOK = participants <= maxCapacity;
        boolean deptOK = deptHeadApproved;
        boolean osaOK = !venue.needsOsaApproval() || osaApproved;
        boolean registrarOK = !venue.needsRegistrarCheck() || registrarApproved;

        if (!capacityOK) {
            System.out.println("Cannot approve booking: participants exceed venue capacity.");
            return;
        }

        if (!deptOK || !osaOK || !registrarOK) {
            System.out.println("Cannot approve booking: missing required approvals.");
            return;
        }

        this.status = BookingStatus.APPROVED;
        System.out.println("Booking approved successfully.");
    }

    public void cancelOrTransfer(BookingStatus NewStatus, String countersignerName){
        if (newStatus != BookingStatus.CANCELLED && newStatus != BookingStatus.TRANSFERRED) {
            System.out.println("[" + formNumber + "] Invalid status change.");
            return;
        }
        if (countersignerName == null || countersignerName.isBlank()) {
            System.out.println("[" + formNumber + "] Blocked: Countersignature is required to cancel or transfer.");
            return;
        }
        this.status = newStatus;
        System.out.println("[" + formNumber + "] Updated to " + newStatus + " (Countersigned by " + countersignerName + ").");
    }
    
    public void printSlip() {
        System.out.println("--- PINK SLIP SUMMARY ---");
        System.out.println("Form No.: " + formNumber);
        System.out.println("Org / Activity: " + requesterOrg + " - " + activityName);
        System.out.println("Venue & Setup: " + venue.getName() + " (" + setupStyle + ")");
        System.out.println("Participants: " + participants + " / Max: " + venue.getEffectiveCapacity(setupStyle));
        System.out.println("Pink Slip Ready for Janitor: " + (pinkSlipReady ? "Yes" : "No"));
        System.out.println("Status: " + status);
    }
}
       
