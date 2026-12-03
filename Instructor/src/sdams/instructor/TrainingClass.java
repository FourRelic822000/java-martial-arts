package sdams.instructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;

//  
public class TrainingClass extends DataRecord {
    private String instructorName;
    private String discipline;
    private String date;
    private String startTime;
    private String endTime;
    private String status;
    private String room;
    private int capacity;
    private double fee;

    public TrainingClass(String id, String instructorName, String discipline, String date, String startTime,
            String endTime, String status, String room, int capacity, double fee) {
        super(id);
        this.instructorName = instructorName;
        this.discipline = discipline;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.room = room;
        this.capacity = capacity;
        this.fee = fee;
    }

    // ----- getters -----
    public String getInstructorName() {
        return instructorName;
    }

    public String getDiscipline() {
        return discipline;
    }

    public String getDate() {
        return date;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getRoom() {
        return room;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getFee() {
        return fee;
    }

    // setter
    public void setStatus(String status) {
        this.status = status;
    }

    // ----- other methods -----
    public boolean isCancelled() {
        return status.equals("CANCELLED");
    }

    public boolean hasStarted() {
        LocalDateTime start = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(startTime));
        return !start.isAfter(LocalDateTime.now());
    }

    public boolean hasEnded() {
        LocalDateTime end = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(endTime));
        return !end.isAfter(LocalDateTime.now());
    }

    // status shown in table
    public String getStatusText() {
        if (isCancelled()) {
            return "Cancelled";
        } else if (hasEnded()) {
            return "Completed";
        } else if (hasStarted()) {
            return "Ongoing";
        } else {
            return "Upcoming";
        }
    }

    // time clash check
    public boolean overlaps(String otherDate, String otherStart, String otherEnd) {
        if (!date.equals(otherDate)) {
            return false;
        }
        LocalTime s1 = LocalTime.parse(startTime);
        LocalTime e1 = LocalTime.parse(endTime);
        LocalTime s2 = LocalTime.parse(otherStart);
        LocalTime e2 = LocalTime.parse(otherEnd);
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

    // booked student count
    public int getBookedCount() {
        int count = 0;
        for (String line : FileHandler.readLines("registrations.txt")) {
            String[] p = line.split("\\|");
            if (p.length >= 4 && p[2].equals(getId()) && p[3].equals("BOOKED")) {
                count++;
            }
        }
        return count;
    }

    // classes.txt line
    @Override
    public String toFileLine() {
        return getId() + "|" + instructorName + "|" + discipline + "|" + date + "|" + startTime + "|"
                + endTime + "|" + status;
    }

    // class_details.txt line
    public String toDetailLine() {
        return getId() + "|" + room + "|" + capacity + "|" + String.format("%.2f", fee);
    }

    // ----- file methods -----

    // load both files
    public static ArrayList<TrainingClass> loadAll() {
        HashMap<String, String[]> details = new HashMap<>();
        for (String line : FileHandler.readLines("class_details.txt")) {
            String[] d = line.split("\\|");
            if (d.length >= 4) {
                details.put(d[0], d);
            }
        }
        ArrayList<TrainingClass> list = new ArrayList<>();
        for (String line : FileHandler.readLines("classes.txt")) {
            String[] p = line.split("\\|");
            if (p.length < 7) {
                continue; // skip bad lines
            }
            String room = "-";
            int capacity = 0;
            double fee = 0;
            String[] d = details.get(p[0]);
            if (d != null) {
                room = d[1];
                capacity = Integer.parseInt(d[2]);
                fee = Double.parseDouble(d[3]);
            }
            list.add(new TrainingClass(p[0], p[1], p[2], p[3], p[4], p[5], p[6], room, capacity, fee));
        }
        return list;
    }

    // save both files
    public static void saveAll(ArrayList<TrainingClass> list) {
        ArrayList<String> classLines = new ArrayList<>();
        ArrayList<String> detailLines = new ArrayList<>();
        for (TrainingClass c : list) {
            classLines.add(c.toFileLine());
            if (!c.getRoom().equals("-")) {
                detailLines.add(c.toDetailLine());
            }
        }
        FileHandler.writeLines("classes.txt", classLines);
        FileHandler.writeLines("class_details.txt", detailLines);
    }

    public static String generateNewId() {
        ArrayList<String> ids = new ArrayList<>();
        for (TrainingClass c : loadAll()) {
            ids.add(c.getId());
        }
        return FileHandler.nextId("C", ids);
    }
}
