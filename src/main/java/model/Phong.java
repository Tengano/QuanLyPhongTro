package model;

import java.sql.Timestamp;

/**
 * Phòng trọ. status = CON_TRONG (còn trống) | DA_THUE (đã thuê) | BAO_TRI (bảo trì).
 * tenantName / contractId được lấy từ hợp đồng đang hiệu lực khi truy vấn danh sách.
 */
public class Phong {
    private int id;
    private String roomNumber;
    private int floor;
    private double area;
    private double price;
    private String status;
    private String description;
    private String image;
    private Timestamp createdAt;
    private String tenantName;
    private int contractId;

    public Phong() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public int getContractId() {
        return contractId;
    }

    public void setContractId(int contractId) {
        this.contractId = contractId;
    }

    public boolean isAvailable() {
        return "CON_TRONG".equalsIgnoreCase(status);
    }

    public boolean isOccupied() {
        return "DA_THUE".equalsIgnoreCase(status);
    }

    public boolean isMaintenance() {
        return "BAO_TRI".equalsIgnoreCase(status);
    }

    /** Nhãn hiển thị tiếng Việt cho trạng thái phòng. */
    public String getStatusLabel() {
        if (isAvailable()) {
            return "Còn trống";
        }
        if (isOccupied()) {
            return "Đã thuê";
        }
        if (isMaintenance()) {
            return "Đang bảo trì";
        }
        return status;
    }

    /** Hậu tố class CSS cho badge trạng thái. */
    public String getStatusCss() {
        if (isAvailable()) {
            return "available";
        }
        if (isOccupied()) {
            return "occupied";
        }
        return "maintenance";
    }

    public String getImagePath() {
        return (image == null || image.isBlank()) ? "assets/images/phong-1.svg" : image;
    }
}
