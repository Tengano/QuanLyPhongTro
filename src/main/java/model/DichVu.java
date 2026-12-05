package model;

/** Dịch vụ của khu trọ (điện, nước, internet, rác, gửi xe...). */
public class DichVu {
    private int id;
    private String name;
    private String unit;
    private double unitPrice;
    private String description;
    private boolean active;

    public DichVu() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getStatusLabel() {
        return active ? "Đang áp dụng" : "Ngừng áp dụng";
    }
}
