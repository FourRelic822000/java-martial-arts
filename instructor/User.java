package sdams.instructor;

/**
 * @author eddy
 */
public abstract class User {
    private String userId;
    private String name;

    // constructor
    public User(String userId, String name) {
        this.userId = userId;
        this.name = name;
    }

    // getters
    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    // role name
    public abstract String getRole();
}
