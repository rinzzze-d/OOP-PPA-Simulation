import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import enums.ReservationStatus;
import models.Equipment;

public class PpaProcessing {
    private final RequestValidation validator;
    private final List<ReservationForm> processedForms = new ArrayList<>();

    public PpaProcessing(RequestValidation validator) {
        this.validator = validator;
    }

    public FinalReservationStatus placeTentativeBlock(ReservationForm form) {
        if (processedForms.contains(form)) return result(form, "Already on the schedule.");
        if (!isValid(form)) return result(form, "Validation failed.");
        form.markBlocked();
        processedForms.add(form);
        return result(form, "Tentative block placed.");
    }

    public FinalReservationStatus issuePinkSlip(ReservationForm form) {
        if (form.isPinkSlipIssued()) return result(form, "Pink slip already issued.");
        if (!isValid(form)) return result(form, "Validation failed.");
        form.markPinkSlipIssued();
        if (!processedForms.contains(form)) processedForms.add(form);
        return result(form, "Pink slip issued.");
    }

    public FinalReservationStatus finalizeReservation(ReservationForm form) {
        if (!form.isPinkSlipIssued()
                || form.getStatus() != ReservationStatus.PENDING_PPA_PROCESSING) {
            return result(form, "Not ready for PPA processing.");
        }
        if (!validator.isEquipmentAvailable(form.getEquipment())) {
            return result(form, "Equipment no longer available.");
        }
        if (form.getEquipment() != null) {
            for (Map.Entry<Equipment, Integer> item : form.getEquipment().entrySet()) {
                item.getKey().reserve(item.getValue());
            }
        }
        form.markBooked();
        return result(form, "Reservation booked.");
    }

    private boolean isValid(ReservationForm form) {
        List<RequestValidation.ReservationSlot> slots = new ArrayList<>();
        for (ReservationForm existing : processedForms) {
            if (existing != form) slots.add(existing.toSlot());
        }
        return validator.validateRequest(form.getVenue(), form.getSetupType(),form.getParticipants(), form.getDate(), form.getStartTime(),
            form.getDurationMinutes(), form.getEquipment(), slots);
    }

    private FinalReservationStatus result(ReservationForm form, String remarks) {
        return new FinalReservationStatus(form.getPinkSlipNo(), form.getStatus(), remarks);
    }
}
