
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public class RequestValidation {

    // Validates all the necessary details of a reservation request.
    public boolean validateRequest(
            Venue venue,
            LocalDate date,
            LocalTime startTime,
            int durationMinutes,
            Map<String, Integer> requestedEquipment,
            Map<String, Integer> availableEquipment,
            List<ReservationSlot> existingReservations) {

        // Check if the requested date and time are valid.
        if (!isDateTimeValid(date, startTime, durationMinutes)) {
            System.out.println("Invalid date or time.");
            return false;
        }

        // Check if the selected venue is available.
        if (!isVenueAvailable(
                venue, date, startTime, durationMinutes,
                existingReservations)) {
            System.out.println("The venue is already reserved during that time.");
            return false;
        }

        // Check if the requested equipment is available.
        if (!isEquipmentAvailable(
                requestedEquipment, availableEquipment)) {
            System.out.println("One or more requested equipment items are unavailable.");
            return false;
        }

        // All validation checks have passed.
        return true;
    }

    // Validates the requested date, start time, and duration.
    public boolean isDateTimeValid(
            LocalDate date,
            LocalTime startTime,
            int durationMinutes) {

        return date != null
                && startTime != null
                && !date.isBefore(LocalDate.now())
                && durationMinutes > 0
                && durationMinutes <= 1440 - startTime.toSecondOfDay() / 60;
    }

    // Checks whether the selected venue has an overlapping reservation.
    public boolean isVenueAvailable(
            Venue venue,
            LocalDate date,
            LocalTime startTime,
            int durationMinutes,
            List<ReservationSlot> existingReservations) {

        if (venue == null || date == null || startTime == null
                || existingReservations == null || durationMinutes <= 0) {
            return false;
        }

        LocalTime requestedEnd = startTime.plusMinutes(durationMinutes);

        // Examine all existing reservations.
        for (ReservationSlot slot : existingReservations) {

            // Ignore empty or inactive reservation slots.
            if (slot == null || !slot.isActive() || slot.getVenue() == null) {
                continue;
            }

            // Check if the existing reservation uses the same venue and date.
            boolean sameVenue = venue.getVenueId().equals(
                    slot.getVenue().getVenueId());

            boolean sameDate = date.equals(slot.getDate());

            if (sameVenue && sameDate) {

                // Check whether the requested time overlaps with an existing reservation.
                boolean overlaps =
                        startTime.isBefore(slot.getEndTime())
                        && slot.getStartTime().isBefore(requestedEnd);

                if (overlaps) {
                    return false;
                }
            }
        }

        // No scheduling conflicts were found.
        return true;
    }

    // Checks whether enough equipment is available for the request.
    public boolean isEquipmentAvailable(
            Map<String, Integer> requested,
            Map<String, Integer> available) {

        // No equipment requested means this check automatically passes.
        if (requested == null || requested.isEmpty()) {
            return true;
        }

        if (available == null) {
            return false;
        }

        // Compare the requested quantity with the available inventory.
        for (Map.Entry<String, Integer> item : requested.entrySet()) {

            String equipmentName = item.getKey();
            Integer wanted = item.getValue();
            Integer inStock = available.get(equipmentName);

            if (equipmentName == null
                    || wanted == null
                    || wanted <= 0
                    || inStock == null
                    || inStock < 0
                    || wanted > inStock) {

                return false;
            }
        }

        return true;
    }

    // Helper class representing the time slot of an existing reservation.
    public static class ReservationSlot {

        private final Venue venue;
        private final LocalDate date;
        private final LocalTime startTime;
        private final LocalTime endTime;
        private final boolean active;

        // Initializes the details of an existing reservation.
        public ReservationSlot(
                Venue venue,
                LocalDate date,
                LocalTime startTime,
                LocalTime endTime,
                boolean active) {

            this.venue = venue;
            this.date = date;
            this.startTime = startTime;
            this.endTime = endTime;
            this.active = active;
        }

        // Returns the venue of the existing reservation.
        public Venue getVenue() {
            return venue;
        }

        public LocalDate getDate() {
            return date;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public boolean isActive() {
            return active;
        }
    }
}
