package sdams.attendance.model; // declares the package this class belongs to

/** One line of the attendance report (grouped by student or by class). */
public class SummaryRow { // a simple model class holding report totals
    private final String key; // encapsulation: private, fixed identifier of the row
    private final String label; // private, fixed display text of the row
    private int present; // private counter of present entries
    private int late; // private counter of late entries
    private int absent; // private counter of absent entries

    public SummaryRow(String key, String label) { // constructor: sets up a new row object
        this.key = key; // stores the key in the object's field
        this.label = label; // stores the label in the object's field
    } // end of constructor

    public void add(AttendanceStatus status) { // public method: the only way to change the counters
        switch (status) { // chooses a branch based on the enum value
            case PRESENT: // runs when the status is PRESENT
                present++; // increases the present counter by one
                break; // leaves the switch
            case LATE: // runs when the status is LATE
                late++; // increases the late counter by one
                break; // leaves the switch
            default: // runs for any other status (treated as absent)
                absent++; // increases the absent counter by one
                break; // leaves the switch
        } // end of switch
    } // end of method

    public String getKey() { // getter for the key
        return key; // returns the private key
    } // end of method

    public String getLabel() { // getter for the label
        return label; // returns the private label
    } // end of method

    public int getPresent() { // getter for the present count
        return present; // returns the private counter
    } // end of method

    public int getLate() { // getter for the late count
        return late; // returns the private counter
    } // end of method

    public int getAbsent() { // getter for the absent count
        return absent; // returns the private counter
    } // end of method

    public int getTotal() { // computed getter: derived value, not stored (abstraction)
        return present + late + absent; // adds all three counters
    } // end of method

    /** Present and late both count as attended. */
    public double getAttendanceRate() { // computed getter returning a percentage
        return getTotal() == 0 ? 0 : 100.0 * (present + late) / getTotal(); // avoids divide-by-zero; % attended
    } // end of method
} // end of class
