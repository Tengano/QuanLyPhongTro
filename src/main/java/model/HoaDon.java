package model;

import java.sql.Timestamp;

/**
 * Hóa đơn hằng tháng của một hợp đồng.
 * totalAmount = roomFee + (electricNew - electricOld) * electricPrice
 *             + (waterNew - waterOld) * waterPrice + otherFee
 */
public class HoaDon {
    private int id;
    private int contractId;
    private int tenantId;
    private String roomNumber;
    private String tenantName;
    private String month;
    private double roomFee;
    private int electricOld;
    private int electricNew;
    private double electricPrice;
    private int waterOld;
    private int waterNew;
    private double waterPrice;
    private double otherFee;
    private String otherNote;
    private double totalAmount;
    private String status;
    private Timestamp createdAt;
    private Timestamp paidAt;

    public HoaDon() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getContractId() {
        return contractId;
    }

    public void setContractId(int contractId) {
        this.contractId = contractId;
    }

    public int getTenantId() {
        return tenantId;
    }

    public void setTenantId(int tenantId) {
        this.tenantId = tenantId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getRoomFee() {
        return roomFee;
    }

    public void setRoomFee(double roomFee) {
        this.roomFee = roomFee;
    }

    public int getElectricOld() {
        return electricOld;
    }

    public void setElectricOld(int electricOld) {
        this.electricOld = electricOld;
    }

    public int getElectricNew() {
        return electricNew;
    }

    public void setElectricNew(int electricNew) {
        this.electricNew = electricNew;
    }

    public double getElectricPrice() {
        return electricPrice;
    }

    public void setElectricPrice(double electricPrice) {
        this.electricPrice = electricPrice;
    }

    public int getWaterOld() {
        return waterOld;
    }

    public void setWaterOld(int waterOld) {
        this.waterOld = waterOld;
    }

    public int getWaterNew() {
        return waterNew;
    }

    public void setWaterNew(int waterNew) {
        this.waterNew = waterNew;
    }

    public double getWaterPrice() {
        return waterPrice;
    }

    public void setWaterPrice(double waterPrice) {
        this.waterPrice = waterPrice;
    }

    public double getOtherFee() {
        return otherFee;
    }

    public void setOtherFee(double otherFee) {
        this.otherFee = otherFee;
    }

    public String getOtherNote() {
        return otherNote;
    }

    public void setOtherNote(String otherNote) {
        this.otherNote = otherNote;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Timestamp paidAt) {
        this.paidAt = paidAt;
    }

    public int getElectricUsage() {
        return Math.max(0, electricNew - electricOld);
    }

    public int getWaterUsage() {
        return Math.max(0, waterNew - waterOld);
    }

    public double getElectricAmount() {
        return getElectricUsage() * electricPrice;
    }

    public double getWaterAmount() {
        return getWaterUsage() * waterPrice;
    }

    public boolean isPaid() {
        return "DA_THANH_TOAN".equalsIgnoreCase(status);
    }

    public String getStatusLabel() {
        return isPaid() ? "Đã thanh toán" : "Chưa thanh toán";
    }

    public String getStatusCss() {
        return isPaid() ? "paid" : "unpaid";
    }

    /** "Tháng 11/2026" từ chuỗi yyyy-MM. */
    public String getMonthLabel() {
        if (month == null || month.length() < 7) {
            return month == null ? "" : month;
        }
        return "Tháng " + month.substring(5, 7) + "/" + month.substring(0, 4);
    }

    /** Tính lại tổng tiền từ các chỉ số, dùng khi tạo/cập nhật hóa đơn. */
    public void recalculateTotal() {
        this.totalAmount = roomFee + getElectricAmount() + getWaterAmount() + otherFee;
    }
}
