package demo;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class RevenueReportService {

    // The file name and the order of the columns are to be agreed upon with a fellow student.
    public static final String FILE = "payments.txt";
    
    //  paymentId,studentId,classId,amount,yyyy-MM-dd

    // A simple log, for your report only
    public static class Record {

        public final String studentId;
        public final String classId;
        public final double amount;
        public final LocalDate date;

        public Record(String studentId, String classId, double amount, LocalDate date) {
            this.studentId = studentId;
            this.classId = classId;
            this.amount = amount;
            this.date = date;
        }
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
                if (p.length < 5) {
                    continue;
                }
                try {
                    list.add(new Record(p[1].trim(), p[2].trim(),
                            Double.parseDouble(p[3].trim()),
                            LocalDate.parse(p[4].trim())));
                } catch (Exception ex) {
                   
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    // month == null It means the full year.
    public List<Record> filter(int year, Integer month) {
        List<Record> result = new ArrayList<>();
        for (Record r : getAll()) {
            if (r.date.getYear() != year) {
                continue;
            }
            if (month != null && r.date.getMonthValue() != month) {
                continue;
            }
            result.add(r);
        }
        return result;
    }

    public int countRegistrations(List<Record> list) {
        return list.size();
    }

    public double totalRevenue(List<Record> list) {
        double sum = 0;
        for (Record r : list) {
            sum += r.amount;
        }
        return sum;
    }

    public List<Integer> getYears() {
        TreeSet<Integer> years = new TreeSet<>();
        years.add(LocalDate.now().getYear());
        for (Record r : getAll()) {
            years.add(r.date.getYear());
        }
        return new ArrayList<>(years);
    }
}
