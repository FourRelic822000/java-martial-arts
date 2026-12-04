package sdams.instructor;

import java.util.ArrayList;

/**
 * @author eddy
 */
public class FacilityProblem extends DataRecord {
    private String reportedBy;
    private String problemType;
    private String description;
    private String reportDate;
    private String status;
    private String handledBy;
    private String resolutionNote;
    private String resolvedDate;

    public FacilityProblem(String id, String reportedBy, String problemType, String description,
            String reportDate, String status, String handledBy, String resolutionNote, String resolvedDate) {
        super(id);
        this.reportedBy = reportedBy;
        this.problemType = problemType;
        this.description = description;
        this.reportDate = reportDate;
        this.status = status;
        this.handledBy = handledBy;
        this.resolutionNote = resolutionNote;
        this.resolvedDate = resolvedDate;
    }

    // ----- getters -----
    public String getReportedBy() {
        return reportedBy;
    }

    public String getProblemType() {
        return problemType;
    }

    public String getDescription() {
        return description;
    }

    public String getReportDate() {
        return reportDate;
    }

    public String getStatus() {
        return status;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    // location only
    public String getLocation() {
        if (description.startsWith("[") && description.contains("]")) {
            return description.substring(1, description.indexOf("]"));
        }
        return "-";
    }

    // details only
    public String getDetails() {
        if (description.startsWith("[") && description.contains("]")) {
            return description.substring(description.indexOf("]") + 1).trim();
        }
        return description;
    }

    // ----- setters -----
    public void setProblemType(String problemType) {
        this.problemType = problemType;
    }

    // save location + details
    public void setLocationAndDetails(String location, String details) {
        this.description = "[" + location + "] " + details;
    }

    // ----- other methods -----

    // editable only if Pending
    public boolean canBeChanged() {
        return status.equals("Pending");
    }

    @Override
    public String toFileLine() {
        return getId() + "|" + reportedBy + "|" + problemType + "|" + description + "|" + reportDate + "|"
                + status + "|" + handledBy + "|" + resolutionNote + "|" + resolvedDate;
    }

    // ----- file methods -----
    public static ArrayList<FacilityProblem> loadAll() {
        ArrayList<FacilityProblem> list = new ArrayList<>();
        for (String line : FileHandler.readLines("facility_problems.txt")) {
            String[] p = line.split("\\|", -1); // keep empty fields
            if (p.length >= 9) {
                list.add(new FacilityProblem(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]));
            }
        }
        return list;
    }

    public static void saveAll(ArrayList<FacilityProblem> list) {
        ArrayList<String> lines = new ArrayList<>();
        for (FacilityProblem f : list) {
            lines.add(f.toFileLine());
        }
        FileHandler.writeLines("facility_problems.txt", lines);
    }

    public static String generateNewId() {
        ArrayList<String> ids = new ArrayList<>();
        for (FacilityProblem f : loadAll()) {
            ids.add(f.getId());
        }
        return FileHandler.nextId("P", ids);
    }
}
