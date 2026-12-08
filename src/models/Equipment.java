
package models;

public class Equipment {

    private String equipmentId;
    private String equipmentName;
    private int totalQuantity;
    private int availableQuantity;

    // Constructor
    public Equipment(String equipmentId, String equipmentName, int totalQuantity) {
        if (totalQuantity < 0) {
            throw new IllegalArgumentException(
                    "Total quantity cannot be negative.");
        }
    
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
    }

    // Getters
    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    // Check if requested quantity is available
    public boolean isAvailable(int requestedQuantity) {
        return requestedQuantity > 0
                && requestedQuantity <= availableQuantity;
    }

    // Reserve equipment
    public boolean reserve(int requestedQuantity) {
        if (isAvailable(requestedQuantity)) {
            availableQuantity -= requestedQuantity;
            return true;
        }

        return false;
    }

    // Return equipment after use
    public void returnEquipment(int returnedQuantity) {
        if (returnedQuantity > 0
                && availableQuantity + returnedQuantity <= totalQuantity) {
            availableQuantity += returnedQuantity;
        }
    }

    // Display equipment information
    public void displayEquipment() {
        System.out.println("Equipment ID: " + equipmentId);
        System.out.println("Equipment Name: " + equipmentName);
        System.out.println("Total Quantity: " + totalQuantity);
        System.out.println("Available Quantity: " + availableQuantity);
    }
}
