package model;

import java.util.ArrayList;
import java.util.List;

/** Các số liệu tổng hợp hiển thị trên bảng điều khiển quản trị. */
public class ThongKeTongQuan {
    private int totalRooms;
    private int availableRooms;
    private int occupiedRooms;
    private int maintenanceRooms;
    private int totalTenants;
    private int activeContracts;
    private int unpaidInvoices;
    private int pendingRequests;
    private double monthRevenue;
    private double totalRevenue;
    private List<DoanhThuThang> revenueByMonth = new ArrayList<>();

    public int getTotalRooms() {
        return totalRooms;
    }

    public void setTotalRooms(int totalRooms) {
        this.totalRooms = totalRooms;
    }

    public int getAvailableRooms() {
        return availableRooms;
    }

    public void setAvailableRooms(int availableRooms) {
        this.availableRooms = availableRooms;
    }

    public int getOccupiedRooms() {
        return occupiedRooms;
    }

    public void setOccupiedRooms(int occupiedRooms) {
        this.occupiedRooms = occupiedRooms;
    }

    public int getMaintenanceRooms() {
        return maintenanceRooms;
    }

    public void setMaintenanceRooms(int maintenanceRooms) {
        this.maintenanceRooms = maintenanceRooms;
    }

    public int getTotalTenants() {
        return totalTenants;
    }

    public void setTotalTenants(int totalTenants) {
        this.totalTenants = totalTenants;
    }

    public int getActiveContracts() {
        return activeContracts;
    }

    public void setActiveContracts(int activeContracts) {
        this.activeContracts = activeContracts;
    }

    public int getUnpaidInvoices() {
        return unpaidInvoices;
    }

    public void setUnpaidInvoices(int unpaidInvoices) {
        this.unpaidInvoices = unpaidInvoices;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(int pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public double getMonthRevenue() {
        return monthRevenue;
    }

    public void setMonthRevenue(double monthRevenue) {
        this.monthRevenue = monthRevenue;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public List<DoanhThuThang> getRevenueByMonth() {
        return revenueByMonth;
    }

    public void setRevenueByMonth(List<DoanhThuThang> revenueByMonth) {
        this.revenueByMonth = revenueByMonth;
    }

    /** Tỷ lệ lấp đầy phòng (%), làm tròn 1 chữ số thập phân. */
    public double getOccupancyRate() {
        if (totalRooms == 0) {
            return 0;
        }
        return Math.round(occupiedRooms * 1000.0 / totalRooms) / 10.0;
    }
}
