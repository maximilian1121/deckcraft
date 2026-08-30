package ca.maximilian.deckcraft.impl.linux;

public enum BatteryStatus {
    CHARGING("Charging"),
    DISCHARGING("Discharging"),
    NOT_CHARGING("Not charging"),
    FULL("Full"),
    UNKNOWN("Unknown");

    private final String label;

    BatteryStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Finds the matching enum from the raw Linux sysfs string value.
     */
    public static BatteryStatus fromString(String text) {
        if (text != null) {
            String trimmed = text.trim();
            for (BatteryStatus status : BatteryStatus.values()) {
                if (status.label.equalsIgnoreCase(trimmed)) {
                    return status;
                }
            }
        }
        return UNKNOWN;
    }
}
