package demo;

public enum Role {
    MANAGER(
            "Manager"),
    ADMINISTRATOR("Administrator"),
    INSTRUCTOR("Instructor"),
    STUDENT("Student"),
    FACILITIES_OFFICER("Facilities Officer"),
    ATTENDANCE_OFFICER("Attendance Officer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String text) {
        for (Role r : values()) {
            if (r.name().equalsIgnoreCase(text.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + text);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
