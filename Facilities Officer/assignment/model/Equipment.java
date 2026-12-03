package assignment.model;

public class Equipment {
    private String equipmentId;
    private String name;
    private String category;
    private int quantity;
    private double unitPrice;
    private String condition;
    private String supplier;
    private String lastUpdated;

    public Equipment(String equipmentId, String name, String category,
                     int quantity, double unitPrice, String condition,
                     String supplier, String lastUpdated) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.condition = condition;
        this.supplier = supplier;
        this.lastUpdated = lastUpdated;
    }

    public String getEquipmentId() { return equipmentId; }
    public String getName()        { return name; }
    public String getCategory()    { return category; }
    public int    getQuantity()    { return quantity; }
    public double getUnitPrice()   { return unitPrice; }
    public String getCondition()   { return condition; }
    public String getSupplier()    { return supplier; }
    public String getLastUpdated() { return lastUpdated; }

    public void setName(String name)               { this.name = name; }
    public void setCategory(String category)       { this.category = category; }
    public void setQuantity(int quantity)          { this.quantity = quantity; }
    public void setUnitPrice(double unitPrice)     { this.unitPrice = unitPrice; }
    public void setCondition(String condition)     { this.condition = condition; }
    public void setSupplier(String supplier)       { this.supplier = supplier; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    public boolean isLowStock() {
        return quantity < 5;
    }

    public boolean isDamaged() {
        return "Damaged".equalsIgnoreCase(condition);
    }

    public double getTotalValue() {
        return quantity * unitPrice;
    }

    public String toFileLine() {
        return String.join("|",
                equipmentId, name, category,
                String.valueOf(quantity),
                String.format("%.2f", unitPrice),
                condition, supplier, lastUpdated);
    }

    public static Equipment fromFileLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 8) {
            throw new IllegalArgumentException("Invalid equipment line: " + line);
        }
        return new Equipment(
                p[0], p[1], p[2],
                Integer.parseInt(p[3].trim()),
                Double.parseDouble(p[4].trim()),
                p[5], p[6], p[7]);
    }
}