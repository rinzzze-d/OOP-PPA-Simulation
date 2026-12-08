import java.util.ArrayList;
import java.util.List;

public class PpaProcessing {
    private final RequestValidation validator;
    private final SignApprovals approval;
    private final List<ReservationForm> processedForms = new ArrayList<>();

    public PpaProcessing(RequestValidation validator, SignApprovals approval) {
        this.validator = validator;
        this.approval = approval;
    }

    public FinalReservationStatus issuePinkSlip(ReservationForm form) {
        if (form == null) {
            return new FinalReservationStatus("N/A", BookingStatus.AVAILABLE_CHECKED, "Cannot issue pink slip: form is missing.");
        }

        // Check if there is an existing form that is non-transferred and has same venue and time
        boolean hasOverlap = validator.hasTimeOverlap(form,
            form.getVenueName(),
            form.getStartTime(),
            form.getEndTime(),
            processedForms
        );

        if (hasOverlap) {
            return new FinalReservationStatus(
                form.getPinkSlipNo(),
                form.getStatus(),
                "Conflict detected: venue is already booked for the requested time."
            );
        }

        // Mark pink slip as issued and update status to PENDING
        form.setPinkSlipIssued(true);
        form.setStatus(BookingStatus.PENDING);

        // Add the form to the list of processed forms
        if (!processedForms.contains(form)) {
            processedForms.add(form);
        }

        // Return the updated status of the form
        return new FinalReservationStatus(
            form.getPinkSlipNo(), 
            form.getStatus(), 
            "Pink slip issued successfully.");

    }

    public FinalReservationStatus finalizeReservation(ReservationForm form) {
        if (form == null) {
            return new FinalReservationStatus("N/A", BookingStatus.AVAILABLE_CHECKED, "Cannot finalize reservation: form is missing.");
        }

        // Check if the form has been issued a pink slip
        if (!form.isPinkSlipIssued()) {
            return new FinalReservationStatus(
                form.getPinkSlipNo(), 
                form.getStatus(), 
                "Cannot finalize reservation: pink slip not issued.");
        }

        // Check if all required approvals are obtained
        boolean allApprovalsObtained = approval.areAllApprovalsObtained(
            form.getNeedsChairpersonApproval(),
            form.getNeedsDeanApproval(),
            form.getNeedsOsaApproval(),
            form.isChairpersonApproved(),
            form.isDeanApproved(),
            form.isOsaApproved()
        );
        
        if (!allApprovalsObtained) {
            return new FinalReservationStatus(
                form.getPinkSlipNo(), 
                form.getStatus(), 
                "Cannot finalize reservation: not all approvals obtained.");
        }

        // Update status to APPROVED
        form.setStatus(BookingStatus.APPROVED);

        if (!processedForms.contains(form)) {
            processedForms.add(form);
        }

        // Return the updated status of the form
        return new FinalReservationStatus(
            form.getPinkSlipNo(), 
            form.getStatus(), 
            "Reservation finalized successfully.");
    }

    public List<ReservationForm> getProcessedForms() {
        return processedForms;
    }
}
