package assignment.util;

import assignment.model.Equipment;
import assignment.model.FacilityProblem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FileUtil {

    public static final String DATA_DIR       = "data";
    public static final String EQUIPMENT_FILE = DATA_DIR + "/equipment.txt";
    public static final String PROBLEM_FILE   = DATA_DIR + "/facility_problems.txt";

    public static List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        File f = new File(path);
        if (!f.exists()) return lines;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }

    public static void writeLines(String path, List<String> lines) {
        File f = new File(path);
        f.getParentFile().mkdirs();

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Equipment> readEquipment() {
        List<Equipment> list = new ArrayList<>();
        for (String line : readLines(EQUIPMENT_FILE)) {
            try {
                list.add(Equipment.fromFileLine(line));
            } catch (Exception e) {
                System.err.println("Skipped bad equipment line: " + line);
            }
        }
        return list;
    }

    public static void writeEquipment(List<Equipment> list) {
        List<String> lines = new ArrayList<>();
        for (Equipment e : list) lines.add(e.toFileLine());
        writeLines(EQUIPMENT_FILE, lines);
    }

    public static List<FacilityProblem> readProblems() {
        List<FacilityProblem> list = new ArrayList<>();
        for (String line : readLines(PROBLEM_FILE)) {
            try {
                list.add(FacilityProblem.fromFileLine(line));
            } catch (Exception e) {
                System.err.println("Skipped bad problem line: " + line);
            }
        }
        return list;
    }

    public static void writeProblems(List<FacilityProblem> list) {
        List<String> lines = new ArrayList<>();
        for (FacilityProblem p : list) lines.add(p.toFileLine());
        writeLines(PROBLEM_FILE, lines);
    }
}