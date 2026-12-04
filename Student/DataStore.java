/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DEMO;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author User
 */
public class DataStore {
    private static final String BOOKINGS_FILE = "Booking.txt";
    private static final String PAYMENTS_FILE = "payments.txt";
    private static final String RATINGS_FILE = "ratings.txt";

    public static void appendBooking(String studentName, String bookingId, String className,
                                     String instructorOrTime, String dateOrSlot, String status) {
        String safeStudent = (studentName == null || studentName.trim().isEmpty()) ? "Student" : studentName.trim();
        File file = new File(BOOKINGS_FILE);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(clean(safeStudent) + ","
                    + clean(bookingId) + ","
                    + clean(className) + ","
                    + clean(instructorOrTime) + ","
                    + clean(dateOrSlot) + ","
                    + clean(status));
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<String[]> loadBookingsForStudent(String studentName) {
        List<String[]> rows = new ArrayList<>();
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            return rows;
        }
        String target = (studentName == null || studentName.trim().isEmpty()) ? "" : studentName.trim();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length >= 3 && (target.isEmpty() || parts[0].trim().equalsIgnoreCase(target))) {
                    rows.add(parts);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return rows;
    }

    public static void appendPayment(String studentName, String paymentId, String className,
                                     String amount, String date, String status) {
        String safeStudent = (studentName == null || studentName.trim().isEmpty()) ? "Student" : studentName.trim();
        File file = new File(PAYMENTS_FILE);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(clean(safeStudent) + ","
                    + clean(paymentId) + ","
                    + clean(className) + ","
                    + clean(amount) + ","
                    + clean(date) + ","
                    + clean(status));
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<String[]> loadPaymentsForStudent(String studentName) {
        List<String[]> rows = new ArrayList<>();
        File file = new File(PAYMENTS_FILE);
        if (!file.exists()) {
            return rows;
        }
        String target = (studentName == null || studentName.trim().isEmpty()) ? "" : studentName.trim();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length >= 4 && (target.isEmpty() || parts[0].trim().equalsIgnoreCase(target))) {
                    rows.add(parts);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return rows;
    }
    public static void appendRating(String studentName, String instructorName,
                                String className, String score, String feedback) {

    File file = new File(RATINGS_FILE);

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {

        bw.write(clean(studentName) + ","
                + clean(instructorName) + ","
                + clean(className) + ","
                + clean(score) + ","
                + clean(feedback));

        bw.newLine();

    } catch (IOException e) {
        e.printStackTrace();
    }
}

public static List<String[]> loadRatingsForStudent(String studentName) {
    List<String[]> rows = new ArrayList<>();
    File file = new File(RATINGS_FILE);

    if (!file.exists()) {
        return rows;
    }

    String target = (studentName == null) ? "" : studentName.trim();

    try (BufferedReader br = new BufferedReader(new FileReader(file))) {
        String line;
        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split(",", -1);
            if (parts.length >= 5 && (target.isEmpty() || parts[0].trim().equalsIgnoreCase(target))) {
                rows.add(parts);
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

    return rows;
}
    private static String clean(String value) {
        return value == null ? "" : value.replace(",", " ").trim();
    }
}
