package demo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// users.txt: id,name,username,password,email,phone,ROLE
public class AdministratorService {

    public static final String FILE = "administrator";

    private List<String> readLines() {
        List<String> lines = new ArrayList<>();
        File f = new File(FILE);
        if (!f.exists()) {
            return lines;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }

    private void writeLines(List<String> lines) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (String l : lines) {
                pw.println(l);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean isAdmin(String[] p) {
        return p.length >= 7 && p[6].trim().equalsIgnoreCase("ADMINISTRATOR");
    }

    public List<Administrator> getAll() {
        List<Administrator> list = new ArrayList<>();
        for (String line : readLines()) {
            String[] p = line.split(",");
            if (isAdmin(p)) {
                list.add(new Administrator(p[0].trim(), p[1].trim(), p[2].trim(),
                        p[3].trim(), p[4].trim(), p[5].trim()));
            }
        }
        return list;
    }

    public boolean add(Administrator a) {
        List<String> lines = readLines();
        for (String line : lines) {
            String[] p = line.split(",");
            if (p.length < 3) {
                continue;
            }
            if (p[0].trim().equalsIgnoreCase(a.getId())
                    || p[2].trim().equalsIgnoreCase(a.getUsername())) {
                return false;
            }
        }
        lines.add(a.toFileString());
        writeLines(lines);
        return true;
    }

    public boolean update(Administrator a) {
        List<String> lines = readLines();
        int index = -1;
        for (int i = 0; i < lines.size(); i++) {
            String[] p = lines.get(i).split(",");
            if (p.length < 3) {
                continue;
            }
            if (isAdmin(p) && p[0].trim().equals(a.getId())) {
                index = i;
            } else if (p[2].trim().equalsIgnoreCase(a.getUsername())) {
                return false;
            }
        }
        if (index == -1) {
            return false;
        }
        if (Validator.isEmpty(a.getPassword())) {
            a.setPassword(lines.get(index).split(",")[3].trim());
        }
        lines.set(index, a.toFileString());
        writeLines(lines);
        return true;
    }

    public boolean delete(String id) {
        List<String> lines = readLines();
        boolean removed = lines.removeIf(l -> {
            String[] p = l.split(",");
            return isAdmin(p) && p[0].trim().equals(id);
        });
        if (removed) {
            writeLines(lines);
        }
        return removed;
    }

    public List<Administrator> search(String keyword) {
        List<Administrator> result = new ArrayList<>();
        String k = keyword.trim().toLowerCase();
        for (Administrator a : getAll()) {
            if (a.getId().toLowerCase().contains(k)
                    || a.getName().toLowerCase().contains(k)
                    || a.getUsername().toLowerCase().contains(k)) {
                result.add(a);
            }
        }
        return result;
    }

    public String findDuplicate(Administrator a, String excludeId) {
        for (String line : readLines()) {
            String[] p = line.split(",", -1);
            if (p.length < 6) {
                continue;
            }
            if (excludeId != null && p[0].trim().equals(excludeId)) {
                continue;
            }
            if (p[0].trim().equalsIgnoreCase(a.getId())) {
                return "ID";
            }
            if (p[2].trim().equalsIgnoreCase(a.getUsername())) {
                return "Username";
            }
            if (p[4].trim().equalsIgnoreCase(a.getEmail())) {
                return "Email";
            }
            if (p[5].trim().equals(a.getPhone())) {
                return "Phone";
            }
        }
        return null;
    }

    public boolean addbtn(Administrator a) {
        if (findDuplicate(a, null) != null) {
            return false;
        }
        List<String> lines = readLines();
        lines.add(a.toFileString());
        writeLines(lines);
        return true;
    }

    public boolean updatebtn(Administrator a) {
        if (findDuplicate(a, a.getId()) != null) {
            return false;
        }
        List<String> lines = readLines();
        int index = -1;
        for (int i = 0; i < lines.size(); i++) {
            String[] p = lines.get(i).split(",", -1);
            if (isAdmin(p) && p[0].trim().equals(a.getId())) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            return false;
        }
        if (Validator.isEmpty(a.getPassword())) {
            a.setPassword(lines.get(index).split(",", -1)[3].trim());
        }
        lines.set(index, a.toFileString());
        writeLines(lines);
        return true;
    }
}
