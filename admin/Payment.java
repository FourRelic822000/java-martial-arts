package sdams.admin;

// One payment made by a student for a class
public class Payment {
    private String paymentId;
    private String studentId;
    private String studentName;
    private String className;
    private double amount;
    private String date;

    public Payment(String paymentId, String studentId, String studentName,
                   String className, double amount, String date) {
        this.paymentId = paymentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.className = className;
        this.amount = amount;
        this.date = date;
    }

    public String getPaymentId() { return paymentId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getClassName() { return className; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
}
