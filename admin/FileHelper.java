package sdams.admin;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

// Simple helper to read and write text files
public class FileHelper {

    public static ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            return lines;   // no file yet = no data
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading " + fileName);
        }
        return lines;
    }

    public static void writeLines(String fileName, ArrayList<String> lines) {
        File parent = new File(fileName).getParentFile();
        if (parent != null) {
            parent.mkdirs();   // create the data folder on first save
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName, StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.println(line);
            }
        } catch (IOException e) {
            System.out.println("Error writing " + fileName);
        }
    }
}
