package sdams.admin;

// Staff is a Person with a role (Instructor or Facilities Officer)
public class Staff extends Person {
    private String role;

    public Staff(String id, String name, String phone, String email, String role) {
        super(id, name, phone, email);
        this.role = role;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toFileString() {
        return getId() + "|" + getName() + "|" + getPhone() + "|" + getEmail() + "|" + role;
    }
}
