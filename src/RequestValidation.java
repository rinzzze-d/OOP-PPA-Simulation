
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import models.Venue;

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

        // Check if the selected venue is valid and available.
        if (!isVenueAvailable(
                venue, date, startTime, durationMinutes,
                existingReservations)) {

            System.out.println(
                    "The venue is unavailable or already reserved during that time.");
            return false;
        }

        // Check if the requested equipment is available.
        if (!isEquipmentAvailable(
                requestedEquipment, availableEquipment)) {

            System.out.println(
                    "One or more requested equipment items are unavailable.");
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

        if (date == null || startTime == null || durationMinutes <= 0) {
            return false;
        }

        // Prevent reservations on dates that have already passed.
        if (date.isBefore(LocalDate.now())) {
            return false;
        }

        // Prevent reservations at times that have already passed today.
        LocalDateTime requestedStart =
                LocalDateTime.of(date, startTime);

        if (requestedStart.isBefore(LocalDateTime.now())) {
            return false;
        }

        // Prevent reservations from extending into the next day.
        LocalDateTime requestedEnd =
                requestedStart.plusMinutes(durationMinutes);

        return requestedEnd.toLocalDate().equals(date);
    }

    // Checks whether the selected venue has an overlapping reservation.
    public boolean isVenueAvailable(
            Venue venue,
            LocalDate date,
            LocalTime startTime,
            int durationMinutes,
            List<ReservationSlot> existingReservations) {

        if (venue == null
                || !isDateTimeValid(date, startTime, durationMinutes)
                || existingReservations == null) {

            return false;
        }

        LocalTime requestedEnd =
                startTime.plusMinutes(durationMinutes);

        // Examine all existing reservations.
        for (ReservationSlot slot : existingReservations) {

            // Ignore empty or inactive reservation slots.
            if (slot == null || !slot.isActive()) {
                continue;
            }

            // Check whether the existing reservation has valid details.
            if (slot.getVenue() == null
                    || slot.getDate() == null
                    || slot.getStartTime() == null
                    || slot.getEndTime() == null) {

                // Avoid approving a request when an active reservation
                // contains incomplete scheduling information.
                return false;
            }

            // Check if the existing reservation uses the same venue and date.
            // Venue is an enum, so compare its values directly.
            boolean sameVenue = venue == slot.getVenue();

            boolean sameDate = date.equals(slot.getDate());

            if (sameVenue && sameDate) {

                // Check whether the existing reservation has a valid time range.
                if (!slot.getStartTime().isBefore(slot.getEndTime())) {
                    return false;
                }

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

            // Check for invalid equipment names or quantities.
            if (equipmentName == null
                    || equipmentName.trim().isEmpty()
                    || wanted == null
                    || wanted <= 0) {

                return false;
            }

            Integer inStock = available.get(equipmentName);

            // Check if the requested quantity exceeds the inventory.
            if (inStock == null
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
