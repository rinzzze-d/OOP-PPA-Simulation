import java.time.LocalDateTime;

public class ReservationForm {
    private final String pinkSlipNo;
    private final String requesterName;
    private final String organizationOrOffice;
    private final String activityPurpose;
    private final String venueName;
    private final boolean needsOsaApproval;
    private final boolean needsChairpersonApproval;
    private final boolean needsDeanApproval;
    private final SetupType setupType; //setupType must be initilaized through in enums
    private final int participants;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;


    private boolean pinkSlipIssued;
    private boolean chairpersonApproved;
    private boolean deanApproved;
    private boolean osaApproved;
    private boolean janitorNeeded;
    private BookingStatus status = BookingStatus.PENDING; // Default status is PENDING

    public ReservationForm(String pinkSlipNo, String requesterName, String organizationOrOffice, String activityPurpose, String venueName, boolean needsOsaApproval, boolean needsChairpersonApproval, boolean needsDeanApproval, SetupType setupType, int participants, LocalDateTime startTime, LocalDateTime endTime) {
        this.pinkSlipNo = pinkSlipNo;
        this.requesterName = requesterName;
        this.organizationOrOffice = organizationOrOffice;
        this.activityPurpose = activityPurpose;
        this.venueName = venueName;
        this.needsOsaApproval = needsOsaApproval;
        this.needsChairpersonApproval = needsChairpersonApproval;
        this.needsDeanApproval = needsDeanApproval;
        this.setupType = setupType;
        this.participants = participants; 
        this.startTime = startTime; 
        this.endTime = endTime; 
    }

    public void setPinkSlipIssued(boolean pinkSlipIssued) {
        this.pinkSlipIssued = pinkSlipIssued;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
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

    public String getVenueName() {
        return venueName;
    }

    public boolean getNeedsOsaApproval() {
        return needsOsaApproval;
    }

    public boolean getNeedsChairpersonApproval() {
        return needsChairpersonApproval;
    }

   public boolean getNeedsDeanApproval() {
        return needsDeanApproval;
    }

    public SetupType getSetupType() {
        return setupType;
    }

    public int getParticipants() {
        return participants;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public boolean isPinkSlipIssued() {
        return pinkSlipIssued;
    }

    public boolean isChairpersonApproved() {
        return chairpersonApproved;
    }

    public boolean isDeanApproved() {
        return deanApproved;
    }

    public boolean isOsaApproved() {
        return osaApproved;
    }

    public boolean isJanitorNeeded() {
        return janitorNeeded;
    }

    public BookingStatus getStatus() {
        return status;
    }
}
