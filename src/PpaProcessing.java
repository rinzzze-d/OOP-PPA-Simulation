import java.util.ArrayList;

import enums.ReservationStatus;
import models.Equipment;

public class PpaProcessing {
    private RequestValidation validator;
    private ReservationStore store;
    private Equipment projector;
    private ArrayList<ReservationForm> processedForms = new ArrayList<ReservationForm>();

    public PpaProcessing(RequestValidation validator, ReservationStore store, Equipment projector) {
        this.validator = validator;
        this.store = store;
        this.projector = projector;

        // Deduct the projectors already used by saved bookings.
        for (ReservationForm saved : store.load()) {
            if (saved.getStatus() == ReservationStatus.BOOKED && !reserveProjectors(saved)) {
                throw new RuntimeException("Saved bookings use more projectors than we have.");
            }
        }
    }

    public FinalReservationStatus placeTentativeBlock(ReservationForm form) {
        if (store.hasReservation(form.getPinkSlipNo())) {
            return result(form, "Request number already exists in saved history.");
        }
        if (processedForms.contains(form)) {
            return result(form, "Already on the schedule.");
        }
        if (!isValid(form)) {
            return result(form, "Validation failed.");
        }
        form.markBlocked();
        processedForms.add(form);
        return result(form, "Tentative block placed.");
    }

    public FinalReservationStatus issuePinkSlip(ReservationForm form) {
        if (form.isPinkSlipIssued()) {
            return result(form, "Pink slip already issued.");
        }
        if (!isValid(form)) {
            return result(form, "Validation failed.");
        }
        form.markPinkSlipIssued();
        addToSchedule(form);
        return result(form, "Pink slip issued.");
    }

    public FinalReservationStatus finalizeReservation(ReservationForm form) {
        if (!form.isPinkSlipIssued()
                || form.getStatus() != ReservationStatus.PENDING_PPA_PROCESSING) {
            return result(form, "Not ready for PPA processing.");
        }
        if (!reserveProjectors(form)) {
            return result(form, "Equipment is no longer available.");
        }
        form.markEquipmentReserved();
        form.markBooked();
        addToSchedule(form);
        store.save(form);
        return result(form, "Reservation booked.");
    }

    // Checks a priority request while ignoring the booking it is going to replace.
    public FinalReservationStatus issueOverridePinkSlip(ReservationForm replacement,
            ReservationForm displaced) {
        if (displaced.getStatus() != ReservationStatus.BOOKED || replacement == displaced) {
            return result(replacement, "Only a different, settled booking can be overridden.");
        }
        if (!isValidOverride(replacement, displaced)) {
            return result(replacement, "Override request is invalid.");
        }
        replacement.markPinkSlipIssued();
        addToSchedule(replacement);
        return result(replacement, "Override request accepted for approval.");
    }

    public FinalReservationStatus overrideReservation(ReservationForm displaced,
            ReservationForm replacement, String reason) {
        if (reason.trim().isEmpty()) {
            return result(replacement, "An override reason is required.");
        }
        if (displaced == replacement || displaced.getStatus() != ReservationStatus.BOOKED) {
            return result(replacement, "The reservation to replace must currently be booked.");
        }
        if (!replacement.isPinkSlipIssued()
                || replacement.getStatus() != ReservationStatus.PENDING_PPA_PROCESSING) {
            return result(replacement, "Replacement is not approved for PPA processing.");
        }
        if (!overlaps(displaced, replacement) || !isValidOverride(replacement, displaced)) {
            return result(replacement,
                    "Replacement must overlap the selected booking and pass validation.");
        }

        // Free the old projectors first so the new booking can use them.
        releaseProjectors(displaced);
        if (!reserveProjectors(replacement)) {
            // Give the projectors back to the original booking.
            if (reserveProjectors(displaced)) {
                displaced.markEquipmentReserved();
            }
            return result(replacement,
                    "Replacement resources are unavailable; original booking remains active.");
        }

        displaced.markOverridden(reason);
        replacement.markEquipmentReserved();
        replacement.markBooked();
        addToSchedule(replacement);
        store.save(displaced);
        store.save(replacement);
        return result(replacement, "Reservation override completed: " + displaced.getPinkSlipNo()
                + " was overridden. Reason: " + reason);
    }

    public FinalReservationStatus cancelReservation(ReservationForm form) {
        releaseProjectors(form);
        form.markCancelled();
        store.save(form);
        return result(form, "Reservation cancelled and resources released.");
    }

    public ArrayList<ReservationForm> getProcessedForms() {
        return processedForms;
    }

    private void addToSchedule(ReservationForm form) {
        if (!processedForms.contains(form)) {
            processedForms.add(form);
        }
    }

    private int countProjectors(ReservationForm form) {
        if (form.getEquipment().containsKey(projector)) {
            return form.getEquipment().get(projector);
        }
        return 0;
    }

    // Returns false if there are not enough projectors.
    private boolean reserveProjectors(ReservationForm form) {
        int count = countProjectors(form);
        if (count == 0) {
            return true;
        }
        return projector.reserve(count);
    }

    private void releaseProjectors(ReservationForm form) {
        if (form.isEquipmentReserved()) {
            projector.returnEquipment(countProjectors(form));
            form.markEquipmentReleased();
        }
    }

    // Time slots of all other requests, both from this run and from the saved file.
    private ArrayList<RequestValidation.ReservationSlot> getOtherSlots(ReservationForm form,
            ReservationForm ignored) {
        ArrayList<RequestValidation.ReservationSlot> slots =
                new ArrayList<RequestValidation.ReservationSlot>();
        for (ReservationForm other : processedForms) {
            if (other != form && other != ignored) {
                slots.add(other.toSlot());
            }
        }
        for (ReservationForm saved : store.load()) {
            boolean sameAsForm = saved.getPinkSlipNo().equals(form.getPinkSlipNo());
            boolean sameAsIgnored = ignored != null
                    && saved.getPinkSlipNo().equals(ignored.getPinkSlipNo());
            if (!sameAsForm && !sameAsIgnored) {
                slots.add(saved.toSlot());
            }
        }
        return slots;
    }

    private boolean isValid(ReservationForm form) {
        return validator.validateRequest(form.getVenue(), form.getSetupType(), form.getParticipants(), 
                form.getDate(), form.getStartTime(), form.getDurationMinutes(),form.getEquipment(),
                getOtherSlots(form, null));
    }

    private boolean isValidOverride(ReservationForm form, ReservationForm displaced) {
        return validator.isCapacityValid(form.getVenue(), form.getSetupType(),
                form.getParticipants())
                && validator.isVenueAvailable(form.getVenue(), form.getDate(),
                        form.getStartTime(), form.getDurationMinutes(),
                        getOtherSlots(form, displaced));
    }

    // They overlap if the first booking alone would make the second one unavailable.
    private boolean overlaps(ReservationForm first, ReservationForm second) {
        ArrayList<RequestValidation.ReservationSlot> slots =
                new ArrayList<RequestValidation.ReservationSlot>();
        slots.add(first.toSlot());
        return !validator.isVenueAvailable(second.getVenue(), second.getDate(),
                second.getStartTime(), second.getDurationMinutes(), slots);
    }

    private FinalReservationStatus result(ReservationForm form, String remarks) {
        return new FinalReservationStatus(form.getPinkSlipNo(), form.getStatus(), remarks);
    }
}
