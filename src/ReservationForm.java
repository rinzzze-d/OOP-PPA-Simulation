import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import enums.ReservationStatus;
import enums.SetupType;
import models.Venue;
import models.Equipment;

public class ReservationForm {
    private final String pinkSlipNo, requesterName, organizationOrOffice, activityPurpose;
    private final Venue venue;
    private final SetupType setupType; 
    private final int participants, durationMinutes;
    private final LocalDate date;
    private final LocalTime startTime;
    private final Map<Equipment, Integer> equipment;
    private final SignApproval approval;

    private boolean pinkSlipIssued;
    private boolean booked;
    private boolean blocked;
    private boolean equipmentReserved;
    private boolean cancelled;
    private boolean overridden;
    private String overrideReason;

    public ReservationForm(String pinkSlipNo, String requesterName, String organizationOrOffice, String activityPurpose, Venue venue, SetupType setupType, int participants,LocalDate date, LocalTime startTime, int durationMinutes, Map<Equipment, Integer> equipment, boolean requiresRegistrar) {
        this.pinkSlipNo = pinkSlipNo;
        this.requesterName = requesterName;
        this.organizationOrOffice = organizationOrOffice;
        this.activityPurpose = activityPurpose;
        this.venue = venue;
        this.setupType = setupType;
        this.participants = participants; 
        this.date = date;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes;
        this.equipment = equipment;
        this.approval = new SignApproval(requiresRegistrar);
    }

    public void markBlocked() { blocked = true; }

    public ReservationStatus getStatus() {
        if (cancelled) return ReservationStatus.CANCELLED;
        if (overridden) return ReservationStatus.OVERRIDDEN;
        if (booked) return ReservationStatus.BOOKED;
    
        ReservationStatus current = approval.getReservationStatus();
        if (current == ReservationStatus.DECLINED) return current;
        if (blocked && !pinkSlipIssued) return ReservationStatus.BLOCKED;
        return current;
    }

    public RequestValidation.ReservationSlot toSlot() {
        return new RequestValidation.ReservationSlot(venue, date, startTime,
                startTime.plusMinutes(durationMinutes),
                getStatus() != ReservationStatus.DECLINED);
    }

    public void markPinkSlipIssued() { 
        pinkSlipIssued = true; 
    
    }
    public void markBooked() { 
        booked = true;
    }

    public boolean isPinkSlipIssued() {
        return pinkSlipIssued;
    }

    public SignApproval getApproval() {
        return approval;
    }
    public String getPinkSlipNo() {
        return pinkSlipNo;
    } 

    public String getRequesterName() {
        return requesterName;
    }
    public String getOrganizationOrOffice() {
        return organizationOrOffice;
    }
    public String getActivityPurpose() {
        return activityPurpose;
    }
    public Venue getVenue() {
        return venue;
    }
    public SetupType getSetupType() {
        return setupType;
    }
    public int getParticipants() {
        return participants;
    }
    public LocalDate getDate() {
        return date;
    }
    public LocalTime getStartTime() {
        return startTime;
    }
    public int getDurationMinutes() {
        return durationMinutes;
    }
    public Map<Equipment, Integer> getEquipment() {
        return equipment;
    }

    public void markEquipmentReserved() {
    equipmentReserved = true;
    }

    public boolean isEquipmentReserved() {
        return equipmentReserved;
    }
    
    public void markEquipmentReleased() {
        equipmentReserved = false;
    }
    
    public void markCancelled() {
        cancelled = true;
        booked = false;
    }
    
    public void markOverridden(String reason) {
        overridden = true;
        overrideReason = reason;
        booked = false;
    }
    
    public String getOverrideReason() {
        return overrideReason;
    }

}
