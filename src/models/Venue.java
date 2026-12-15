package models;

public enum Venue {

    ALINGAL_MULTIPURPOSE_HALL(500),
    ALINGAL_FUNCTION_HALL(60),
    COVERED_COURT(400),
    XAVIER_HALL(250),
    GYMNASIUM(600),
    ARRUPE_CONVENTION_HALL(300),
    CLASSROOM(40);

    private final int baseCapacity;

    Venue(int baseCapacity) { this.baseCapacity = baseCapacity; }

    public int getBaseCapacity() { return baseCapacity; }

    // A table layout uses fewer seats
    public int getEffectiveCapacity(enums.SetupType setup) {
        if (setup == null) return 0;
        return setup == enums.SetupType.WITH_TABLES
                ? (int) Math.floor(baseCapacity * 0.65) : baseCapacity;
    }
}
