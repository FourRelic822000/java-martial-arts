package demo;

import java.io.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Reads staff from the shared users.txt: id,name,username,password,email,phone,ROLE
public class StaffReportService {

    public static final String FILE = "administrator.txt";

    // Roles that count as staff in this report (Manager and Student are excluded)
    public static final Role[] STAFF_ROLES = {
        Role.ADMINISTRATOR,
        Role.INSTRUCTOR,
        Role.FACILITIES_OFFICER,
        Role.ATTENDANCE_OFFICER
    };

    // A simple record, for this report only
    public static class Record {

        public final String id;
        public final String name;
        public final String email;
        public final Role role;

        public Record(String id, String name, String email, Role role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }

    private boolean isStaffRole(Role role) {
        for (Role r : STAFF_ROLES) {
            if (r == role) {
                return true;
            }
        }
        return false;
    }

    public List<Record> getAll() {
        List<Record> list = new ArrayList<>();
        File f = new File(FILE);
        if (!f.exists()) {
            return list;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] p = line.split(",");
                if (p.length < 7) {
                    continue;
                }
                try {
                    Role role = Role.fromString(p[6]);
                    if (isStaffRole(role)) {
                        list.add(new Record(p[0].trim(), p[1].trim(), p[4].trim(), role));
                    }
                } catch (IllegalArgumentException ex) {
                    // unknown role in the file -> skip this line
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    // role == null means all staff roles; empty name means any name
    public List<Record> filter(Role role, String name) {
        List<Record> result = new ArrayList<>();
        String k = (name == null) ? "" : name.trim().toLowerCase();
        for (Record r : getAll()) {
            if (role != null && r.role != role) {
                continue;
            }
            if (!k.isEmpty() && !r.name.toLowerCase().contains(k)) {
                continue;
            }
            result.add(r);
        }
        return result;
    }

    // Total of each staff role in the given list
    public Map<Role, Integer> countByRole(List<Record> list) {
        Map<Role, Integer> counts = new EnumMap<>(Role.class);
        for (Role r : STAFF_ROLES) {
            counts.put(r, 0);
        }
        for (Record r : list) {
            counts.put(r.role, counts.get(r.role) + 1);
        }
        return counts;
    }
}