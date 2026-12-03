package sdams.instructor;

/**
 * Parent of saved records
 *
 * @author eddy
 */
public abstract class DataRecord {
    private String id;

    public DataRecord(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    // one line for the file
    public abstract String toFileLine();
}
