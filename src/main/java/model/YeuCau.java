package model;

import java.sql.Timestamp;

/** Yêu cầu / phản ánh của người thuê gửi ban quản lý. */
public class YeuCau {
    private int id;
    private int userId;
    private String tenantName;
    private int roomId;
    private String roomNumber;
    private String title;
    private String content;
    private String status;
    private String response;
    private Timestamp createdAt;
    private Timestamp respondedAt;

    public YeuCau() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(Timestamp respondedAt) {
        this.respondedAt = respondedAt;
    }

    public boolean isPending() {
        return "CHO_XU_LY".equalsIgnoreCase(status);
    }

    public boolean isProcessing() {
        return "DANG_XU_LY".equalsIgnoreCase(status);
    }

    public boolean isDone() {
        return "DA_XU_LY".equalsIgnoreCase(status);
    }

    public String getStatusLabel() {
        if (isPending()) {
            return "Chờ xử lý";
        }
        if (isProcessing()) {
            return "Đang xử lý";
        }
        if (isDone()) {
            return "Đã xử lý";
        }
        return status;
    }

    public String getStatusCss() {
        if (isPending()) {
            return "pending";
        }
        if (isProcessing()) {
            return "processing";
        }
        return "done";
    }
}
