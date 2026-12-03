package sdams.instructor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * @author eddy
 */
public class FileHandler {
    public static final String FOLDER = "data/";

    // read file lines
    public static ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(FOLDER + fileName);
        if (!file.exists()) {
            return lines; // no file yet
        }
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Cannot read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }

    // overwrite file
    public static void writeLines(String fileName, ArrayList<String> lines) {
        try {
            new File(FOLDER).mkdirs(); // create folder if missing
            FileWriter fw = new FileWriter(FOLDER + fileName, false);
            for (String line : lines) {
                fw.write(line + "\n");
            }
            fw.close();
        } catch (IOException e) {
            System.out.println("Cannot write " + fileName + ": " + e.getMessage());
        }
    }

    // next id, e.g. C010
    public static String nextId(String prefix, ArrayList<String> existingIds) {
        int biggest = 0;
        for (String id : existingIds) {
            try {
                int number = Integer.parseInt(id.substring(prefix.length()));
                if (number > biggest) {
                    biggest = number;
                }
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                // skip bad ids
            }
        }
        return prefix + String.format("%03d", biggest + 1);
    }

    // student name lookup
    public static String findStudentName(String studentId) {
        for (String line : readLines("students.txt")) {
            String[] parts = line.split("\\|");
            if (parts.length >= 2 && parts[0].equals(studentId)) {
                return parts[1];
            }
        }
        return "(unknown)";
    }
}
