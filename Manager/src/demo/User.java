package demo;

public abstract class User {

    private String id, name, username, password, email, phone;
    private final Role role;

    public User(String id, String name, String username, String password,
            String email, String phone, Role role) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public abstract String getMenuTitle();

    public String toFileString() {
        return String.join(",", id, name, username, password, email, phone, role.name());
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Role getRole() {
        return role;
    }
}
