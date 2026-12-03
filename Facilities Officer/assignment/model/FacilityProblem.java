package assignment.model;

public class FacilityProblem {
    private String problemId;
    private String reportedBy;
    private String problemType;
    private String description;
    private String reportDate;
    private String status;
    private String handledBy;
    private String resolutionNote;
    private String resolvedDate;

    public FacilityProblem(String problemId, String reportedBy, String problemType,
                           String description, String reportDate, String status,
                           String handledBy, String resolutionNote, String resolvedDate) {
        this.problemId = problemId;
        this.reportedBy = reportedBy;
        this.problemType = problemType;
        this.description = description;
        this.reportDate = reportDate;
        this.status = status;
        this.handledBy = handledBy;
        this.resolutionNote = resolutionNote;
        this.resolvedDate = resolvedDate;
    }

    public String getProblemId()      { return problemId; }
    public String getReportedBy()     { return reportedBy; }
    public String getProblemType()    { return problemType; }
    public String getDescription()    { return description; }
    public String getReportDate()     { return reportDate; }
    public String getStatus()         { return status; }
    public String getHandledBy()      { return handledBy; }
    public String getResolutionNote() { return resolutionNote; }
    public String getResolvedDate()   { return resolvedDate; }

    public void setStatus(String status)             { this.status = status; }
    public void setHandledBy(String handledBy)       { this.handledBy = handledBy; }
    public void setResolutionNote(String note)       { this.resolutionNote = note; }
    public void setResolvedDate(String resolvedDate) { this.resolvedDate = resolvedDate; }

    public boolean canTransitionTo(String newStatus) {
        if ("Pending".equals(status)) {
            return "In Progress".equals(newStatus) || "Resolved".equals(newStatus);
        }
        if ("In Progress".equals(status)) {
            return "Resolved".equals(newStatus);
        }
        return false;
    }

    public String toFileLine() {
        return String.join("|",
                problemId, reportedBy, problemType, description,
                reportDate, status,
                nvl(handledBy), nvl(resolutionNote), nvl(resolvedDate));
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    public static FacilityProblem fromFileLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 9) {
            throw new IllegalArgumentException("Invalid facility problem line: " + line);
        }
        return new FacilityProblem(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]);
    }
}