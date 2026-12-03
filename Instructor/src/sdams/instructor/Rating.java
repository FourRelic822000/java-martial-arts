package sdams.instructor;

import java.util.ArrayList;

/**
 * @author eddy
 */
public class Rating extends DataRecord {
    private String studentId;
    private String instructorName;
    private String classId;
    private int score;
    private String comment;
    private String ratedDate;

    public Rating(String id, String studentId, String instructorName, String classId, int score, String comment,
            String ratedDate) {
        super(id);
        this.studentId = studentId;
        this.instructorName = instructorName;
        this.classId = classId;
        this.score = score;
        this.comment = comment;
        this.ratedDate = ratedDate;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public String getClassId() {
        return classId;
    }

    public int getScore() {
        return score;
    }

    public String getComment() {
        return comment;
    }

    public String getRatedDate() {
        return ratedDate;
    }

    public String getStudentName() {
        return FileHandler.findStudentName(studentId);
    }

    @Override
    public String toFileLine() {
        return getId() + "|" + studentId + "|" + instructorName + "|" + classId + "|" + score + "|" + comment
                + "|" + ratedDate;
    }

    public static ArrayList<Rating> loadAll() {
        ArrayList<Rating> list = new ArrayList<>();
        for (String line : FileHandler.readLines("ratings.txt")) {
            String[] p = line.split("\\|", -1);
            if (p.length >= 7) {
                try {
                    list.add(new Rating(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), p[5], p[6]));
                } catch (NumberFormatException e) {
                    // skip bad score
                }
            }
        }
        return list;
    }
}
