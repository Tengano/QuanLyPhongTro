package model;

/** Doanh thu của một tháng, dùng cho biểu đồ ở trang quản trị. */
public class DoanhThuThang {
    private String month;
    private double amount;
    private double percent;

    public DoanhThuThang() {
    }

    public DoanhThuThang(String month, double amount) {
        this.month = month;
        this.amount = amount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getPercent() {
        return percent;
    }

    public void setPercent(double percent) {
        this.percent = percent;
    }

    /** "Tháng 11/2026" */
    public String getMonthLabel() {
        if (month == null || month.length() < 7) {
            return month == null ? "" : month;
        }
        return "Tháng " + month.substring(5, 7) + "/" + month.substring(0, 4);
    }

    /** "T11" - nhãn ngắn trên trục biểu đồ. */
    public String getShortLabel() {
        if (month == null || month.length() < 7) {
            return month == null ? "" : month;
        }
        return "T" + month.substring(5, 7);
    }
}
