package demo;

public class Administrator extends User {

    public Administrator(String id, String name, String username,
            String password, String email, String phone) {
        super(id, name, username, password, email, phone, Role.ADMINISTRATOR);
    }

    @Override
    public String getMenuTitle() {
        return "Administrator Menu";
    }
}
