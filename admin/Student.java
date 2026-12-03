package sdams.admin;

// Student is a Person with a martial arts discipline
public class Student extends Person {
    private String discipline;

    public Student(String id, String name, String phone, String email, String discipline) {
        super(id, name, phone, email);
        this.discipline = discipline;
    }

    public String getDiscipline() { return discipline; }
    public void setDiscipline(String discipline) { this.discipline = discipline; }

    @Override
    public String toFileString() {
        return getId() + "|" + getName() + "|" + getPhone() + "|" + getEmail() + "|" + discipline;
    }
}
