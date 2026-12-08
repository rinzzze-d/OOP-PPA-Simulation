public class FinalReservationStatus {
    private final String pinkSlipNo;
    private final ReservationStatus status;
    private final String remarks;

    public FinalReservationStatus(String pinkSlipNo, BookingStatus status, String remarks) {
        this.pinkSlipNo = pinkSlipNo;
        this.status = status;
        this.remarks = remarks;
    }

    // Getters
    public String getPinkSlipNo() {
        return pinkSlipNo;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void printSummary(ReservationForm form) {
        System.out.println("--- PINK SLIP SUMMARY ---");
        System.out.println("Pink Slip No: " + pinkSlipNo);
        if (form != null) {
            System.out.println("Organization/Office: " + form.getOrganizationOrOffice());
            System.out.println("Activity Purpose: " + form.getActivityPurpose());
            System.out.println("Venue Name: " + form.getVenueName());
            System.out.println("Setup Type: " + form.getSetupType());
        }
        System.out.println("Status: " + status);
        System.out.println("Remarks: " + remarks);
    }
}
