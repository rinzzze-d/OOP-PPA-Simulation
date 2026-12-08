
package models;

public enum Venue {
//values are assummed, to be updated once we coordinate with ma'am Zarina
    ALINGAL_MULTIPURPOSE_HALL(500),
    ALINGAL_FUNCTION_HALL(60),
    COVERED_COURT(400),
    XAVIER_HALL(250),
    GYMNASIUM(600),
    ARRUPE_CONVENTION_HALL(300),
    CLASSROOM(40);

    private final int baseCapacity;

    Venue(int baseCapacity) {
        this.baseCapacity = baseCapacity;
    }

    public int getBaseCapacity() {
        return baseCapacity;
    }
}
