package sdams.instructor;

/**
 * @author eddy
 */
public class Instructor extends User {

    public Instructor(String userId, String name) {
        super(userId, name); // call User constructor
    }

    @Override
    public String getRole() {
        return "Instructor";
    }
}
