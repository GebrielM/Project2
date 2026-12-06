package application.data;

/**
 * Matches the CHECK constraint on users.user_type: ('Staff', 'Student').
 */
public enum UserType {

    STUDENT("Student", "Student"),
    STAFF("Staff", "Support Staff");

    private final String dbValue;   // what is stored in the user_type column
    private final String label;     // what the UI shows

    UserType(String dbValue, String label) {
        this.dbValue = dbValue;
        this.label = label;
    }

    public String dbValue() {
        return dbValue;
    }

    public static UserType fromDb(String value) {
        for (UserType t : values()) {
            if (t.dbValue.equalsIgnoreCase(value)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown user_type: " + value);
    }

    @Override
    public String toString() {
        return label; // ComboBox uses this for display
    }
}
